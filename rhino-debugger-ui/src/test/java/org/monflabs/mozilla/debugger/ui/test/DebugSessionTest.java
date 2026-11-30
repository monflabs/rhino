/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.test;

import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertEquals;
import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertNotNull;
import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.monflabs.mozilla.api.debugger.Debugger;
import org.monflabs.mozilla.api.debugger.InspectOptions;
import org.monflabs.mozilla.debugger.CdpServer;
import org.monflabs.mozilla.debugger.ui.model.Breakpoint;
import org.monflabs.mozilla.debugger.ui.model.ConsoleEntry;
import org.monflabs.mozilla.debugger.ui.model.DebugSession;
import org.monflabs.mozilla.debugger.ui.model.PauseState;
import org.monflabs.mozilla.debugger.ui.model.PropertyEntry;
import org.monflabs.mozilla.debugger.ui.model.RemoteValue;
import org.monflabs.mozilla.debugger.ui.model.ScriptInfo;

/**
 * The session against a real engine and server: attach, breakpoints, pauses, frames, scopes,
 * evaluation, stepping, the staleness guard, reattach, the console and watches.
 */
@SuppressWarnings({"javadoc", "deprecation"})
public class DebugSessionTest {
    protected static final long TIMEOUT = 20;

    protected TestEngine engine;
    protected AutoCloseable server;
    protected ExecutorService worker; // runs the script (a pause blocks it)
    protected PumpExecutor ui; // the session's single thread, driven by the test
    protected DebugSession session;
    protected Recorder recorder;

    /** An executor that queues tasks for the test thread to pump - the "EDT" here. */
    protected static final class PumpExecutor implements Executor {
        final BlockingQueue<Runnable> tasks = new LinkedBlockingQueue<>();

        @Override
        public void execute(final Runnable task) {
            tasks.add(task);
        }

        void pump() {
            Runnable task;
            while ((task = tasks.poll()) != null) {
                task.run();
            }
        }
    }

    /** Records what the session tells its listener. */
    protected static final class Recorder implements DebugSession.SessionListener {
        final List<ScriptInfo> scripts = new ArrayList<>();
        final List<ConsoleEntry> console = new ArrayList<>();
        volatile PauseState lastPause;
        volatile int resumeCount;
        volatile List<Breakpoint> breakpoints = List.of();
        volatile String closedReason;
        volatile DebugSession.State state = DebugSession.State.DETACHED;

        volatile int cleared;
        volatile List<String> watches = List.of();

        @Override
        public void watchesChanged(final List<String> w) {
            watches = w;
        }

        @Override
        public void stateChanged(final DebugSession.State s) {
            state = s;
        }

        @Override
        public void scriptAdded(final ScriptInfo s) {
            scripts.add(s);
        }

        @Override
        public void scriptsCleared() {
            cleared++;
            scripts.clear();
        }

        @Override
        public void paused(final PauseState p) {
            lastPause = p;
        }

        @Override
        public void resumed() {
            resumeCount++;
            lastPause = null;
        }

        @Override
        public void breakpointsChanged(final List<Breakpoint> b) {
            breakpoints = b;
        }

        @Override
        public void consoleEntry(final ConsoleEntry e) {
            console.add(e);
        }

        @Override
        public void connectionClosed(final String r) {
            closedReason = r;
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        // print is a playground-style global, and one test here
        // checks that it reaches the debugger's console
        engine = new TestEngine();
        openServer();
        worker = Executors.newSingleThreadExecutor();
        ui = new PumpExecutor();
        session = new DebugSession(ui);
        recorder = new Recorder();
        session.addListener(recorder);
    }

    /**
     * Starts the transport under test. Overridden for the in-process one, whose channel is one-shot
     * and so is opened per attach instead.
     *
     * @throws Exception if the server cannot be started
     */
    protected void openServer() throws Exception {
        server = CdpServer.open(engine.debugger(), InspectOptions.parse("127.0.0.1:0", false));
    }

    /** Points the session at the transport under test, without waiting. */
    protected void attachSession() {
        session.attach(((CdpServer.Handle) server).webSocketUrl());
    }

    @AfterEach
    public void tearDown() throws Exception {
        session.close();
        ui.pump();
        if (server != null) {
            server.close();
        }
        worker.shutdownNow();
        engine.debugger().close();
    }

    // ---- driving helpers ----

    /** Pumps the ui queue until a condition holds or the timeout elapses. */
    protected void pumpUntil(final java.util.function.BooleanSupplier done) {
        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT);
        while (System.nanoTime() < deadline) {
            ui.pump();
            if (done.getAsBoolean()) {
                return;
            }
            try {
                Thread.sleep(5);
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        ui.pump();
        if (!done.getAsBoolean()) {
            throw new AssertionError("condition not met within " + TIMEOUT + "s");
        }
    }

    protected void attach() {
        attachSession();
        pumpUntil(() -> session.state() == DebugSession.State.RUNNING);
    }

    /** Sets a breakpoint and waits until the server has it: a script may run right after. */
    protected void setBreakpoint(final String url, final int line) {
        session.toggleBreakpoint(url, line);
        pumpUntil(
                () ->
                        session.breakpoints().stream()
                                .anyMatch(
                                        b ->
                                                b.url().equals(url)
                                                        && b.line() == line
                                                        && b.serverId() != null));
    }

    protected CompletableFuture<Object> runScript(final String fileName, final String source) {
        engine.put(TestEngine.FILENAME, fileName);
        final CompletableFuture<Object> done = new CompletableFuture<>();
        worker.submit(
                () -> {
                    try {
                        done.complete(engine.eval(source));
                    } catch (final Throwable t) {
                        done.completeExceptionally(t);
                    }
                });
        return done;
    }

    protected <T> T await(final CompletableFuture<T> future) {
        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT);
        while (System.nanoTime() < deadline) {
            ui.pump();
            if (future.isDone()) {
                return future.getNow(null);
            }
            try {
                Thread.sleep(5);
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        throw new AssertionError("future not done within " + TIMEOUT + "s");
    }

    // ---- tests ----

    @Test
    public void attachReplaysScripts() {
        runScript("first.js", "1 + 1;");
        attach();
        // after attach, Debugger.enable replays the parsed script
        pumpUntil(() -> recorder.scripts.stream().anyMatch(s -> s.url().endsWith("/first.js")));
        assertTrue(recorder.scripts.stream().anyMatch(s -> s.url().endsWith("/first.js")));
    }

    @Test
    public void clearScriptsDropsScriptsButKeepsBreakpointsAndConnection() {
        attach();
        setBreakpoint("file:///work/keep.js", 1);
        runScript("gone.js", "1 + 1;");
        pumpUntil(() -> !session.scripts().isEmpty());
        assertTrue(recorder.scripts.stream().anyMatch(s -> s.url().endsWith("/gone.js")));
        final int before = recorder.cleared;

        // the host clears the engine's script registry - no disconnect
        engine.debugger().clearScripts();

        pumpUntil(() -> recorder.cleared > before);
        assertTrue(session.scripts().isEmpty(), "scripts should be cleared");
        assertEquals(session.state(), DebugSession.State.RUNNING, "connection stays up");
        // the breakpoint survives - it is client-owned and re-resolves as scripts parse
        assertTrue(
                session.breakpoints().stream()
                        .anyMatch(b -> "file:///work/keep.js".equals(b.url()) && b.line() == 1),
                "breakpoint should survive the clear");
    }

    @Test
    public void reattachingAfterAClearDoesNotReplayTheOldScripts() {
        // debug one snippet, then detach - like closing the debugger window
        attach();
        runScript("old.js", "1 + 1;");
        pumpUntil(() -> !session.scripts().isEmpty());
        session.detach();
        pumpUntil(() -> session.state() == DebugSession.State.DETACHED);

        // the host clears the engine's registry before reopening on another snippet
        engine.debugger().clearScripts();

        // reattaching replays nothing - the Sources do not show the previous snippet
        attach();
        assertTrue(
                session.scripts().isEmpty(), "the previous snippet's script must not be replayed");
    }

    @Test
    public void reattachingWithoutAClearReplaysTheScripts() {
        // debugging the same sample again (no clear): the engine still holds its
        // scripts, so Debugger.enable replays them - the Sources are not empty
        attach();
        runScript("keep.js", "1 + 1;");
        pumpUntil(() -> !session.scripts().isEmpty());
        session.detach();
        pumpUntil(() -> session.state() == DebugSession.State.DETACHED);

        attach();
        pumpUntil(() -> session.scripts().stream().anyMatch(s -> s.url().endsWith("/keep.js")));
        assertTrue(
                session.scripts().stream().anyMatch(s -> s.url().endsWith("/keep.js")),
                "the script must be replayed on reattach");
    }

    @Test
    public void aBreakpointSetBeforeTheScriptHitsAfterRun() {
        attach();
        // the script does not exist yet; set the breakpoint by url
        final String url = "file:///work/loop.js";
        setBreakpoint(url, 1);
        engine.put(TestEngine.FILENAME, "loop.js");
        // give the url the shape the engine will report (file:///.../loop.js won't match a bare
        // name)
        // so run with a matching url via the FILENAME the server turns into a url
        final CompletableFuture<Object> done = runScriptAtUrl(url, "var a = 1;\na = a + 1;\na;");
        pumpUntil(() -> recorder.lastPause != null);
        assertEquals(session.state(), DebugSession.State.PAUSED);
        assertEquals(recorder.lastPause.frames().get(0).line(), 1);
        session.resume();
        await(done);
    }

    /**
     * Runs a script that reports a stable url matching a by-url breakpoint: an appended {@code //#
     * sourceURL} directive fixes the url across runs (the engine otherwise mints a fresh {@code
     * a fresh url per eval) without shifting the real code's line numbers.
     */
    protected CompletableFuture<Object> runScriptAtUrl(final String url, final String source) {
        engine.put(TestEngine.FILENAME, url);
        final String withUrl = source + "\n//# sourceURL=" + url + "\n";
        final CompletableFuture<Object> done = new CompletableFuture<>();
        worker.submit(
                () -> {
                    try {
                        done.complete(engine.eval(withUrl));
                    } catch (final Throwable t) {
                        done.completeExceptionally(t);
                    }
                });
        return done;
    }

    @Test
    public void framesScopesEvaluateAndProperties() {
        attach();
        final String url = "file:///work/vars.js";
        setBreakpoint(url, 2);
        final CompletableFuture<Object> done =
                runScriptAtUrl(url, "var x = 41;\nvar y = { a: 1 };\ny;");
        pumpUntil(() -> recorder.lastPause != null);

        // evaluate on the frame sees the local
        final RemoteValue x = await(session.evaluate("x + 1"));
        assertEquals(((Number) x.value()).intValue(), 42);

        // the scope chain has a local scope with an object we can read
        final RemoteValue localScope =
                recorder.lastPause.frames().get(0).scopeChain().get(0).object();
        assertNotNull(localScope.objectId());
        final List<PropertyEntry> props = await(session.properties(localScope.objectId()));
        assertTrue(props.stream().anyMatch(p -> p.name().equals("x")), "scope had: " + props);

        session.resume();
        await(done);
    }

    @Test
    public void attachingWhilePausedShowsThePauseNotRunning() throws Exception {
        // the script freezes at its first statement before any session attaches
        final Debugger dbg = engine.debugger();
        dbg.pauseOnStart();
        final String url = "file:///work/frozen.js";
        final CompletableFuture<Object> done = runScriptAtUrl(url, "var a = 1;\na = a + 1;\na;");
        final long deadline = System.currentTimeMillis() + TIMEOUT * 1000;
        while (dbg.currentPause() == null && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertNotNull(dbg.currentPause(), "the script must freeze at start");

        // attach now: the server replays Debugger.paused from inside its enable
        // handler, so it arrives just before the enable response. The session
        // must end up PAUSED - the enable-response callback must not clobber the
        // state the just-arrived paused event set.
        attachSession();
        pumpUntil(() -> session.state() == DebugSession.State.PAUSED);
        assertEquals(session.state(), DebugSession.State.PAUSED);
        assertNotNull(recorder.lastPause, "the late client must receive the replayed pause");
        assertTrue(recorder.lastPause.frames().size() >= 1, "with a call stack");

        session.resume();
        await(done);
    }

    @Test
    public void stalePropertyResultsAreDroppedAfterResume() {
        attach();
        final String url = "file:///work/stale.js";
        setBreakpoint(url, 1);
        final CompletableFuture<Object> done = runScriptAtUrl(url, "var o = { a: 1 };\no;");
        pumpUntil(() -> recorder.lastPause != null);
        final RemoteValue scope = recorder.lastPause.frames().get(0).scopeChain().get(0).object();
        // resume first, then ask for properties captured against the old pause serial
        session.resume();
        await(done);
        // resuming past the last statement finishes the script, which the server
        // now signals by closing the connection - so the session leaves PAUSED
        // (to RUNNING, then DETACHED on the close), never necessarily resting in
        // RUNNING. What this asserts is that the resume was processed.
        pumpUntil(() -> session.state() != DebugSession.State.PAUSED);
        final List<PropertyEntry> props = await(session.properties(scope.objectId()));
        assertTrue(props.isEmpty(), "expected the stale fetch to be dropped, got " + props);
    }

    @Test
    public void steppingAdvancesLineByLine() {
        attach();
        final String url = "file:///work/step.js";
        setBreakpoint(url, 0);
        final CompletableFuture<Object> done =
                runScriptAtUrl(url, "var a = 1;\nvar b = 2;\nvar c = 3;\nc;");
        pumpUntil(() -> recorder.lastPause != null);
        assertEquals(recorder.lastPause.frames().get(0).line(), 0);
        session.stepOver();
        pumpUntil(
                () -> recorder.lastPause != null && recorder.lastPause.frames().get(0).line() == 1);
        session.stepOver();
        pumpUntil(
                () -> recorder.lastPause != null && recorder.lastPause.frames().get(0).line() == 2);
        session.resume();
        await(done);
    }

    @Test
    public void detachAndReattachReArmsBreakpoints() {
        attach();
        final String url = "file:///work/rearm.js";
        setBreakpoint(url, 1);
        // first run hits
        CompletableFuture<Object> done = runScriptAtUrl(url, "var a = 1;\na = a + 1;\na;");
        pumpUntil(() -> recorder.lastPause != null);
        session.resume();
        await(done);
        // the script finishes on resume, so the server closes the connection;
        // the session leaves PAUSED rather than resting in RUNNING (see the
        // stale-property test). detach() below is then a no-op, which is fine.
        pumpUntil(() -> session.state() != DebugSession.State.PAUSED);

        session.detach();
        ui.pump();
        assertEquals(session.state(), DebugSession.State.DETACHED);
        // the breakpoint definition survives
        assertEquals(session.breakpoints().size(), 1);

        recorder.lastPause = null;
        attach(); // re-arms
        done = runScriptAtUrl(url, "var a = 1;\na = a + 1;\na;");
        pumpUntil(() -> recorder.lastPause != null);
        assertEquals(recorder.lastPause.frames().get(0).line(), 1);
        session.resume();
        await(done);
    }

    @Test
    public void detachWhilePausedResumesTheScript() {
        attach();
        final String url = "file:///work/hang.js";
        setBreakpoint(url, 0);
        final CompletableFuture<Object> done = runScriptAtUrl(url, "var a = 1;\na;");
        pumpUntil(() -> recorder.lastPause != null);
        assertEquals(session.state(), DebugSession.State.PAUSED);
        // detach must resume first, or the worker thread would hang forever
        session.detach();
        ui.pump();
        await(done); // completes only if the script was released
    }

    @Test
    public void consoleLogReachesTheConsole() {
        attach();
        runScriptAtUrl("file:///work/log.js", "console.log('hello', 42);");
        pumpUntil(() -> !recorder.console.isEmpty());
        assertEquals(recorder.console.get(0).kind(), ConsoleEntry.Kind.LOG);
        assertEquals(recorder.console.get(0).text(), "hello 42");
    }

    @Test
    public void printReachesTheConsole() {
        attach();
        runScriptAtUrl("file:///work/print.js", "print('from print', 7);");
        pumpUntil(() -> !recorder.console.isEmpty());
        assertEquals(recorder.console.get(0).kind(), ConsoleEntry.Kind.LOG);
        assertEquals(recorder.console.get(0).text(), "from print 7");
    }

    @Test
    public void watchesAreRememberedInOrder() {
        session.addWatch("a + b");
        session.addWatch("c");
        session.addWatch("a + b"); // duplicate ignored
        assertEquals(session.watches(), List.of("a + b", "c"));
        assertEquals(recorder.watches, List.of("a + b", "c"));
        session.removeWatch("c");
        assertEquals(session.watches(), List.of("a + b"));
        assertEquals(recorder.watches, List.of("a + b"));
    }
}

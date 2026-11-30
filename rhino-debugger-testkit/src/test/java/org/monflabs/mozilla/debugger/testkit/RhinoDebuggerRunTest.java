/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.testkit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.monflabs.mozilla.api.debugger.BreakpointRequest;
import org.monflabs.mozilla.api.debugger.DebugListener;
import org.monflabs.mozilla.api.debugger.Debugger;
import org.monflabs.mozilla.api.debugger.Location;
import org.monflabs.mozilla.api.debugger.PausedEvent;
import org.monflabs.mozilla.javascript.Context;
import org.monflabs.mozilla.javascript.ContextFactory;
import org.monflabs.mozilla.javascript.modules.Module;

/** A run ends when its outermost Context is exited, not each time the stack of frames empties. */
class RhinoDebuggerRunTest {
    private final ContextFactory factory = new ContextFactory();
    private final Debugger debugger = Debugger.of(factory);
    private final List<String> log = new CopyOnWriteArrayList<>();

    @AfterEach
    void tearDown() {
        debugger.close();
    }

    /** Pauses at the start, then steps over to the end, logging each pause and the end. */
    private void stepThrough() {
        debugger.addListener(
                new DebugListener() {
                    @Override
                    public void paused(PausedEvent event) {
                        Location at = event.frames().get(0).location();
                        log.add(at.script().url() + ":" + at.line());
                        event.stepOver();
                    }

                    @Override
                    public void executionFinished() {
                        log.add("finished");
                    }
                });
        debugger.pauseOnStart();
    }

    private static final Map<String, String> GRAPH =
            Map.of(
                    "main.js",
                    "import { m } from './app.js';\nvar r = m;\nexport { r };\nr++;",
                    "app.js",
                    "import { n } from './counter.js';\nexport const m = n + 1;",
                    "counter.js",
                    "export const n = 1;\nexport function f() {\n  return n;\n}");

    private void runGraph() {
        Object origin = new Object();
        factory.call(
                cx -> {
                    cx.setLanguageVersion(Context.VERSION_ECMASCRIPT);
                    cx.setModuleLoaders(
                            (specifier, referrer) -> {
                                String name = specifier.substring(2);
                                return Module.source(name, GRAPH.get(name), origin);
                            });
                    return cx.evaluateModule(
                            cx.initStandardObjects(),
                            Module.source("main.js", GRAPH.get("main.js"), origin));
                });
    }

    @Test
    void steppingOverGoesThroughEveryModuleOfAGraph() {
        stepThrough();
        runGraph();
        // the modules' statements in evaluation order: no stop in the code that instantiates a
        // module, on an import or on an export list, and the run ends once
        assertEquals(
                List.of("counter.js:0", "app.js:1", "main.js:1", "main.js:3", "finished"), log);
    }

    @Test
    void aBreakpointOnTheFirstLineOfAModuleHitsOnlyItsStatement() {
        List<String> hits = new CopyOnWriteArrayList<>();
        debugger.addListener(
                new DebugListener() {
                    @Override
                    public void paused(PausedEvent event) {
                        hits.add(event.frames().get(0).location().script().url());
                        event.resume();
                    }
                });
        debugger.setBreakpoint(BreakpointRequest.at("counter.js", 0));
        debugger.setBreakpoint(BreakpointRequest.at("app.js", 0));
        runGraph();
        // each once: not in the code that instantiates counter.js, nor in the getter of n that
        // app.js reads; the breakpoint on the import of app.js moves to its next statement
        assertEquals(List.of("counter.js", "app.js"), hits);
    }

    @Test
    void steppingOverGoesOnIntoTheJobsAfterTheScript() {
        stepThrough();
        factory.call(
                cx ->
                        cx.evaluateString(
                                cx.initStandardObjects(),
                                "var r = 0;\nPromise.resolve().then(() => {\n  r = 1;\n});",
                                "jobs.js",
                                1,
                                null));
        assertEquals(List.of("jobs.js:0", "jobs.js:1", "jobs.js:2", "finished"), log);
    }
}

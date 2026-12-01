# Debugging scripts

Monflabs Rhino has a debugger with four parts. Each one builds on the one before.

| Part | Module | What it is |
|---|---|---|
| **Neutral API** | `rhino` (`org.monflabs.mozilla.api.debugger`) | `Debugger`, `PausedEvent`, `Breakpoint`, `DebugFrame`... The same API as Nashorn's, so a front end works with either engine. Lines are zero-based. |
| **CDP server** | `rhino-debugger` | The Chrome DevTools Protocol over a WebSocket or in memory (`Debugger` and `Runtime` domains). |
| **Swing debugger** | `rhino-debugger-ui` | A `DebuggerPanel` for your own application: source, breakpoints, call stack, watches, scopes, console. |
| **Contract tests** | `rhino-debugger-testkit` | `DebuggerContractTest`: the tests any implementation of the API has to pass. |

The debugger works on **interpreted code only**: `Debugger.of(factory)` makes the contexts of that factory interpreted.
It needs no language version; it is a host choice, not a behavior change.

## Attach a debugger

```java
ContextFactory factory = new ContextFactory();
Debugger debugger = Debugger.of(factory);          // before any Context is created
TopLevel scope = factory.call(Context::initStandardObjects);
debugger.registerContext(scope, "global");         // lets a client evaluate before a script runs

try (CdpServer.Handle handle =
        CdpServer.open(debugger, InspectOptions.parse("127.0.0.1:9229", false))) {
    debugger.pauseOnStart();                       // wait at the first statement
    factory.call(cx -> cx.evaluateString(scope, source, "app.js", 1, null));
}
```

- Chrome (`chrome://inspect`, Configure, `127.0.0.1:9229`), VS Code (an attach configuration) and any CDP client can attach.
- A script is known by the source name given to the engine (`app.js` above); a breakpoint by url matches that name.
  Rhino does not read `//# sourceURL`.
- A host `console` is reported to the debugger by calling `debugger.consoleCalled(type, args)`.
- A `Debugger` belongs to a `ContextFactory`: create it before the contexts you want to debug.
- Pausing, stepping, conditional breakpoints, pause on exceptions, evaluation in a frame and terminating a paused script
  are all in the API; `Runtime.terminateExecution` stops a script that is running.

## Debug in a window of your application

```java
DebuggerPanel panel = new DebuggerPanel(new Font(Font.MONOSPACED, Font.PLAIN, 13), false);
InProcessCdpServer.Handle handle = InProcessCdpServer.open(debugger, InspectOptions.parse("", false));
panel.attach(handle.clientChannel());              // in memory: no socket
```

Ask for `debugger.pauseOnStart()` and start the script once the panel is connected (`panel.onConnectionChange`).

- **Threads.** The paused script and the CDP session send from different threads; the in-process server delivers their
  messages one at a time, as a socket does (since 2026-11-25). A `DebugSession` belongs to the executor given to its
  constructor (the event dispatch thread for the panel).
- **Detaching and attaching again** can be done in a row: what a previous connection still reports is dropped, and
  detaching while a connection is being opened cancels it (since 2026-11-25). An in-process channel is used once: open a
  new one to attach again. A WebSocket server accepts one client at a time: a new client waits up to 2 seconds for the
  previous one to finish closing (since 2026-11-26), and is refused if it is still attached.
- **Breakpoints are set asynchronously.** `DebugSession.toggleBreakpoint` returns before the server has the breakpoint:
  a program that starts a script right after waits until `Breakpoint.serverId()` is set. Breakpoints are kept across a
  detach, and the session is `RUNNING` again only once the server has them back.
- **The end of a run** is when the thread leaves the outermost `Context` the script paused in: `executionFinished` is
  reported then, and the CDP server closes its connection, as a Node inspector does when its process exits. Every module
  of a module graph, and the jobs of an event loop run in that Context, are part of the run (since 2026-11-30).
- **Modules** are stepped through in evaluation order, a dependency before the module that imports it. Imports and
  export lists run nothing: the debugger does not stop there, and a breakpoint on one moves to the next statement.
- **Closures** show all the variables of their function: code compiled for a debugger keeps them in the activation
  object, where the interpreter otherwise keeps those that no nested function refers to in registers (since
  2026-11-30).
- **The source**: while paused, the mouse over a variable shows its value in a tooltip, an object as a tree that opens,
  and the context menu adds the selected text to the watches (since 2026-11-30).
- **Watches** are evaluated in the selected frame at each pause, when another frame is selected, and when one is added
  while paused (since 2026-11-30). A value that is an object opens to its properties, as in the Scope pane (since
  2026-11-30). A step keeps the Watch and Scope panes as they were, with what is open still open, and updates their
  values in place; when the debugger detaches, they are emptied, the watches keeping their expressions. A right-click opens a menu to edit or remove a watch, add one, or remove them all;
  `DebugSession.SessionListener.watchesChanged` reports the expressions added and removed.

## In the playground

`./gradlew :rhino-playground:run`. **Debug** runs the script in the interpreter under the debugger, paused at its
first statement, in a window attached in memory. **External debugger** does the same and serves CDP on a port (9229 by
default) for Chrome DevTools or an IDE; it is off in the browser playground, since a web page cannot accept a connection.
**Stop** also ends a script paused in the debugger.

The **Scope** pane opens the innermost scope of the selected frame. Besides the local and closure scopes, a frame
shows the **Script** scope, the top-level `let`/`const` of the scripts, which are not properties of the global object;
in a module, the **module** scope (its variables) and its **imports** (since 2026-11-30).

## Implementing the API for another runtime

Depend on `rhino-debugger-testkit` in the test scope, extend `DebuggerContractTest` and implement `createFixture()`:
the debugger attached to your engine, and a way to run a script under a name. The CDP server and the Swing debugger work
with any implementation of `Debugger`.

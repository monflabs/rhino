# MONFLABS changelog

Changes made in the `org.monflabs.mozilla` fork of Rhino, newest first. Each entry says what changed, why, which
test262 slice moved, which behavior is gated by `Context.VERSION_ECMASCRIPT`, and the performance impact when
relevant. The entries before plan G
(2026-10-13) cite `BACKWARD_COMPATIBILITY.md` 2.1 to 2.46 by the numbers of the time: these are 1.17 to 1.62 today.

## Potential future changes

Candidates identified but not scheduled. Nothing here is implemented.

### Performance: the object model

The largest remaining gap with Nashorn is in property access. In the JavascriptPerformance run of 2026-10-23,
Nashorn ran `richards` in 5.7 s against 47 s for this fork, `deltablue` in 6.0 s against 33 s and `raytrace` in
4.8 s against 39 s; the fork is level with Rhino 1.8.0 on these three. Own-property lookups are the largest
compiled cost left (about 15%). Each object has its own slot map, so a call site cannot cache where a property is:
the attempts to make the lookup itself cheaper are in [OPTIMIZATION_DROPPED.md](OPTIMIZATION_DROPPED.md): 16.5 and
the direct slot-map calls gained alone and regressed `v8-richards` in the full run, and a per-site cache of own
slots only hits for a single object.

Nashorn shares a property map among the objects that have the same properties added in the same order, and its
call sites link against the map, so a property read is a map check and a field load. An investigation would:

- profile `richards`, `deltablue`, `raytrace` and the ubench property tests in compiled mode to measure the share
  of slot lookups, slot-map growth and prototype walks;
- prototype shared shapes for `NativeObject` and the objects built by constructors, with a per-site cache keyed by
  shape, and measure it on those files and in the full perf gate;
- list what it constrains: the public `ScriptableObject` and `SlotMap` API, embedders that subclass
  `ScriptableObject`, the thread-safe slot map, and both backends.

Effort: large, a rewrite of the object model. It is not observable, so it would not be gated.

### Language versions

Removing the `isLatestEcmaScript()` gates and deciding what remains of the JavaScript 1.x versions are recorded as
future work.

## 2026.0

The Maven version is `2026.0` (it was `2.0.0-SNAPSHOT`).

### Debugger: values under the mouse, watches from the source, and the columns (2026-11-30)

Not gated, no engine change. Tests: `SourceViewTest`, `DebuggerPanelTest`.

- While paused, the mouse over a variable of the source shows its value in a tooltip, as in Chrome: the identifier
  with the member accesses before it (`obj.prop` over `prop` of `obj.prop.leaf`), evaluated in the selected frame;
  not an optional chain or a computed member, which could mean another thing, nor a keyword other than `this`.
- An object under the mouse is shown in a popup, as a tree that opens like the Scope pane's, one level opened (its
  tooltip was one line, `v: Object`). The popup stays while the mouse is on its expression or in it, and goes a
  moment after the mouse left both, or at the next pause or resume; it comes back over the same expression. The values
  appear after half the delay of the other tooltips.
- The context menu of the source has **Add to Watches**, for the selected text.
- The debugger's columns start at shares of its width: the scripts at 15% (at least 120 pixels), the sidebar at 25%
  (at least 220), the source the rest. The source had 560 pixels and the sidebar all the rest, which in a wide
  window was most of it.

### Debugger: the Scope and Watch panes keep what is open (2026-11-30)

Not gated, no engine change. Tests: `PropertyTreeTest`, `ScopesPanelTest`, `WatchPanelTest`.

- Each refresh of the Scope and Watch panes, a pause, a step or another frame selected, emptied and rebuilt their
  tree: it flashed, and everything opened was closed again. A refresh is now merged into the tree (`PropertyTree`):
  a row is known by its key (a scope's label, a watch's expression, a property's name), the rows that remain keep
  their node and only those whose value changed are repainted, and an opened object fetches its properties again and
  merges them the same way. What is open is remembered by its path of keys, so a scope or a property that goes away,
  with another frame, and comes back opens as it was.
- On resume the panes were emptied: they keep their rows, greyed, until the next pause merges its own, so a step
  updates them in place. The innermost scope still opens the first time it is shown; closed, it stays closed.
- When the debugger detaches, by `detach()` or because the connection closed (a script that ran to its end), the
  call stack and the Scope pane are emptied and the watches drop their values, keeping their expressions; they were
  left showing the last pause, greyed.

### Playground: the Documentation button (2026-11-30)

Not gated, no engine change.

- The browser playground's link to the documentation was an element of the page laid over the top right corner,
  above the playground's own windows: it hid the controls of the debugger window's title bar. The link is gone; a
  **Documentation** button at the right end of the toolbar opens the documentation, in a new tab of the browser
  (`PlaygroundCheerpJ.openDocumentation`, implemented by the page) or, for the desktop application, in the system's
  browser (`PlaygroundFrame.onDocumentation` sets how).

### Debugger: closures, watched objects and the window's layout (2026-11-30)

Not gated, no change of language behavior. Tests: `RhinoDebuggerScopesTest`, `WatchPanelTest`, `DebuggerPanelTest`.

- A closure scope showed only the variables that a nested function refers to: the others live in registers of the
  interpreter (an optimization of `VERSION_ECMASCRIPT`), not in the activation object, and are gone once the function
  returns. Code compiled for a debugger (`CompilerEnvirons.isDebuggerAttached()`, set when the `Context` has one)
  keeps all its variables in the activation, so a closure shows them all.
- A watch showed its value on one line (`items: Array(2)`), which could not be opened. The Watch pane is a tree, like
  the Scope pane, whose object values open to their properties.
- The Watch and Scope panes share their tree (`PropertyTree`).
- The debugger's console starts at a seventh of its height, and the playground opens the debugger window at 90% of
  the width of its window and 7/9 of its height, centered on it.

### Debugger: the variables of a paused frame (2026-11-30)

Not gated, no change of language behavior. Tests: `RhinoDebuggerScopesTest`, `ScopesPanelTest`.

- The top-level `let`/`const` of a script were in no scope: they live in the `TopLevel` scope, not on the global
  object, which is what the global scope lists. A frame now has a **Script** scope with them (CDP `script`), before
  the global one; a binding in its temporal dead zone shows as `undefined`.
- In a module, the scope of the module listed the internal `$$module$record$$`, its default export was
  `$$module$default$$`, and its imports were an empty closure scope. The scope is named `module` and shows `default`,
  the imports are a closure scope named `imports` (`ModuleScope.getIds()` returns them), and an import read in its
  temporal dead zone is shown as throwing instead of failing the listing.
- Every closure scope had the name of the paused function; a closure has no name now.
- The Scope pane of the debugger window showed every scope closed: it opens the innermost one, as Chrome does.
- The browser playground offered **External debugger**, which cannot work there: a web page cannot accept the
  connection of Chrome DevTools or an IDE. The button is disabled, with a tooltip that says why.

### Debugger: stepping through modules (2026-11-30)

`executionFinished` and the line-1 frames of modules are fixed in all versions, as is the stack of interpreted frames
with no line (`BACKWARD_COMPATIBILITY.md` 1.116). Tests: `RhinoDebuggerRunTest`, `ModuleTest`.

- Stepping over the first statement of a module ended the debugging session, in the playground's
  `ecmascript-support/es2015/modules` sample among others. The debugger reported `executionFinished` each time the stack
  of frames of a thread emptied after a pause, and a module graph empties it once per module: the CDP server, which
  closes the connection on `executionFinished` as a Node inspector does when its process exits, closed it after the first
  module. A run now ends when the thread leaves the outermost `Context` it paused in, so every module of a graph, and the
  jobs of an event loop run in that Context, are part of it; a step still pending then is dropped.
- The code that instantiates a module and the getters of its exports were on line 1 of the module: the debugger stopped
  there before each module ran, and a breakpoint on line 1 hit at instantiation and on every read of an export. They have
  no line now, and neither have imports and export lists, which run nothing; the debugger stops at the first statement
  of each module, in evaluation order. The first line of a module's body is a statement, not the header line the
  debugger skips when it enters a function.
- An error raised in such a getter, as reading an import of a cycle before its initialization, was placed at line 1 of
  the exporting module. Like compiled mode, interpreted mode now places an error at the nearest frame that has a line,
  the read, and leaves frames with no line out of the stack.

### Debugger: the Watch pane (2026-11-30)

Not gated, no engine change. Tests: `DebugSessionTest`, `WatchPanelTest`.

- In the Swing debugger, a watch added while paused showed only its expression: watches were evaluated at each
  pause and on a frame change, never when one was added. The session now reports added and removed watches, and the
  debugger evaluates them at once when paused.
- A right-click removed a watch at once, and a right-click below the last row removed the last watch. It now opens a
  menu, as in the breakpoint list: Edit and Remove on a row, Add and Remove all anywhere.

### Typed array element writes check the bounds once (2026-11-28)

No behavior change, nothing gated. Tests: `TypedArrayElementWriteTest`.

- An element write to a typed array checked the bounds two or three times, each time recomputing the view's end from
  its buffer for resizable buffers (ES2024), and converted a number that was already one. A fixed-length view on a
  buffer that cannot be resized now compares the index with its length, and `js_set` alone checks the bounds, after
  the conversion (`OPTIMIZATION.md`, "Typed array element writes check the bounds once"). Call sites that see several
  kinds of typed arrays: −25%; Octane `gbemu` under `-Xbatch`: +5.7% under `VERSION_ES6`, level under
  `VERSION_ECMASCRIPT`. Perf gate: no regression.

### Debugger: attaching again over a WebSocket (2026-11-26)

Not gated, no engine change. Tests: `CdpServerTest`.

- A client that dropped its socket without a WebSocket close left its connection open for the server, which then
  refused every new client with "Another client is already attached" until it was restarted.
- A client that attached right after closing could be refused: the server replied to the close before it marked the
  connection closed. A new client now waits up to 2 seconds for the previous session to end; a second client while
  the first is still attached is refused as before.

### Compile time: three costs removed, the rest accepted (2026-11-25)

No behavior change, nothing gated. The gate against `perf-baseline` failed on the compilation of `earley-boyer`:
interpreted `VERSION_ECMASCRIPT` +14% to +29% depending on what ran before it, interpreted `VERSION_ES6` +9% to +15%,
compiled `VERSION_ES6` +8% to +12%. Timed phase by phase, every phase was slower, in both versions.

- Three costs paid in every version are removed (`OPTIMIZATION.md`, "Three costs removed"): ten type checks on every
  node of the tree for the wrappers of statements (`IRFactory.transform`), a call per character of an identifier that
  the lexer no longer inlines (`TokenStream.isIdentifierPart`), and a walk over each function to find whether it reads
  `this` (`CodeGenUtils.readsThis`, now a flag set by `NodeTransformer`). Fully warmed up, interpreted compilation goes
  from +10% to +6% (`VERSION_ES6`) and from +20% to +16% (`VERSION_ECMASCRIPT`) over `perf-baseline`.
- The rest is accepted: the analyses of `VERSION_ECMASCRIPT` (where variables live, the dead zone, what closures capture),
  with no single hotspot (an attempt dropped, `OPTIMIZATION_DROPPED.md`), and compiled `VERSION_ES6`, level once warm,
  which the gate measures before the JIT has compiled the larger compiler. Their bands are 30% and 15%, kept by a
  recalibration (`ACCEPTED` in `buildtools/perf-calibrate.py`). Gate at the end: +9.6%, +4.2% and +8.3%, no regression.

### `MONFLABS_PLAN.md` removed (2026-11-26)

The plan is obsolete. The links to it in `AGENTS.md`, `BACKWARD_COMPATIBILITY.md`, `OPTIMIZATION.md`, the documentation site
and `doc/CONFORMANCE_MONFLABS.md` are removed. The entries below that name it are history.

### Playground: the URL names the sample (2026-11-25)

Not gated, no engine change. Test: `SampleLibraryTest`; the page itself checked in a browser.

- In the browser playground, the URL names the sample shown (`?sample=getting-started/hello`), and is updated when
  another one is selected, without a reload or a history entry; the page's title follows. Opening such a URL opens that
  sample; an unknown name opens the last sample shown, as before.
- The name is the sample's folders without their numbers, in lower case with hyphens (`Sample.urlName`; the scratchpad
  is `scratch`). The page passes it as `--sample=NAME`, which the desktop playground also accepts, and the playground
  updates the URL through a native method that the page implements (`PlaygroundCheerpJ.showInUrl`).

### Playground: debugging again after a stopped run in the browser (2026-11-25)

Not gated, no engine change. Test: `DebugRunTest` (the defect itself only shows under CheerpJ, where it was checked by
hand).

- In the browser playground, once a script paused in the debugger was stopped (its window closed, or Debug clicked
  again), every later debug run ended at its first pause with "script terminated by the debugger". Stop interrupted the
  thread of the scripts, and CheerpJ throws from the next wait of a thread that was interrupted even when its interrupt
  status was cleared; the debugger takes that for a termination.
- `ScriptRunner.stop` no longer interrupts a script paused in the debugger, which it terminates; a run that was
  interrupted otherwise consumes the interrupt at its end, and none reaches the thread afterwards.

### Debugger: lost messages and stale connections (2026-11-25)

Not gated, no engine change. Tests: `ServerEndTest`, `DebugSessionReattachTest`.

- The in-process server end sent messages from the paused script's thread and the session's at the same time,
  although `CdpTransport.send` may be called from any thread: the client mixed them up and dropped both.
- `DebugSession` handled the events and the close of a previous connection, which run later on its executor, as those
  of the current one: attaching right after detaching could end detached. Detaching while connecting now cancels.
- The tests of `rhino-debugger-ui` wait until the server has a breakpoint before they run the script.

### Named class expressions in a parameter list (2026-11-25)

A defect that no script can rely on (a miscompilation), in code that only `VERSION_ECMASCRIPT` accepts. Test:
`ClassInParametersTest`.

- `(function (a = class q {}, b) {})` failed to compile, and the interpreter mixed up its variables: the name of the
  class took the index of a parameter declared after it (`ScriptNode.addSymbol` puts the parameters first). In an arrow
  function, the name was a variable of the enclosing function.

### The temporal dead zone of global bindings, parameters and `for` heads at run time (2026-11-25)

Gated by `VERSION_ECMASCRIPT` (`BACKWARD_COMPATIBILITY.md` 1.2, 1.2b and 1.115). Test: `TemporalDeadZoneRuntimeTest`.

- **Global `let`, `const` and classes**: a function of another script, or of `new Function`, could assign them before
  their declaration. `ScriptRuntime.setName` and `strictSetName` check the global binding; the declaration itself
  stores with `initName` (`Node.LEXICAL_INIT_PROP`). The cached stores of `GlobalNameCache` are unchanged: they already
  left an uninitialized binding to `setName`.
- **Parameters**: eval code and closures in the parameter list did not see the later parameters in their dead zone, an
  assignment in a default value (`a = (b = 1), b`) was not checked, and `a = b++, b` failed to compile. When eval code or
  a closure of the list may refer to a parameter not initialized yet (`IRFactory.findUninitializedParams`), the
  parameters start uninitialized and are initialized in order from the values passed; such a function keeps its
  variables by name (no register, no fixed position). Other functions are unchanged.
- **Patterns of parameters**: their default values and computed keys could read the names that come later
  (`{a = b, b}`, `{b = a}, a`); they are checked at compile time, as the default values of plain parameters were. The
  check leaves the names that a class of the default value declares itself: `(a = class b {...}, b)` failed to compile.
- **Parameters with both default values and patterns** are initialized in their order; the patterns came first.
- **`for (let ...)` heads**: the initializers resolved the names of the head outside of the loop. The bindings are
  created uninitialized when an initializer has a closure or a direct eval.

### Assignments in eval code to a `let` in its temporal dead zone (2026-11-25)

Gated by `VERSION_ECMASCRIPT`, already described in `BACKWARD_COMPATIBILITY.md` 1.2. test262 does not cover it. Test:
`TemporalDeadZoneWritesTest`.

- `(function () { eval('x = 1'); let x; })()` did not throw a ReferenceError: the checks of writes are placed where the
  compiler sees the declaration, and eval code does not see those of the code around it (its reads were checked).
  The same goes for a `const` (a TypeError before), a class, a block, a global `let` and an indirect eval.
- `NodeTransformer` marks the assignments of eval code that are not to a lexical binding of its own
  (`Node.TDZ_BOUND_PROP`), and the interpreter, which runs all eval code, checks the binding that was found before
  the store (`CHECK_BOUND_TDZ`). Properties of `with` objects and of the global object are not read. Other code has no
  new check.

### Cheaper compilation of small scripts and of scripts without `let` (2026-11-25)

No behavior change, nothing gated; `test262.properties` is unchanged. Test: `LexicalBindingsFlagTest`. The perf gate
against `perf-baseline` had `evalcache` and `compile.earley-boyer` beyond their bands, from compile-time work added
by several commits (found by bisecting). See "Compile-time work only where it is needed" in
[OPTIMIZATION.md](OPTIMIZATION.md).

- The temporal dead zone is not checked in a script that declares no `let`, `const` or class, and an enclosing `with`
  is only looked up when the check needs it. `AstRoot.hasNoLexicalBindings` is new.
- Scope sets of `NodeTransformer` allocated on use; no stream in `JSDescriptor.Builder.build`; a cheaper order of the
  checks in `VariableAllocation.markOuterVar`; a bit table for the ASCII identifier characters.
- Perf gate against the previous commit, two runs: `run.evalcache` compiled −13% to −18%, interpreted −7% to −14%,
  `compile.earley-boyer.int.ecma` −7%. The flags of these runs (`stringmethods.cmp.ecma`, `typedarray.cmp.ecma`, then
  `v8-splay.cmp.es6`) are JIT states: the compiled classes of the three scripts are byte-identical, alone they are
  level, and the previous commit also reaches the slow mode of `stringmethods`. Against `perf-baseline`, `evalcache`
  is back in its band; `compile.earley-boyer` is not: interpreted `VERSION_ECMASCRIPT` +19.9% and compiled `VERSION_ES6`
  +10.2%, against a band of 10% (interpreted ES6 +7.8%, compiled ECMASCRIPT +6.8%; gate of 2026-11-25 at `43688e5ec`,
  idle machine; a first run on a busy one had +26%, +14% and +14%).

### Debugger: the neutral debugger API and its implementation (2026-11-24)

New Java API, nothing gated, no change to the engine's hot paths (the hooks are the existing `javascript.debug`
ones, so no perf gate run). Test: `DebuggerApiTest`.

- **`org.monflabs.mozilla.api.debugger`**: 22 neutral types ported from Nashorn's debugger API (`Debugger`,
  `DebugListener`, `Breakpoint`, `BreakpointRequest`, `PausedEvent`, `DebugFrame`, `DebugScope`, `ExecutionContext`,
  `TraceListener`, `DebugValues`, ...), lines and columns zero-based. `Debugger.of(ContextFactory)` returns the
  debugger of a factory.
- **`javascript.debuggerimpl.DebuggerImpl`**: implemented over the interpreter's `Debugger`/`DebugFrame` hooks. It
  registers as a `ContextFactory.Listener`, so every context of that factory is switched to interpreted mode
  (`optimizationLevel -1`) and gets the hooks. Supports breakpoints (by URL, regex or script id, with conditions,
  resolved to the next line with code), step into/over/out, pause on exceptions (`UNCAUGHT` is decided when the
  exception leaves the outermost frame, since the hooks do not tell whether a `catch` exists), `debugger`
  statements, `pauseOnStart`, `pause()`, `terminate()`, listeners, trace listeners, `clearScripts`, and evaluation in
  a frame or an execution context.
- Frames of top-level scripts evaluate against the global object: the interpreter's local-variable proxy holds
  no value for a top-level `var`.

### Debugger: `rhino-debugger`, a Chrome DevTools Protocol server (2026-11-24)

New module and Java API, nothing gated. Test: `CdpProtocolTest`, `CdpServerTest` (ported from Nashorn's, run
against a real WebSocket client).

- `org.monflabs.mozilla.debugger.CdpServer.open(Debugger.of(factory), InspectOptions.parse("9229", false))` listens
  for Chrome DevTools, VS Code or any CDP client (`Debugger`, `Runtime` domains; discovery over HTTP; an
  in-process transport for the Swing UI).
- Engine additions it needed, all in the neutral API or the debug hooks: `Debugger.registerContext(global, name)`
  (so a client can evaluate before any script ran), `Debugger.consoleCalled(type, args)` (Rhino has no `console`;
  the host's console calls it), `debug.InstructionObserver` (called by `Context.observeInstructionCount`, every
  10,000 interpreter instructions, so `pause` and `Runtime.terminateExecution` reach a loop that stays on one
  line).
- A script's URL is its source name as given to the engine (`first.js`, not a file URL): breakpoints by URL match
  that name. `executionFinished` fires only for a run that paused, so a client that never paused stays attached.
- The first line event of a function (its declaration line) is not reported when the function has other lines, so
  stepping into a function stops at its first statement.


### Debugger: `rhino-debugger-ui`, a Swing debugger (2026-11-24)

- New module `rhino-debugger-ui`: a Swing debugger panel (`DebuggerPanel`, `DebugSession`, source view, call stack, scopes, console) that
  talks CDP, over WebSocket or in-process, to a `rhino-debugger` server. Adapted from Nashorn's `debugger-ui`; headless tests ported to
  JUnit 5 on a Rhino `TestEngine`.
- `DebugValues.ownProperties` of a `TopLevel` now lists the properties of its global object (`getGlobalThis()`), so the global scope of a
  paused frame shows the script's top-level variables.

### Debugger: the playground debugs (2026-11-24)

- `rhino-playground`: a **Debug** button runs the script in the interpreter under the debugger, paused at its first statement, in a
  `DebuggerPanel` window attached in memory (no socket); an **External debugger** button does the same but serves CDP on a port
  (default 9229) for Chrome DevTools or an IDE. **Stop** also ends a script paused in the debugger.
- `ScriptRunner.debug(...)` and `ScriptRunner.debugger()`: debug runs use a context factory of their own, so plain runs are unaffected.
  Test: `DebugRunTest`.

### Debugger: the contract test kit (2026-11-24)

- New module `rhino-debugger-testkit`: `DebuggerContractTest`, an abstract JUnit 5 class holding the contract of the neutral debugger
  API, so that a debugger of another runtime is validated by extending it and supplying a `Fixture`. Rhino's
  own debugger runs it in `RhinoDebuggerContractTest`; it replaces `DebuggerApiTest` of the `tests` module (same tests).

### Debugger: licensing of the ported code (2026-11-24)

- Every file of the debugger modules and of `api.debugger` carries the MPL 2.0 header; `NOTICE.txt` states that the code is adapted
  from Nashorn's debugger and relicensed under MPL 2.0.

### Playground: Debug after a finished session (2026-11-24)

- Clicking **Debug** while a debug window of a finished session was still open (for example minimized) did nothing, and the window
  could not be brought back. Now **Debug**, as in the Nashorn and GaltaJS playgrounds, always cancels the current session (stops
  the run, closes its window and server) and opens a fresh one, and the button stays enabled during a run; **Run** also closes
  the window.

### Debugger documentation (2026-11-24)

- `rhino-doc/site/debugger.md`: the debugger, from the API to the playground; linked from the sidebar and `features.md`.

### Perf gate of the debugger (2026-11-24)

`buildtools/perf-gate.sh 13b295adb` (before the debugger): no metric regressed beyond its tolerance; `:tests:test` passes.

### Defects: sort comparator, Symbols, Java arrays, sealed scopes (2026-11-23)

All versions (defects no script can rely on); `BACKWARD_COMPATIBILITY.md` 1.111 to 1.113 and 2.9. Test:
`EngineDefectsTest`.

- **Sort comparator**: a result of `-0` or `NaN` counts as 0 (it was ordered by `Double.compare`).
- **Symbols**: `WrapFactory.wrap` returns a `SymbolKey` as it is (a Symbol returned by Java was wrapped).
- **`Symbol.for` registry**: the JVM-wide registry was a `WeakHashMap` whose value refers to its key, so no entry was
  ever collected; it now holds its symbols through weak references and drops cleared entries.
- **Holes into Java arrays**: converting a sparse JavaScript array stored the `NOT_FOUND` marker; it is `undefined`.
- **`ClassShutter` and Java arrays**: the shutter is asked about the component type of an array.
- **Sealed scopes**: `Symbol.prototype`, `%TypedArray%` and `%TypedArray%.prototype` are sealed with the other standard objects
  (`BACKWARD_COMPATIBILITY.md` 1.114). Test: `EngineDefectsTest`.

### The open items of the documentation review (2026-11-23)

What the review of 2026-11-22 left open.

- **`Script(...)()` in a split function**, all versions. The legacy `Script` object runs in the scope of its
  caller. A function split into chunks (`Splitter`) has an activation that it would not have otherwise, since the
  chunks are nested functions, so the script saw and wrote the variables of a function too large for a class file
  and not those of a smaller one (compiled mode; `-Drhino.splitWeight=3` showed it). `IRFactory.initFunction`
  marks a function whose activation has no other reason (`FunctionNode.hasSplitActivation`,
  `JSDescriptor.hasSplitActivation`), and `NativeScript.call` runs the script in the scope the unsplit function
  would pass: without these activations and the block scopes inside them, which would be registers. A function
  with a `catch` clause or a closure has an activation either way, and nothing changes for it. Test:
  `MethodSplittingTest.scriptObjectCalledInASplitFunction`. Two cases still differ once split, both in a function
  that has an activation of its own (a closure, a `catch` clause): under `VERSION_ECMASCRIPT`, the script sees a
  variable that only the chunks share, which would be a register (`BACKWARD_COMPATIBILITY.md` 1.88); under
  `VERSION_ES6`, it does not see a `let` of a block that a chunk holds. Removing them needs the scope given to the
  script to hide names of an activation, not whole activations. A host function that evaluates code in the scope
  it is called with still sees a split activation.
- **A split generator returned the wrong value from a `finally` block**, all versions that split generators
  (`VERSION_ECMASCRIPT`). In a generator too large for a method, `try { yield 1; } finally { return 5; }` moved to
  a chunk called with `yield*`; a `return(9)` of the generator, forwarded to the chunk, made it return its state
  number (1) where the unsplit generator returns 5, and a `break` or `continue` in the `finally` block ended the
  generator instead of resuming it. A chunk that holds a `finally` block is now called in a labeled `try` whose
  `finally` leaves it when the chunk completed through one of its exits, which cancels the forwarded return so
  that the replays run; the chunk stores its state itself, and its `finally` blocks clear the exit mark while
  they run, so that an exception thrown after a `return` still propagates (`Splitter.delegation`). This was the
  stress failure of `RobustnessFixesTest`, wrongly taken for a test that inspects generated code. Test:
  `MethodSplittingTest.returnForwardedToAFinallyBlockThatLeaves`.
- **Stress mode** (`rhino.splitWeight=3`, `rhino.classUnits=3`): the two tests of `NewTargetDirectCallTest` that
  inspect the generated code are skipped in it, since a split function has an activation and is no direct call
  target.
- **`Reflect.get` under `VERSION_ES6`**, left as it is. With a missing property it returns the placeholder of
  `undefined` (`Undefined.SCRIPTABLE_UNDEFINED`, the Java object that stands for `undefined` where a `Scriptable`
  is required), as `Reflect.getOwnPropertyDescriptor` does: the value is `=== undefined`, its `typeof` is
  `"object"`, and reading a property of it does not throw. This is what a proxy whose `get` trap forwards to
  `Reflect.get` returns for `p[0]`, since the legacy path does not find an element by its string key. Returning
  `undefined` made `Reflect.getOwnPropertyDescriptor(o, "missing").value` a TypeError where stock Rhino gives
  `undefined`, a result a script can depend on, so the old modes keep it; `VERSION_ECMASCRIPT` is correct.
- **`typeof ({ *g() {} }).g.prototype` in compiled `VERSION_ES6`** is `"object"` where the base of the fork gave
  `"undefined"`. Not a regression: the interpreter gave `"object"`, and the compiled mode disagreed with it until
  the generator methods fix of 2026-10-11. Now documented as an all-versions fix in `BACKWARD_COMPATIBILITY.md`
  1.53; test `ReviewDefectsFollowUpTest.prototypeOfAGeneratorMethod`.
- **A compile spec numbers the first line 1** (`CompileSpec.Builder.lineno`): the default was 0, so a
  `ScriptCompileSpec` with a source mapper and no `lineno(1)` looked every position up one line too early
  (`BACKWARD_COMPATIBILITY.md` 2.8, `docs/source-maps.md`).
- **OSGi**: the bundle exports `org.monflabs.mozilla.javascript.modules` and the three `interpreterv2` packages,
  which `module-info.java` exports and `-exportcontents` lacked.
- **test262**: the folder `language/expressions/member-expression` is no longer skipped (one test, which passes).
- **Links**: the SCM URLs of the POMs, `Implementation-URL`, `githubPackagesRepo` and the build badge point to
  `monflabs/rhino`; the README links to the fork's documentation site and no longer to a javadoc.io page that
  does not exist.
- **Documentation**: `AGENTS.md` states the three goals, the default language version, what M15 did and the
  dependencies of the modules. An entry-by-entry comparison of `BACKWARD_COMPATIBILITY.md` before and after the
  review found no lost or duplicated text and four leftovers, corrected: the title and a sentence of 1.35, the
  introduction of section 1, the title and the rationale of 2.5.

- Verification: full `check`, `test262.properties` changed only by the folder no longer skipped (42,272 of
  42,616 pass); stress mode (`rhino.splitWeight=3`, `rhino.classUnits=3`) with no failure and the same
  `test262.properties`; perf gate against the previous commit, no metric outside its band.

### Five defects found while fixing those of the review (2026-11-22)

Found by the agents that fixed the nineteen defects below, outside of their lists. Gated under
`VERSION_ECMASCRIPT` unless marked; tests in `ReviewDefectsFollowUpTest`.

- `for (let i = 0, n = i; ...)` in a function threw `ReferenceError: "i" is not defined`: the head becomes a let
  block whose initializers were evaluated outside of its scope (the JavaScript 1.7 let statement), and with a
  pattern in the head a later declarator was initialized before the pattern. `NodeTransformer.visitLet` now
  evaluates the initializers in the scope and in the order of the head, in registers and in scope objects
  (`BACKWARD_COMPATIBILITY.md` 1.99).
- In a function expression named `g`, `with (o) { g = 5 }` did not store `o.g`, `g++` and `g += 5` there were
  wrong too (`g += 5` threw an `ArrayIndexOutOfBoundsException` in compiled mode), and a `var g` declared by
  sloppy eval code did not hide the name. The compiler rewrites an assignment to the name only where it is known
  to reach the immutable binding (`NodeTransformer.staticSelfName`: not in a `with`, not in a function with a
  direct eval); elsewhere the runtime decides, and `NativeCall.declareEvalVar` turns the binding into a variable
  (1.37).
- A strict assignment that would add an element to an array that is not extensible was ignored, and one to a hole
  of such an array stored the element (`NativeArray.rejectsNewIndex`; 1.47).
- `function static() { "use strict"; }`, and a parameter named `static`, `yield`, `implements` and the other
  words that strict code reserves, were accepted when the directive of the body made the function strict
  (`Parser.checkParamsAfterBody`; 1.12).
- All versions: under `VERSION_ES6`, `Array.prototype.push.call(proxy, x)` on a proxy whose `set` trap forwards to
  `Reflect.set` with the receiver threw a `java.lang.StackOverflowError`
  (`AbstractEcmaObjectOperations.legacyOrdinarySetWithOwnDescriptor`; 2.5).

- Verification: full `check`, `test262.properties` unchanged. Perf gate: `run.typedarray.cmp.ecma` flagged
  +10.3%, on code these fixes do not touch; +0.5% alone over 5 rounds and −1.1% after other scripts, and at about
  12.4 or 13.6 ms for either build over the last three full gates: a JIT state.

### Nineteen defects found by the documentation review (2026-11-22)

The review of 2026-11-22 ran every example of `BACKWARD_COMPATIBILITY.md` and found behavior that neither the
document nor ECMA-262 describes. Gated under `VERSION_ECMASCRIPT` unless marked "all versions"; the entries of
`BACKWARD_COMPATIBILITY.md` are amended in place (1.1, 1.10, 1.12, 1.22, 1.28, 1.37, 1.45 to 1.47, 1.51, 1.57,
1.68, 1.85, 2.5).

Parser and scoping (`ReviewDefectsParserTest`):

- The default value of a destructuring parameter saw the `var`s of the body: `Parser.separateBodyVars` did not scan
  those defaults (1.68).
- `g++` and `g--` on the name of a function expression wrote the binding; they leave it, and throw in strict code,
  as `g = 1` does (`NodeTransformer`, `ScriptRuntime.doScopeIncrDecr`; 1.37).
- A reserved word written with a Unicode escape was accepted, but `true`, `null`, `this` and `new`. The parser now
  rejects an escaped reserved word wherever it consumes one, and the places that take an IdentifierName (after
  `.`, property and class element names, import attributes, export names) allow it (§12.7.1; 1.12).
- `catch ([e]) { var e; }` was accepted (§14.15.1; Annex B.3.4 exempts only `catch (e)`).
- `function let() {}` was a SyntaxError in sloppy code (1.10).
- All versions: `for (const i = 0; ...; ...)` under `VERSION_ES6` threw `RuntimeException: Unexpected node type
  147` in both backends (`IRFactory.createLoop`).
- All versions: under `VERSION_ES6`, a `yield` in the default value of an arrow function's parameter failed to
  compile (`ClassFileFormatException`), and threw a `NullPointerException` in the interpreter when the default ran
  outside of the generator; it now throws a SyntaxError there (`ScriptRuntime.throwYieldOutsideGenerator`).

Calls, eval and assignments (`ReviewDefectsRuntimeTest`):

- A primitive `thisArg` reached a strict function as a wrapper from the callback methods of Array, the typed
  arrays and `Map`, from `Array.from`, `Reflect.apply` and `bind` (`ScriptRuntime.getCallbackThis`,
  `receivesThisUnchanged`; `BoundFunction.boundThis` is an `Object`; 1.22).
- The top-level code of an eval kept the strictness of the code that called it at run time: `JSScript.exec` now
  sets the strict flag of a nested script from the script itself (1.28).
- `u[0]?.()` and `u.k?.()` on an undefined `u` returned `undefined`: an optional call tests its base only when the
  member is itself in the optional chain (1.57). `LanguageResidualsGateTest.optionalCallOfAnElement` asserted the
  old result and is updated.
- `o[k] &&= v` converted an object key twice, and `x ||= v` in a `with` resolved the name twice
  (`IRFactory.createLogicalAssignment`, `Node.FIELD_KEY_OBJECT`; 1.51).

Built-ins (`ReviewDefectsBuiltinsTest`):

- An index at or above a read-only `length` of an array could be assigned (`NativeArray.rejectsIndexAboveLength`;
  1.47).
- The built-ins that consume an iterable called `return` after the iterator was exhausted or had thrown
  (`IteratorLikeIterable.close`; 1.46).
- `splice`, `shift` and `unshift` did not call HasProperty for the elements they move (1.45).
- A strict assignment to a global `const` reported "Cannot modify readonly property" instead of the message of
  1.1 (`StandardSlot.setValue`).
- The TypeError of the `flags` getter called on a primitive named the type "object" (1.85).
- All versions: `replace` and `replaceAll` with a regular expression had no string length limit (2.5).
- All versions: `f.apply(null, {length: 2**31 - 1})` threw a `java.lang.OutOfMemoryError`; it is the RangeError
  of 1.61.
- All versions: a deeply nested pattern given to `new RegExp` threw a `java.lang.StackOverflowError` under
  `VERSION_ES6`; it is a RangeError (`NativeRegExp.compileRuntimeRE`).

- Verification: full `check`, `test262.properties` unchanged (no file changes status); perf gate against the
  previous commit, no metric outside its band (a first run, with the base itself 15% slower than usual on
  `earley-boyer`, flagged five metrics; they were within 5% over 5 rounds and in a second full run).

Not fixed here (fixed on 2026-11-23, above, without that redesign): what code run by the legacy `Script(...)()`
sees of the caller's variables still depends on whether the compiler split the function (`-Drhino.splitWeight=3`
shows it). The variables shared by the chunks of a split function are named properties of its activation, which
code evaluated in that scope finds by name; a fix was thought to need those variables reachable by index only, a
change of `VariableAllocation` and `NativeCall` in both backends.

### A default value of a `let`/`const` pattern reads the names bound before it (2026-11-22)

Under `VERSION_ECMASCRIPT`, `const {a, b = a} = {a: 1}`, `let [i, n = i] = [0]` and
`for (let [a, b = a] of list)` threw `ReferenceError: Cannot access "a" before initialization`: since the
temporal dead zone of destructuring declarations (2026-10-25, `BACKWARD_COMPATIBILITY.md` 1.99), every name of
a pattern was treated as uninitialized until the end of the whole declaration. A name is initialized when its
own element has been processed (ECMA-262 §14.3.3, BindingInitialization), so a later default reads it.
`TemporalDeadZone.classify` now ends the static dead zone of a name at the end of its element in the pattern
(`bindingElementEnd`), default value included; the initializer of the declaration, and the iterated object of a
`for-in`/`for-of` head, stay in the dead zone of every name. `VERSION_ES6` is unchanged.

- Found by the documentation review of 2026-11-22, which ran every example of `BACKWARD_COMPATIBILITY.md`;
  test262 has no test of it that failed.
- Test: `ConformanceResidualsTest.patternDefaultsSeeEarlierBindings`.
- Verification: full `check`, `test262.properties` unchanged; perf gate against the previous commit, no metric
  outside its band.

### `f.arguments` during a call that made no arguments object (2026-11-22)

Read other than by a property access that names it (`Reflect.getOwnPropertyDescriptor(f, "arguments")`,
`f["arg" + "uments"]`), the `arguments` property of a sloppy function gave `undefined` during a call of `f` that
has an activation but no arguments object, and `null` during a call without an activation. Whether a function
has an activation is a decision of the compiler: a function split into chunks (`Splitter`) always has one, so the
value changed with the size of the function. Under `VERSION_ECMASCRIPT` it is now `null` in both cases, the value
outside of a call (`BaseFunction.getArguments`; `BACKWARD_COMPATIBILITY.md` 1.71).

- Found by the stress run `-Drhino.splitWeight=3`, where the test262 file
  `built-ins/Object/internals/DefineOwnProperty/consistent-value-function-arguments.js` failed in compiled mode.
- Test: `ConformanceResidualsTest.argumentsOfACallWithoutAnArgumentsObject`.

### The `finally` of a `for-of` loop runs on a throw only (2026-11-22)

No behavior change. A `for-of` loop is wrapped in a `try`/`finally` whose `finally` closes the iterator when the
loop is left by a throw (`ENUM_CLOSE_ABRUPT`). A `break`, `continue` or `return` that leaves the loop closes the
iterator itself (`ENUM_CLOSE`), and the `finally` then had nothing to do, but its code was still run, and in
compiled mode inlined, at each of these exits and at the normal end of the loop. The `try` is now marked
`Node.FINALLY_ON_THROW_PROP`: `IRFactory.createTryCatchFinally` adds no `JSR` for the normal end and
`NodeTransformer` skips it when it unwinds a jump.

- Class size of a compiled function: one loop with a `return` 6,714 to 6,684 bytes; four nested loops with three
  `return`s 8,028 to 7,638; 16 nested loops 10,887 to 9,447 (about 180 bytes per level instead of 220 to 335).
- Measured before the change: the size already grew linearly with the nesting, and no function fell back to the
  interpreter up to 16 levels. The guard of destructuring (`ITER_GUARD`) is unchanged and stays a mechanism of
  its own: merging the two would gain no more size.
- Performance: perf gate against the previous commit, no metric outside its band; `forof` −0.6% to +1.1%.
- Verification: full `check`, `test262.properties` unchanged.

### A class is lowered to its elements, not to two object literals (2026-11-21)

No behavior change. A class was compiled as its constructor, its heritage and two object literals, one for the
members of the prototype and one for the static members, which the runtime then took apart. It is now `CLASS`
(constructor, heritage) followed by one `CLASS_ELEMENT` per element of the body, in source order: both backends
evaluate the key and the function of an element and call `ScriptRuntime.classElement`, which defines the method or
accessor, or records the field, the private method or the static block (`ClassDefinition.element`).

- Removed with the literals: the placeholder `constructor: undefined` entry that the runtime replaced; the
  `ClassDefinition.FieldKey` objects passed as literal keys and their diversions in `fillObjectLiteral` and
  `NewLiteralStorage`; the copy of the static members from their literal to the constructor, and the pass that
  made the methods non-enumerable; `IRFactory.hoistComputedKeys` and its temporaries, which restored the source
  order of the computed keys across the two literals; four of the six kinds of `FIELD_KEY`. 347 lines added, 415
  removed.
- A method is defined as the specification does (DefineMethodProperty), an accessor by a property definition
  that keeps the other half of the pair, and each key goes through ToPropertyKey when its element is evaluated.
- The home object of a method is set when its element is defined: its function is created as any closure.
- AST: `ClassNode.getElements()` replaces `getPrototypeMembers()` and `getStaticMembers()`; a static element
  carries `Node.ELEMENT_STATIC`.
- New: `Token.CLASS_ELEMENT`, `Icode.CLASS_ELEMENT` (16 icode values remain free), `Node.CLASS_ELEMENT_PROP`.
- The IR of a class is the same size as before (46 nodes for the sample of `IrSizeTest`): the gain is in what the
  nodes mean, not in their number.
- test262: no change. Not gated: the result of every class is the same.
- Perf gate: one flag, `run.forof.cmp.ecma` +13.2% (5.9 ms → 6.7 ms in all three rounds), on a script without a
  class whose compiled code is byte-identical before and after. It depends on what ran before in the JVM: +16%
  after the `startup` benchmark alone, −4% after the five scripts that precede it, level after the `compile`
  benchmark and when run alone (+1.1% over 7 rounds). The JIT's inlining decisions on the runtime are the same in
  both builds. Taken as a different JIT state for the same code, not as a cost of the change; with `-Xbatch` such
  a state is stable for a given build, so the rounds of one gate agree with each other.
- Stress mode (`rhino.splitWeight=3`, `rhino.classUnits=3`): 4 failures, none on a class. Three exist without
  this change (`NewTargetDirectCallTest` twice and `RobustnessFixesTest`, which inspect generated code); the
  fourth, test262 `built-ins/Object/internals/DefineOwnProperty/consistent-value-function-arguments.js` in
  compiled sloppy mode, was not checked without it.

### A verification mode for the caches and the positional variables (2026-11-21)

`-Drhino.verifyCaches=true` compares every answer of a shortcut with the lookup it replaces, and stops the script
with an `IllegalStateException` when they differ (`CacheVerifier`). The rules these shortcuts rely on are enforced
in other classes, and until now only by tests of values:

- `PropertyCache`: the cached slot is the first one a walk of the prototype chain finds for the name (the rule:
  every change to an object of a cached chain calls `invalidate()`, from 7 sites: 5 in the slot maps,
  `SlotMapOwner.setMap` and `ScriptableObject.setPrototype`);
- `GlobalNameCache`: the cached slot is the one the top scope, then the global object, has for the name;
- a variable read at a fixed position of its activation: the slot is the one the activation has for its name;
- a variable of an enclosing function read at a fixed position: no scope between the code and that activation
  declares the name, and all of them are declarative scopes (the rule: `VariableAllocation` proved it when
  compiling; nothing checked it for a binding created at run time).

Off by default, as a constant the JIT folds away. With it on, the tests of `rhino`, test262 and the Mozilla tests
pass, in compiled and interpreted mode: no rule is broken today. With `invalidate()` disabled on purpose, the mode
reports the stale answers of `PropertyCacheTest`. It is a stress mode like `rhino.splitWeight`, to run after a
change to the slot maps, the scopes or the allocation of variables.

### `jsc` compiled no script with a `for-in` loop (2026-11-21)

The class compiler read the language version from the current `Context` to choose how a `for-in` loop
enumerates, and the `jsc` tool compiles without one: any script with a `for-in` loop failed with a
`NullPointerException`. It now reads the version of the compiler environment, as the rest of the compiler does.
Inherited from upstream; fixed in all language versions (BACKWARD_COMPATIBILITY.md 2.7).

- `function f() { var x = 1; return x(); }` threw a `VerifyError` in compiled mode with a build of
  2026-10-22 and stock Rhino 1.8.0 and 1.9.0; the current build throws the expected `TypeError` (which change fixed
  it was not traced). A test now covers it.
- Tests: `DefectsFixedInAllVersionsTest`.

### The perf gate compiles in the foreground, and its bands are recalibrated (2026-11-21)

No engine change. The gate's JVMs now run with `-Xbatch`, so that a JIT compilation blocks the script that asked
for it.

- Cause: the compiled `arith` script ran at about 110 ms for 19 to 30 runs, then at 13 ms. The background
  compilation of its method took 2 to 3 seconds; the warmup is 20 runs, so about a quarter of the JVMs measured
  the JVM interpreter (108 ms against 12 ms, a "regression" of 844% on identical compiled code).
- With `-Xbatch`, compiled `arith` and `instanceof` are steady from the fifth run on in 6 JVMs of 6. A full gate
  of one engine against itself reported no regression, with every metric within 1.33x across its 6 JVMs.
- The metrics that settled in one of two JIT states no longer do: `properties.cmp` (12 or 18 ms before) at 10.3
  ms, `v8-richards.cmp` (2.3 or 4.5 ms) at 2.9 ms, `wideobject.cmp` (7 or 15 ms) at 7.1 to 8.9 ms.
- Tolerances recalibrated from 12 recordings: 106 of 114 metrics at the minimum of 10% (27 before), none above
  40% (`instanceof.int.es6`; 28 were above 25% before, up to 250%). The 6 recordings of the validation gate, not
  used for the calibration, are within the new bands.
- Absolute timings changed for some metrics (compiled `arith` 13 ms → about 9 to 11 ms), so results recorded
  before this date do not compare with later ones.

### Sixteen fixes taken from upstream Rhino (2026-11-21)

Upstream master has 77 commits that the fork lacks. Sixteen of its bug fixes apply to this tree without touching
a behavior that the fork gates, and were ported with their tests (upstream commit in parentheses). As upstream
does, they apply to all language versions:

- compiled mode: a call on a variable typed as a number (`82e0fa065`), a bare parameter statement in a function
  called directly (`78a2696cd`), the lookup of `f.prototype` (`e50a44d7b`);
- interpreter: `super[k]++` and `super.x++` wrote the key as the value (`0787cf250`);
- numbers: `toString(radix)` between -1 and 0 lost the sign (`94d78da67`), `toPrecision` below 0.1 (`f5535d705`);
- built-ins: `String.prototype.indexOf` with an empty search and a negative position (`6047d427e`),
  `BigInt.prototype.toLocaleString` took its argument as a radix (`5f98a38f2`), `ArrayBuffer` transfer methods
  used the species constructor (`55e638712`), `TypedArray.prototype.with` read the length after coercing its
  arguments (`d790000aa`), `this` of a `FinalizationRegistry` callback (`0b17de15d`), a `NullPointerException`
  reading `stack` of an error with a null prototype (`b196830ae`);
- source maps: the VLQ decoder, the JSON parser and `ignoreList` (`9a9be8117`, `82ee1dc5b`, `7b358ed8d`);
- E4X: constructor properties only on the XML constructor (`1ed72ea3f`).

Not taken:

- fixes that the fork already has under `VERSION_ECMASCRIPT` and keeps gated: numeric keys passed to JSON
  callbacks, `++`/`--` on `super` properties with a BigInt or a key evaluated once, `subarray` with infinite
  indexes, constructor proxies after revocation, `Object.fromEntries` with index keys, `trimLeft`/`trimRight`,
  method names in `Function.prototype.toString`, noncharacters in URI decoding, multiplication of 0 by a
  negative integer, the `prototype` of arrow functions in compiled mode (upstream's tests of the last four are
  added: they pass);
- what the fork implements itself: per-iteration scopes, const assignment errors, switch and catch scopes,
  `SharedArrayBuffer`, the Uint8Array base64 and hex methods, class-file splitting and the constant pool limit;
- the Math functions backported from V8 (`465152056`), which conflict in `NativeMath`: `Math.exp(1)` and a few
  others differ from V8 in the last digit, which the specification allows;
- `InterpreterV2`, the class-file dynamic constants, the Promise methods for Java and the serialization flag
  (51 files, which conflicts in four engine files): left for a merge of upstream.

### Modules are parsed once (2026-11-21)

A module was parsed twice. The first parse checked the early errors and recorded text edits (imports blanked out,
`export default` and `import.meta` replaced); the edited text was then wrapped as the source of a generator
function and compiled, which parsed it a second time as a script. The module is now parsed once, with the module
goal, and `Parser.moduleFunction` makes its statements, scopes and bindings the body of the generator function:

- only the function and its prologue (`record.init("a", () => a, ...); yield;`) are parsed from generated text;
  the source of the module is never rewritten;
- `import.meta` is a node (`ast/ImportMeta`), lowered to a read from the record; `export default` of an expression
  or of an anonymous class is a `const` of the default binding, which `IRFactory` names `default`; an anonymous
  default function is given the default binding as its name;
- `ModuleRecord.load` compiles the module text through `Context` with the module goal set on the
  `CompilerEnvirons`, so the compile retries of a large module work as for a script;
- `ModuleInfo` no longer holds the source nor edits, and `generatorSource` is gone.

Effects: a module is lexed with the module goal only (an HTML-like comment was accepted by the second parse), the
source positions of its functions refer to the module text, and loading parses the text once.

In a module, only the top-level function declarations are lexically declared; those of a function body were too.

### Seven defects fixed in all language versions (2026-11-21)

Seven fixes were active only under `VERSION_ECMASCRIPT`, which kept defects alive under `VERSION_ES6` that no
script can rely on. Their gates are gone (`BACKWARD_COMPATIBILITY.md` 1.90, 1.92, 1.93, 1.94, 1.103, 1.107,
1.108, now marked "all versions"):

- compiled mode: `===` of a parameter of a direct call with a number gave the result of `!==`; a function with a
  rest parameter called directly got its first argument instead of the rest array; arithmetic and relational
  comparison on BigInt parameters, and BigInt results stored in a variable, threw a TypeError;
- the `next` method of a built-in iterator called on an iterator of another kind; a Symbol on the left of
  `instanceof`, which could throw a `ClassCastException` for a bound function.

`AGENTS.md` records the exception to the gating rule. The legacy branches are deleted: the `bigIntSafe` parameter of
the flow analysis in `Block`, the forced numeric comparison in `BodyCodegen`, and the version flag of
`OptTransformer`.

One visible effect on `VERSION_ES6` beyond the fixes: the optimizer no longer types the result of `-x`, `~x`,
`++` and `--` of an operand of unknown type as a number, since it can be a BigInt (`Bug708801Test` updated). Such
a variable is no longer kept in a double register.

### A scope for the body of a function with parameter expressions (2026-11-20)

The last renaming of the parser is gone. With parameter expressions, the declarations of the body that the
parameters name were renamed to `x$body` (`Parser.separateBodyVars`), unless the body used a direct `eval` or
`with`. They now move to a scope around the statements of the body, an ordinary block scope that both backends
already support: no second activation was needed.

Fixed under `VERSION_ECMASCRIPT` (`BACKWARD_COMPATIBILITY.md` 1.68):

```js
var x = "outside";
(function (g = () => x) { var x = "inside"; eval("1"); return g(); })();     // before: "inside"   now: "outside"
(function (a = x) { var x = "inside"; return a; })();                        // before: undefined  now: "outside"
(function (a, g = () => a) { var a; a = 2; return g(); })(1);                // before: 2          now: 1
(function (g = () => x) { function x() {} return g(); })();                  // before: the function  now: "outside"
(function (g = () => x) { var x = "inside"; var x$body = "user"; return x; })(); // before: "user"  now: "inside"
```

- A `var` read directly by a default value is separated, not only one named in a closure.
- A `var` or a function of the body with the name of a parameter that a closure of the parameters keeps is a
  binding of its own, initialized with the value of the parameter.
- Function declarations are separated in every kind of function, not only in arrow functions.
- `ScriptRuntime.bindingName`, which removed the suffixes from two error messages, is gone, and so are
  `mayLookUpNamesDynamically` and the helpers of the renaming.

`ScopeEnvironmentTest` has no disabled case left.

### Scopes instead of renamed bindings for switch, catch and for-in/of heads (2026-11-20)

The parser renamed bindings to keep code evaluated outside of a block from seeing its declarations: `x$block` for
the discriminant of a `switch` and the parameter of a `catch`, `x$tdz` for the head of a `for (let ... in/of ...)`.
The renaming was skipped when the block used a direct `eval` or `with`, which kept the old behavior, and the head
of a loop had no such check at all. Each case has a scope now, and `Parser.hideBlockBindings` and
`hideLoopHeadBindings` are gone:

- **switch**: when the clauses declare a binding, the discriminant is evaluated into a temporary of a block around
  the block of the clauses (`IRFactory.transformSwitch`), as upstream Rhino does since its commit `5a3d0b3d1`.
- **catch**: the pattern of a destructured parameter is bound in a scope around the block of the clause, not at the
  start of that block.
- **for-in/of**: the `let` of the head no longer stores `undefined` before the iterated object is evaluated, and a
  closure in that expression makes each iteration copy the scope: the closure keeps the original scope, which is
  never initialized.

Fixed under `VERSION_ECMASCRIPT` (`BACKWARD_COMPATIBILITY.md` 1.74 and 1.75, which lose their exception):

```js
(function (x) { switch (x) { case 1: let x = 2; eval("1"); return x; } })(1);   // before: ReferenceError   now: 2
var f; for (let q of (f = () => eval("q"), [1])) f();                           // before: 1   now: ReferenceError
```

`ScopeEnvironmentTest` covers them. The IR of a switch whose clauses declare a binding grows by five nodes (the
block and the temporary), reflected in `IrSizeTest`.

### `NodeTransformer` split: the temporal dead zone and the allocation of variables (2026-11-20)

`NodeTransformer` had grown from 605 to 1,640 lines, with the semantics of let/const and an optimization in the
same tree walker. Two classes now hold them, and `NodeTransformer` is back to 996 lines:

- `TemporalDeadZone`: which references to a let, const or class binding can be in its dead zone, and the checks
  added to the tree (`classify`, `check`, the bindings of a function and of the clauses of a switch made
  uninitialized).
- `VariableAllocation`: where the variables of a function with an activation live (registers, a fixed position of
  the activation, or by name), and the variables of enclosing functions that nested functions read by position.

In `Parser`, the fields `functionIsAsync` and `methodIsGenerator`, set by a caller and reset by `function()`, are
parameters of `function()`, `arrowFunction()` and `methodDefinition()`.

Code moved, no behavior change.

### Interpreter icodes folded into families with an operand (2026-11-20)

The icode space was full: an icode is one signed byte, and the 40 icodes added for ES2026 had brought the count to
129, the last one at -128. The variants of an operation now share one icode and take an operand byte, as
`CALLSPECIAL` and the `*_INC_DEC` icodes already did: `ITER_OP` (open, step, rest, close), `ITER_GUARD`, `AWAIT`
(the six kinds of `Token.AWAIT`), `CLASS_ELEMENT_KEY` (the six kinds of `Token.FIELD_KEY`), `CALL_SPREAD`,
`ENUM_CLOSE` and `DERIVED_THIS`. There are 112 icodes, and 17 values are free; `IcodeSpaceTest` fails when fewer
than 12 are left.

Three encodings went away with it:

- A variable of an enclosing function had its depth packed in the high byte of the index of `ACTIVATION_GETVAR` and
  `ACTIVATION_SETVAR`. It has its own icodes, `OUTER_GETVAR` and `OUTER_SETVAR`, with the depth as an operand, and
  `ScriptRuntime.getOuterVar`, `setOuterVar` and `getOuterActivation` take the depth and the index separately.
- The string of a `Token.CLASS` node was a letter (`E` or `N`, lower case for a class named by its key) followed by
  the class name. It is the name alone, with the flags in `Node.CLASS_FLAGS_PROP`.
- The global let/const declarations of a script were a string such as `"LC,Lx"`, parsed when the script started.
  They are a `GlobalLexicals` record on the descriptor of the script.

The kind of a `Token.FIELD_KEY` has its own property, `Node.FIELD_KEY_KIND_PROP`; it reused `AWAIT_KIND_PROP`.

No behavior change. `IrSizeTest` records the number of IR nodes of six constructs as a budget, and
`ScopeEnvironmentTest` the seven scoping cases that are still wrong, disabled until they are fixed.

### Dead branches removed from array destructuring and four Array methods (2026-11-18)

- `Parser.destructuringArray` carried a `useIterator` flag that was always true, since `VERSION_ES6` and older go to
  `destructuringArrayLegacy` first: the flag, its index-based branches and the second, unreachable handling of a
  plain name are gone, and the method returns `false` directly.
- `pop`, `shift`, `splice` and `copyWithin` of `NativeArray` tested `!cx.isLatestEcmaScript()` in their dense fast
  path after having returned through their `legacy` twin: the test is gone.
- No behavior change, gated or not.

### Functions of eval code see its lexical declarations; identifier characters (2026-11-10)

- Eval code that declares functions now also keeps its top-level `let`, `const` and `class` to itself (they leaked
  into the caller, and a second `(0, eval)("const q = 1; function f() {}")` threw a redeclaration TypeError). Its
  functions become block functions hoisted to the variable scope, as in Annex B.3.2: created at the start of the
  eval's lexical block, which they close over, and bound in the caller's variable scope. IRFactory only, so both
  backends. BACKWARD_COMPATIBILITY.md 1.5 (the limit is gone); FunctionEnvironmentTest.
- Identifiers, private names and RegExp group names use ID_Start and ID_Continue (new `UnicodeIdentifiers`, shared
  with `\p{ID_Start}`): the JDK's identifier characters also include U+2E2F VERTICAL TILDE (Pattern_Syntax) and the
  ignorable control characters. BACKWARD_COMPATIBILITY.md 1.110; IdentifierCharactersTest.
- Gated. test262 (Java 25): 42,267 → 42,271 of 42,616 (99.2%), the `vertical-tilde-*` identifier tests.

### Unicode property escapes derived from the JDK (2026-11-10)

Under `VERSION_ECMASCRIPT`, `\p{...}` resolves the names and aliases of ECMA-262 exactly, with a new resolver in
`regexp/UnicodeProperties`; `VERSION_ES6` keeps the stock table.

- 31 more binary properties: from the JDK's character properties (`Any`, `Assigned`, `Bidi_Mirrored`,
  `Ideographic`, the Emoji properties and `Extended_Pictographic`, `Unified_Ideograph`), its case mappings and
  `Normalizer` (`Cased`, the six `Changes_When_*`), and the code point sets that the Unicode stability policy keeps
  fixed (`Pattern_Syntax`, `Pattern_White_Space`, `Noncharacter_Code_Point`, `Join_Control`, `Bidi_Control`, ...).
  Each was checked against the Unicode 17 data of test262 over every code point on Java 27.
- Fixed approximations: `Case_Ignorable`, `Hex_Digit`, `ID_Start`, `ID_Continue`, `White_Space`; General_Category
  `Other`, `digit` and `Cased_Letter`; Script values matched exactly, with `Qaac` and `Qaai`.
- Still unsupported (decision 4.3, refined): the 12 binary properties defined by lists that change with each Unicode
  version (`Math`, `Dash`, `Grapheme_Extend`, ...), `Script_Extensions` and the properties of strings.
- Gated, BACKWARD_COMPATIBILITY.md 1.109. test262 (Java 25): 42,248 → 42,267 of 42,616 (99.2%), 19 property escape
  tests; on Java 27, 41 more (RegExpPropertyEscapesTest).

### Named gets and sets on objects without the primitive paths (2026-11-02)

`ScriptRuntime.getObjectProp`, `getObjectPropNoWarn` and `setObjectProp` handle an object receiver first and
directly; scopes, primitives, `undefined` and `null` take separate methods, so that the helpers stay small enough
to inline after other scripts.

- Octane compiled: `deltablue` after `crypto` −15% under `VERSION_ES6`, alone −3 to −4%; `richards`, `box2d`,
  `raytrace`, `splay` level. Perf gate: no regression, `v8-raytrace` compiled −33%. OPTIMIZATION.md "Named gets
  and sets on objects without the primitive paths".
- Dropped: the same split of `getPropAndThis` (`box2d` +8 to +16%), OPTIMIZATION_DROPPED.md.
- Not observable, not gated. test262: no change (PropertyAccessPathsTest).

### The perf gate measured the working tree (2026-11-02)

`buildtools/perf-gate.sh` took the first `rhino/build/libs/rhino-*.jar` in name order as each side's engine. A
checkout that still had `rhino-2.0.0-SNAPSHOT.jar` (from before the version became `2026.0`, 2026-10-23) measured
that jar as the head instead of the working tree; the base, built in a fresh worktree, was right. The gate now
takes `rhino-<version>.jar` from the tree's `gradle.properties` and stops if it is missing. With no engine
change, `instanceof.cmp.ecma` went from a 25% "regression" to level.

- The gate results recorded from 2026-10-23 to 2026-11-01 in this checkout compared against that old build: those
  of "Slot keys compared without `Objects.equals`", "Double conversions linked without a guard" and "Objects
  created by `new` start with a hash table" (and the bands widened with it, from failures that may have been this),
  and the first gate of "`instanceof` without calling the intrinsic `@@hasInstance`". All four were rerun with the
  fixed gate against the commit before each: no regression. None of the metrics whose bands were widened on
  2026-10-29 moved past its previous band in the rerun; those bands are kept, since 12 new recordings of the
  current engine still put `regexp.cmp.ecma`, `sort.cmp.ecma`, `closures.cmp.es6` and `properties.cmp.es6` above
  their old ones.
- `perf-tolerances.properties`: 8 more bands widened to those recordings' calibration (`v8-raytrace.cmp.es6` 25% →
  55%, `v8-richards.cmp.es6` 60% → 80%, `closures`, `regexp.cmp.es6`, `sort.int.ecma`, `stringmethods.cmp.es6`).
  Not `arith.cmp.*`: in about 1 JVM in 4 the script runs 8 times slower, in the JVM's interpreter, until C2
  compiles it, because C1 gives up on the generated method ("out of virtual registers"); the gate's median of 3
  rounds hides it. Measurements
  made with JavascriptPerformance, which uses the jar published to the local Maven repository, are not affected.

### `instanceof` without calling the intrinsic `@@hasInstance` (2026-11-01)

When `instanceof` finds the intrinsic `Function.prototype[@@hasInstance]`, it runs its algorithm directly
(`BaseFunction.ordinaryHasInstance`) instead of calling the built-in, and under `VERSION_ECMASCRIPT` it no longer
looks `@@hasInstance` up twice. Java classes that override `hasInstance` keep their override.

- Octane compiled, alone: `earley-boyer` −7.7% under `VERSION_ECMASCRIPT`, −2.1% under `VERSION_ES6`; `richards`,
  `deltablue`, `box2d` level. Perf gate, with the property helpers below, against the commit before: no
  regression (the gate first run for this change measured a stale build). OPTIMIZATION.md "`instanceof` without
  calling the intrinsic `@@hasInstance`".
- Dropped: linking the cached inherited gets without their `ScriptableObject` guard (`deltablue` +2.6%),
  OPTIMIZATION_DROPPED.md.
- Docs: Rhino 1.9.1 also grows a new object's slot map from empty to a single entry to a hash table, so starting
  the objects of `new` with a hash table was a gain over it, not a catch-up (OPTIMIZATION.md, performance.md).
- Not observable, not gated. test262: no change (SymbolHasInstanceTest).

### Objects created by `new` start with a hash table; perf-gate bands widened (2026-10-29)

Objects created by `new` (`BaseFunction.createObject`) start with a hash-table slot map instead of growing
through the empty and single-entry maps, as upstream and Rhino 1.9.1 do.

- Octane compiled, alone: `deltablue` −9 to −12%, `splay` −2 to −5%, `raytrace` −1.5 to −4%; `richards`, `box2d`,
  `access-nbody` level. Perf gate: no regression with the widened bands. OPTIMIZATION.md "Objects created by `new` start with a hash table".
- `perf-tolerances.properties`: 11 bands widened to the larger of the previous band and a calibration from 12
  new recordings (`sort.cmp.ecma` 15% → 30%, `closures.cmp.es6` 10% → 15%, `v8-splay.cmp.es6` 30% → 70%), which
  had failed gates by chance; no band narrowed. performance.md: the bisection of `raytrace` (upstream
  80cc8c60d) and the fork's own remaining costs.
- Not observable, not gated. test262: no change (ConstructedObjectMapTest).

### Double conversions linked without a guard, and the 1.9.1 comparison explained (2026-10-29)

The conversions of a double linked by the `DoubleLinker` (to boolean, number, numeric, int32, uint32) had a guard
that called the native `Class.isInstance` wherever the JIT did not inline the call site, which on macOS/AArch64
also switches the code memory between writable and executable twice per call. They now take any value and need
no guard.

- Octane `box2d` compiled, alone: 18.4 s → 9.1 s (Rhino 1.9.1: 12.8 s); `access-nbody`, `richards`, `deltablue`,
  `raytrace` level. Perf gate: the second run passed (the first flagged the bimodal `sort.cmp.ecma`).
  OPTIMIZATION.md "Double conversions linked without a guard".
- Docs: the fork starts from upstream `master` of 2026-10-05 (`perf-baseline`), 270 commits after the 1.9.0 tag,
  not from 1.9.1 (site README, features, performance). performance.md "Where the fork is slower than Rhino
  1.9.1": each regressed file alone on 1.9.1, the upstream base and the fork, and the upstream commit found by
  bisection for `box2d` (c1ac6c149). `sort` and `v8-crypto` added to the bimodal metrics of the perf gate.
- Not observable, not gated. test262: no change (DoubleConversionSitesTest: other values at sites linked for a
  double).

### A package cycle with `lc.type` (2026-10-29)

`ScriptRuntime.StackOverflowMessage` (robustness fixes, 2026-10-26) referred to `TypeInfo` itself, a cycle between
`org.monflabs.mozilla.javascript` and `lc.type` that `./gradlew check` (`:rhino:decycleMain`) rejected: the accepted
cycle in `rhino/build.gradle` covers `ScriptRuntime`, not its nested classes. The preload of `TypeInfo` now goes
through a method of `ScriptRuntime`, at the same moment. No behavior change.

### Slot keys compared without `Objects.equals` (2026-10-29)

The slot lookup compared keys with `java.util.Objects.equals`, which stopped being inlined after upstream commit
c1ac6c149 (scopes as `ScopeObject`), one cause of the fork being slower than Rhino 1.9.1 on Octane's object code.
`StandardSlot.keyMatches` and `CompactSlot.keyMatches` now compare by identity, then call `equals` themselves.

- Octane compiled, each file alone: `deltablue` about 18% faster, `richards` 6–10%; `raytrace` and `box2d`
  level. Perf gate: no regression in two runs. OPTIMIZATION.md "Slot keys compared without `Objects.equals`".
- Not observable, not gated. test262: no change.

### Robustness fixes (2026-10-26)

Bugs found by the robustness harnesses of [JavascriptPerformance](https://github.com/monflabs/JavascriptPerformance):
JavaScriptCore's `JSTests/stress` (about 4,300 of its tests run, compared with V8), differential fuzzing against
V8, and coverage-guided fuzzing of the parser, compiler, regexps and `JSON.parse` with Jazzer. On the JSC corpus the
Java exceptions escaping the engine went from 14 (compiled) and 12 (interpreted) to none, and the stack and heap
limits reached as Java errors from 63 and 49 to 3 (a test that is meant to be stopped by JSC's watchdog among
them). `RobustnessFixesTest` holds one case per bug, in both backends. How the tests and harnesses are run, and how a finding is read:
[doc/ROBUSTNESS_MONFLABS.md](doc/ROBUSTNESS_MONFLABS.md).

- Class compiler (crashes, the script then ran interpreted or not at all): `super.f()` taken for a direct call
  of a function named `f`; `{[i]: v}` with a number variable `i` (computed keys were not converted from the
  double register: a `VerifyError` or "bad local variable type"); `**` in a generator loop (its temporary was
  never released); `undefined &&= v` (an assignment to the `undefined` keyword node); `super` in a `for` loop
  with a `let` (the scope was cast to the activation); finally blocks nested so deeply that their inlined copies
  grow exponentially now make the function run interpreted instead of failing.
- Wrong results, compiled: `++`/`--` on a number held as an `Integer` wrapped at 2^31 (`for (let i = 2147483645;
  i < 2147483650; ++i)` never ended); `0 * -3` was `0` instead of `-0`; arrow functions had a `prototype`.
- Wrong results, interpreted: `super.p += v` and `super[k] += v` read the property with the home object as the
  getter's receiver (`NaN`); `{...5}` copied the internal marker of a number on the interpreter's double stack
  (exposing Java methods); `return` in the `finally` block a generator's `return()` ran left it suspended (and its
  next `next()` threw a `NullPointerException`).
- Both backends: `super.m()` and `for (super.p in o)`, `[super.p] = a` ran a getter or setter with the home
  object as `this`; `x &&= v` before `let x` did not throw (the read was not checked for the temporal dead zone);
  `Object.fromEntries([["1", v]])[1]` was undefined (the key was not made an index); `Date` setters with values
  past the time range failed an assertion; `Number.MIN_VALUE` printed `4.9e-324` and other subnormals two digits
  where one reads back (`5e-324`, `1e-322`, as V8 prints them); the regexp string iterator wrote `lastIndex`
  without throwing for a non-writable one; `a.join()` of an array that holds itself joined it once more inside
  (`0,0,,-1,-1` where `String(a)` and other engines give `0,,-1`): `join` now takes part in the recursion
  detector `toString` uses.
- Strictness, compiled: a strict function that threw left the context strict for its sloppy caller, so after
  `try { strictFn(); } catch (e) {}` an assignment to a primitive's property threw a TypeError. A `catch` or
  `finally` now restores its own function's strictness, and so does a call from Java that the exception passes
  through (a promise job, an iterator close), and the handler that exits a function's activation on a throw now
  restores its caller's strictness too.
- Java exceptions escaping the engine: `Function.prototype[Symbol.hasInstance]` on a bound function
  (`ClassCastException`), the regexp string iterator's `next` on a wrong receiver (`NullPointerException`), `join`
  of strings past 2^31 characters (`NegativeArraySizeException`), interpreter frames for functions of more than
  32,767 locals (a `short` field overflowed: "FAILED ASSERTION").
- Limits (BACKWARD_COMPATIBILITY.md 1.106 and 2.5): a stack overflow is a catchable `RangeError` in both backends,
  the interpreter stops at 100,000 frames, strings stop at 2^29 - 24 characters and patterns at 65,536 groups,
  and a typed array made from an array-like is filled element by element instead of from a copy of every element
  (80 million elements exhausted the heap).
- Gated: BACKWARD_COMPATIBILITY.md 1.106 to 1.108.
- Performance: a BigInt literal or `BigInt()` of a million digits took 38 s (BigInteger parses quadratically); the
  digits are now split in halves, 2.4 s.

### Functions too large for the JIT (2026-10-25)

HotSpot does not compile a method of more than 8,000 bytes of bytecode: it runs in the bytecode interpreter of
the JVM. The JetStream 3 `js-tokens` workload, a tokenizer that is a generator of 11 KB, ran slower compiled
(5.8 s per run) than interpreted (3.2 s).

- Compiled mode, under `VERSION_ECMASCRIPT`: a function whose method exceeds 8,000 bytes is split once
  (Splitter), as one too large for a class file: its code is then JIT-compiled. OPTIMIZATION.md "Functions too
  large for the JIT".
- Compiled mode, under `VERSION_ECMASCRIPT`: generators and async functions are split too, with no `yield` or
  `await` in a chunk; in a generator that is not async, statements that yield move to a generator called with
  `yield*`. Not gated otherwise: not observable.
- Compiled mode: generators compile literals and calls with the code that survives a `yield` only when one
  holds a `yield`; the nested functions of a generator read its variables at their position in its activation;
  an exception no longer creates an interpreter by reflection, and the completion of a compiled generator no
  longer looks up `@@toStringTag`.
- Gated: a `yield*` in the `catch` or `finally` block that a `throw()` or a `return()` runs did not delegate:
  the generator returned the internal object that asks for it (found by the forced splitting of generators,
  whose chunks are such blocks). BACKWARD_COMPATIBILITY.md 1.105.
- Gated: an exception thrown by the delegee of a `yield*` that the generator does not catch keeps its Java and
  script stack traces (`RhinoException#getScriptStackTrace`), instead of a new exception whose stack starts at
  the call that resumed the generator. 1.105.
- `js-tokens` compiled: 5.8 s → 4.75 s per run; interpreted 3.2 s. Each token enters two chunks of the
  tokenizer's loop, generators of their own (3 million per run, about 0.55 µs each): the gap is the subject of
  further work, a smaller compiled code that would keep the tokenizer under 8 KB (2.6 s per run when HotSpot
  compiles it whole, with `-XX:-DontCompileHugeMethods`).
- test262: no change.

### The syntax tree of an interpreted script kept alive (2026-10-25)

- Interpreted mode: the keys of an object literal with a computed key kept the node of that key, which the
  run time replaces in a copy of the keys: the AST nodes of the IR link to their parents, so the whole syntax
  tree of the script stayed in memory as long as its code. For the Babylon.js bundle, 280 MB: interpreted, the
  JetStream 3 scene workload held 457 MB after its first run, against 224 MB compiled, and ran out of memory
  in the harness's 1 GB heap within 8 runs. It now holds 178 MB. The interpreter's code keeps no node; the
  compiled code never did. Not gated: not observable.
- Unchanged: the workload keeps each run's Babylon.js engine and scene, which it never disposes (Babylon.js
  registers its engines in `EngineStore`): about 100 MB per run, in V8 too (89 MB, mostly array buffers).
- test262: no change.

### Babylon.js and three.js compiled (2026-10-25)

- Compiled mode: two JetStream 3 workloads still had functions too large after splitting, and ran in the
  interpreter. The Splitter now also moves:
  - the `let`, `const` and class declarations of the body of a function, as it moves a `var`: their bindings stay
    variables of the function, which the chunk initializes through its scope chain, so they are in their
    temporal dead zone until then. The module function of a bundle declares thousands of them (Babylon.js 1,494,
    three.js). Destructuring declarations, and the lexical declarations of blocks and scripts, stay in place;
  - runs of the operands of a comma expression too heavy for a chunk, to chunks returning the value of their last
    operand, and an operand of `&&`, `||` or `??` heavier than half a chunk, as one of `?:`: the wasm2js code in
    Babylon.js has a `return` of a comma expression of 21,000 nodes, and conditions of thousands.
  OPTIMIZATION.md "Functions too large for a class file are split". Not gated: not observable.
- three.js runs compiled: 5.3 s per run, 14.2 s interpreted. Babylon.js's scene workload compiles and runs at
  about the speed of the interpreter (780 and 700 ms per run). This closes the second known gap of the entry
  below.
- Compiled mode: a function first called by two threads at once could throw a NullPointerException in one
  of them (`MHJSFunctionCode`, since the direct calls of compiled functions): the thread that linked it
  published its call target without ordering the writes, which the other read without the lock. Found by
  test262 with forced splitting, whose harness scripts the test threads share. Not gated: a crash.
- Known gap, unchanged: under `VERSION_ES6`, `for (const x of xs)` in an arrow function never assigns `x` (stock
  behavior, both modes); a chunk being an arrow function, such a loop moved to a chunk does too.
- test262: no change.

### The value of a generator's return before its unwinding (2026-10-25)

- Gated: in a generator or an async function, the value of a `return` that leaves a block with a scope object,
  a `for-of` loop or a `try` with a `finally` block was evaluated after leaving them: `for (const x of xs) {
  return x; }` was a ReferenceError, in both modes, and the `finally` block ran first. NodeTransformer now
  stores the value in a variable of the generator's activation (`%generatorReturn`), which survives the yields
  of the unwinding, before leaving them, then returns it. BACKWARD_COMPATIBILITY.md 1.104; this closes the
  first known gap of the entry below.
- test262: no change.

### Bugs found by JetStream 3 (2026-10-25)

JetStream 3, added to JavascriptPerformance as the `jetstream3` suite, runs 39 JavaScript workloads that the
other suites do not have. Its first run in compiled mode failed 10 of them on engine bugs:

- Gated: a `let` or `const` in a `catch` block or a `switch` clause, when the `try` or the `switch` is the body of
  an `if` or a loop without braces, was a SyntaxError (Babylon.js, Vue, TypeScript). BACKWARD_COMPATIBILITY.md
  1.100.
- Gated: with the `u` flag, `[\p{ID_Continue}-]`, a class escape before a `-` that ends the class, was a
  SyntaxError (js-tokens). 1.101.
- Gated: `/[\u0391-\u03c9]/i` threw a SyntaxError when it matched: its bitmap was sized from the ends of the range,
  whose case variants do not reach that of U+03AA (validator.js). 1.102.
- Gated, compiled mode: BigInt arithmetic stored in a variable threw a TypeError, the optimizer having typed the
  variable as a number (noble-ed25519). In all versions for a nested function, which stock Rhino did not
  optimize (a regression of the fork); before `VERSION_ECMASCRIPT`, a top-level function keeps it, and `++` of
  a BigInt in a register still throws. 1.103.
- Compiled mode: a `return` with an `await` or a `yield` in a generator or an async function, leaving a
  `for-of` or a block with a scope object, did not record its resumption point; the compiler failed, and the
  script ran in the interpreter (Babylon.js). Not gated: the result is the interpreter's.
- Compiled mode: a function of thousands of function declarations did not fit in a method, however split, and
  ran in the interpreter (TypeScript's compiler, 3,560): they are now created in a loop. OPTIMIZATION.md
  "Functions too large for a class file are split". Not gated: not observable.
- A `yield*` whose delegate completes at once resumed the generator with a Java call: a loop of thousands of
  them overflowed the stack (ARES-6 Basic). The generator now resumes in a loop. Not gated: not observable,
  except that the stack overflow is gone.
- Known gaps, unchanged:
  - in a generator or an async function, the value of a `return` that leaves a `for-of` loop or a block with
    a scope object is evaluated after leaving it: `for (const x of xs) { return x; }` is a ReferenceError, in
    both modes; and, with a `finally` block, after it. A function evaluates it first. Fixing it needs a value
    kept across the yields of the unwinding (fixed the same day, 1.104);
  - Babylon.js's scene workload still has functions too large after splitting (thousands of `let`, `const`
    and classes in a bundle's function, which the Splitter keeps in place): it runs in the interpreter (fixed
    the same day).
- test262: no change.

### Javadoc references (2026-10-25)

- Six Javadoc links named classes or methods that were renamed or not imported (`FunctionCompileSpec`'s
  factories, `CompileSpec.Builder#sourceCodeSupplier`, `DebugFrame`, `JSCode`, the module record's `init`): the
  `javadoc` task reported them as errors. Documentation only.

### The temporal dead zone of destructuring declarations, and rest parameters in split scripts (2026-10-25)

- Gated: the names of a destructuring `let` or `const` are uninitialized until the declaration runs, like those
  of a plain one: `var r = a; let {a} = o;`, a closure reading them early, `let {x = x} = {}` and
  `for (let [x] of x)` throw a ReferenceError instead of reading `undefined`. IRFactory records the declaration
  on the symbols of the names it defines from the pattern (`Symbol.setNode`), which the temporal dead zone of a
  plain declaration already used. BACKWARD_COMPATIBILITY.md 1.99; this closes the gap noted with 1.98.
- Compiled mode, `VERSION_ES6`: a call of a function with a rest parameter from the top-level code of a script
  large enough to be split passed the arguments as they are, the call becoming a direct call in the chunk
  function (BACKWARD_COMPATIBILITY.md 1.92 keeps that bug for calls from a function under `VERSION_ES6`). A
  chunk of a script makes no such direct call, as the top-level code it comes from. Not gated: the result is
  the one of the script unsplit.
- test262: no change.

### Empty arrays stay dense (2026-10-24)

- `shift` and `pop` on an empty array, and `a.length = 0` on one, set its length to 0 again, which made the
  array sparse for good: every element then lived in the slot map. An unchanged length now leaves it dense.
  JSHint, in the Web Tooling Benchmark, whose lookahead queue is shifted while empty for almost every token,
  went from about 9 s to 0.45 s per run. OPTIMIZATION.md "Arrays stay dense across small gaps". Not gated: not
  observable.
- test262: no change.

### Compiled mode for large scripts, and direct calls that reach another function (2026-10-24)

- Compiled mode: a function whose jumps exceed the 16-bit offsets of the branches, and that cannot be split
  further (a `switch` of hundreds of clauses, which the Splitter keeps whole), is compiled again with wide jumps
  (`goto_w`) instead of running the whole script in the interpreter. `-Drhino.wideJumps=true` makes every branch
  wide, for testing. OPTIMIZATION.md "Long jumps with `goto_w`". Not gated: not observable.
- Compiled mode: a call named like a nested function declaration that reaches another function (a method of the
  same name, `sm.getScope()` in `function getScope() { return sm.getScope(); }`, or a parameter of that name) made
  the declaration count as returning a number, and the call returned `NaN`. The number analyses only take a
  function whose calls all reach its declaration (`Node.DIRECT_TARGET_PROP`). Stock Rhino has no number returns,
  and gets it right: not gated, compiled mode now computes what the interpreter does.
- Lebab, in the Web Tooling Benchmark, runs compiled: it ran interpreted (the jumps of Recast's printer), and
  compiled with wide jumps, failed on the second bug.
- Compiled mode: the Splitter also splits a statement too heavy for a chunk: a `var` statement of many
  declarators into several, a `switch` of many clauses into a switch per run of clauses (after a first one that
  finds the clause), the data properties of an object literal into chunks it spreads, and the heavy operands of
  a `?:` into chunks returning them. The class compiler reports all the functions too large at once, so the
  script is parsed again once for them. CoffeeScript, Prettier and TypeScript, in the Web Tooling Benchmark,
  now run compiled; all 18 libraries do. OPTIMIZATION.md "Functions too large for a class file are split".
- Compiled mode: the variables of enclosing functions that a nested function reads at their position are
  shared by reference, not copied into every nested function: Prettier's bundle copied 19 million entries
  (900 MB) at each compilation, and ran out of memory with a 1 GB heap.
- test262: no change.

### Destructuring declarations in a switch clause (2026-10-24)

- Gated: a destructuring `let` or `const` in a `switch` clause (`default: let { a, b } = f(); return a;`) binds
  its names. IRFactory defines them while transforming the clause, in the table of the switch node, whose
  bindings had already moved to the block that holds the clauses; reading them was a ReferenceError (an
  assignment to an undeclared name in strict code). Prepack, in the Web Tooling Benchmark, failed on it; it now
  passes. BACKWARD_COMPATIBILITY.md 1.98.
- Known gap, unchanged: the bindings of a destructuring declaration have no temporal dead zone (read before the
  declaration, they are `undefined`), in a block as in a clause. Fixed on 2026-10-25 (1.99).
- test262: no change.

### Three bugs found by the Web Tooling Benchmark (2026-10-24)

The Web Tooling Benchmark, added to JavascriptPerformance as the `web-tooling` suite, runs 18 libraries (Babel,
TypeScript, Prettier, ...) on real inputs and checks their results against V8. Three of its failures were engine
bugs:

- Gated: a function in the body of an `if` or a loop without braces may declare `let` and `const`
  (`if (ok) run(function () { let x; })`): the parser flagged the declaration as the body of the `if`, its
  single-statement state not reset in a function body. Prepack failed to parse. BACKWARD_COMPATIBILITY.md 1.97.
- The name of a class expression over a variable or parameter of the same name in the function (`var L; L = class L
  { m() {} }`): the class body resolved the name to the function's variable when the class has members, and its
  scope is a scope object. In the interpreter, the class definition threw "redeclaration of var L" or bound
  nothing, and in compiled mode, the class compiler crashed (`StackMapTable`: "bad local variable type",
  "bad merge attempt"). CoffeeScript defines its classes this way. The body of a block lowered to a scope object
  now stays in its `Scope` node (`NodeTransformer.visitLet`), under `VERSION_ECMASCRIPT` only; classes are only
  available under that version. `Scope.getTop` finds the function or script of a scope that was given its child
  scopes before being attached to the tree (the block of the declarations of eval code, a class in a destructuring
  default), whose `top` was left null.
- Compiled mode: a class with more than 65,535 constants failed with a `NullPointerException` in
  `ClassFileWriter$StackMapTable` instead of being spread over several classes: the limit was checked when the
  class was written, but the stack map of a method, verified when the method ends, already read the wrapped index
  of a method reference. `stopMethod` now checks it, so the compiler spreads the functions over more classes as
  for the other class limits. Babel failed in compiled mode; it now runs compiled. Not gated: a crash.
- test262: no change.

### The browser playground runs interpreted (2026-10-24)

- The playground of the documentation site, which CheerpJ runs, failed every script in compiled mode with
  `IllegalStateException: uninitialized call site`: CheerpJ cannot link the call sites (`invokedynamic`, through
  Dynalink) of the classes the compiler generates. It now runs the interpreter only, the mode choice disabled; the
  desktop playground keeps both modes. The site's sidebar lists the playground first.
- The first run, of the sample selected at start, now happens when the window opens: it ran while the window
  was built, before the browser build switched to the interpreter, and failed the same way.
- No engine change.

### Format characters in the source (2026-10-24)

- Gated: under `VERSION_ECMASCRIPT` the lexer no longer strips the format-control characters (Cf) from the
  source, an ES3 rule. U+180E (MONGOLIAN VOWEL SEPARATOR), U+200B, U+2060, U+00AD and the others are a SyntaxError
  between two tokens or in an identifier or a number (`var\u180Ex`, `1\u200B2`), and stay part of the string,
  template and regexp literals and of the comments; ZWNJ and ZWJ stay identifier parts and U+FEFF white space.
  The lexer reads them in one place, `getChar`, instead of the special cases of the regexp literal, the comment
  start and the identifiers. BACKWARD_COMPATIBILITY.md 1.96.
- test262: the `u180e` feature is no longer skipped; its 25 tests pass. 42,223 → 42,248 of 42,616 (99.1%).
- Perf gate: no regression (the lexer only).

### The playground and the documentation site join the repository (2026-10-24)

- Build: two modules, not published. `rhino-playground` is the Swing playground (samples of the language and of
  the Rhino extensions, an editor, a console, the language version and the execution mode to choose), formerly
  the separate `../rhino-playground` project, with its CheerpJ entry point; `./gradlew :rhino-playground:run`,
  or `java -jar rhino-playground/build/libs/rhino-playground-all.jar`. Its tests run every sample compiled and
  interpreted. `rhino-doc` is the docsify documentation site, like the Nashorn one: what Monflabs Rhino is, the
  features on top of stock Rhino, the changes and incompatibilities, the performance optimizations, and the
  playground running in the browser with CheerpJ.
- `buildtools/build-doc.sh` generates the site in `rhino-doc/build/site` (`--serve` serves it locally), and the
  `Documentation site` workflow publishes it to GitHub Pages (https://monflabs.github.io/rhino/) on every push to
  `monflabs_enhancements`.
- No engine change.

### Compiled code checked against the interpreter (2026-10-24)

- Tests: with the Rhino property `rhino.failOnCompileFallback`, set in the `rhino-test.config` of the modules, a
  compiler bug that made a script fall back to the interpreter throws instead of logging a warning, so the test
  that compiles it fails (a class file limit still falls back). `CompiledInterpretedTest` runs
  `tests/testsrc/jstests/compiled-interpreted` (operators on direct-call parameters, `yield` and `await` in every
  kind of expression, closures, control flow), SunSpider 1.0, the perf scripts and the V8 benchmarks, compiled and
  interpreted under `VERSION_ECMASCRIPT`, and compares their prints, completion values and globals. Run under
  `VERSION_ES6`, it reports the `===` bug of 1.94, which stays there.
- Fix (all versions, compiled mode): a `yield` in an array literal with a spread element
  (`[1, ...(yield x)]`) generated a class that did not verify, and the script ran in the interpreter: the
  literal's storage stayed on the stack across the yield. In a generator it is now kept in a local, as object
  literals do. Rhino 1.9.1 has the same bug, and fails there with a `VerifyError`.
- Fix (all versions, compiled mode): in a generator, after a `try`/`catch`, a destructuring declaration whose
  value yields (`var { p } = { p: yield 1 }`) threw `ReferenceError: "$0" is not defined` on resumption. The
  catch block left its scope twice in the code generator's count of live locals, so the yield did not save the
  pattern's scope. A regression of 2026-10-19 ("Four compiled-mode fixes"); Rhino 1.9.1 is right.
- Found by the two checks.

### Three fixes found by the Rhino playground (2026-10-23)

- Fix (`VERSION_ECMASCRIPT`, compiled mode; `BACKWARD_COMPATIBILITY.md` 1.94): a parameter of a function called
  directly, compared with a number literal by `===` (`if (n === 0)`), gave the result of `!==` when the caller
  passed a number, so `function f(n) { if (n === 0) return 0; return 1 + f(n - 1); }` returned 1 for `f(10)`.
  The fast path of `BodyCodegen.visitIfJumpEqOp` for such a parameter tested `==` alone as an equality. Rhino
  1.7.14 and 1.8.0 have the same bug.
- Fix (all versions, compiled mode): a `yield` or an `await` in the arguments of a direct call (`log(await x)`,
  `log` a function declaration) failed to compile ("Can only mark label once"), and the script ran in the
  interpreter: in a generator, a direct call evaluates its arguments in each of its two paths. Such a call is now
  a regular call. A bug of the fork, which accepts a `yield` there (stock Rhino requires parentheses); the
  results were right, the code slower.
- Fix (`VERSION_ECMASCRIPT`; 1.95): `console.log(Infinity, NaN)` printed `null null`, numbers being formatted as
  JSON. Rhino 1.8.0 has the same behavior.
- Found by running the samples of the new Rhino playground (`../rhino-playground`) in both modes.

### RegExp symbol methods on an ordinary regexp (2026-10-23)

- Performance (all versions): `@@split`, `@@replace`, `@@match` and `@@matchAll` of an ordinary regexp (an
  instance of the realm's `RegExp` with no own property but `lastIndex`, while `RegExp.prototype` keeps its
  original `constructor`, `exec`, `@@match`, `flags` and flag getters, and `RegExp` its `@@species`) take their
  flags from the compiled pattern instead of calling the nine getters of `flags`, and `@@split` reuses a sticky
  splitter built once per pattern instead of looking up the species and compiling the pattern again on every
  call. The original properties are recorded when `RegExp` is initialized (`OriginalProperties`, held by the
  realm); a replaced property sends the methods back to the full algorithm. No observable change.
- Performance (`VERSION_ECMASCRIPT`): `Set(R, "lastIndex")` and `Get(R, "lastIndex")` of a regexp write and read
  its own `lastIndex` directly (an own data property that cannot be deleted or made an accessor) instead of the
  generic `[[Set]]`.
- Performance (all versions): the class of a regexp matches the characters outside its bitmap (code points and
  ranges beyond the BMP, property escapes) from `int` arrays built with the bitmap, instead of boxed lists: once
  other code had used `ArrayList.contains`, its shared profile kept the matcher from inlining it (14% of Octane
  `regexp.js` after `gbemu`).
- 200,000 calls, compiled, `VERSION_ECMASCRIPT`: `split` 268 ms → 146 ms, `replace` 166 ms → 108 ms, `exec`
  119 ms → 96 ms (Rhino 1.8.0: 120, 73, 68 ms). Octane `regexp.js` at steady state 16.4 s → 14.7 s
  (`VERSION_ES6` 14.2 s, Rhino 1.8.0 13.2 s), after the Octane files before it 17.8 s → 16.7 s.

### Scripts beyond one class, and literals of data (2026-10-23)

- Performance (all versions, compiled mode; plan M17, 17.3): a script whose class exceeds a class file limit of
  its own (its constant pool, its 65,535 invokedynamic sites) has its functions spread over several classes,
  round robin, each with its own pool, call sites, literal fields and initializers; a direct call to a function
  of another class calls it there. The class compiler reports how many functions it generated before the limit,
  and `Context.compileImpl` compiles again with twice the estimated number of classes, then twice as many on each
  new failure (up to 256). A class limit reached in a large method splits the method first, once.
  `-Drhino.classUnits=N` spreads every script over N classes, for testing.
- Performance (all versions, compiled mode): a literal of more than 1,000 constants (numbers, strings, booleans,
  null, nested arrays and objects of them) is compiled as text in string constants, which `OptRuntime` parses once
  into a template, from which each evaluation makes its objects with the same `newArrayLiteral` and
  `fillObjectLiteral` as the code of a literal.
- Fix (all versions, compiled mode): a backward jump of more than 32 KB (the end of a large loop) wrapped its
  offset instead of reporting a class file limit: the method failed its stack map with a codeBug (Octane
  `mandreel`). Upstream bug.
- Octane `mandreel` compiles (16 classes): score 628 → 826; `pdfjs` compiles under `VERSION_ECMASCRIPT` (its
  500 KB of font tables as data): score 2,100 → 4,505. The 2 Mozilla tests beyond the constant pool compile.

### Three fixes of compiled functions (2026-10-23)

- Fix (`VERSION_ECMASCRIPT`, compiled mode; `BACKWARD_COMPATIBILITY.md` 1.92): a function with a rest parameter
  called directly (by its name, from another function) got the arguments as they are instead of its rest array;
  it is no longer a direct-call target. Rhino 1.8.0 has the same bug.
- Fix (`VERSION_ECMASCRIPT`, compiled mode; 1.93): a BigInt compared with a number in a function (`x < 2`)
  threw a TypeError, and a left operand compared with a number was converted before the right one was evaluated.
  The comparisons with one number operand go through `OptRuntime.compareNumberWith`/`compareWithNumber`, which
  keep the double comparison for a number; a parameter of a direct call that holds a number still compares as a
  double, without a call.
- Fix (all versions, compiled mode): `{__proto__: 1}` assigned to a variable in a function created an own
  `__proto__` property: the optimizer wrapped the number in a conversion that lost the mark of the `__proto__`
  setter. Regression of the fork (Rhino 1.8.0 and the upstream base are correct).
- Found by the forced splitting of M17 (`-Drhino.splitWeight`), which moves top-level code into functions.

### Top-level code too large for a class file is split (2026-10-22)

- Performance (all versions, compiled mode; plan M17, 17.2): the top-level code of a script too large for a class
  file is split as functions are, into arrow functions called in place, which keep the completion value of the
  script: a chunk takes the current value as its parameter (read from the script's result at the call site) and
  returns the new one, and the statements that set the value assign the parameter instead (`IRFactory`). A
  statement with a break or continue to a statement outside of it stays in place; module and eval code are not
  split. The test262 shift tests (`S11.7.*_A4_*`) and 4 more Mozilla tests compile; the test262 Unicode identifier
  tests do not (a class declaration stays in place), nor Octane `mandreel` (its constant pool, 17.3).
- Fix (all versions, compiled mode): a class with more than 65,535 `invokedynamic` sites, which a large split
  script reaches (as could a large script with many functions before), got a site linked as another one, or
  crashed the JVM: HotSpot numbers the sites of a class with a u2 index. `ClassFileWriter` now rejects such a
  class, and a constant pool over 65,535 entries, as class file limits: the script runs in the interpreter, with
  the warning.

### Functions too large for a class file are split (2026-10-22)

- Performance (all versions, compiled mode; plan M17, 17.1): a function whose method exceeds a class file limit no
  longer sends the whole script to the interpreter. The class compiler reports the function, and the script is
  parsed again with it split into arrow functions called in place (`Splitter`, after Nashorn's
  `SplitIntoFunctions`), smaller on each new failure. Returns, breaks and continues across the chunks are replayed
  at their call sites; stack traces show the function. Not split: generators, async functions, derived
  constructors, functions with a direct `eval` or a `with`. Octane `regexp.js` is compiled again: score 460 → 606
  (`VERSION_ECMASCRIPT`), above Rhino 1.8.0 (538). Of the 14 Mozilla tests of the previous entry, 4 compile; the
  others are top-level code (17.2), a `switch` with 3,010 cases, or beyond the constant pool (17.3), as are the 26
  test262 scripts (top-level code). `-Drhino.splitWeight=N` splits every function it can, for testing.
- Fix: `CatchClause.visit` failed on a catch clause without a binding (`catch {}`).

### Class file limits (2026-10-22)

- Fix (all versions, compiled mode): the 64 KB limit of a method applied to its whole `Code` attribute, line
  number and stack map tables included, while the JVM only limits its bytecode (JVMS 4.7.3); a method of 23 KB
  of bytecode with a 42 KB stack map table (Octane `regexp.js`, `runBlock9`) ran the whole script in the
  interpreter. Upstream bug (Rhino 1.8.0 checks the same way). Plan M17, 17.0.
- Diagnostics (`BACKWARD_COMPATIBILITY.md` 2.4): a script beyond a class file limit, which runs in the
  interpreter, is reported to the error reporter and logged at `WARNING`, with its own message; it was silent.

### Compiled generators with a yield in the arguments of a call (2026-10-22)

- Fix (all versions, compiled mode): a call with a yield or an await in its arguments, such as
  `r.push(await x)`, `Math.max(1, await p)` or `print(yield 1)`, made the class fail JVM verification, so the
  whole script ran in the interpreter, silently until the previous entry. The function and `this` lookup of a
  call is evaluated before its arguments (since upstream's "Adjust order of evaluation of function arguments to
  match the spec", after 1.8.0) and stays on the operand stack, which a yield restores as untyped values; a
  generator now casts it back after the arguments. The 103 test262 scripts that fell back for that reason
  compile. Performance: a loop of `s = o.add(s, await i)` runs 2.8x faster; unrelated code in a script with
  such a call (`fib(27)` next to `log.push(await p)`) runs 29x faster, compiled instead of interpreted.

### Compiled generators with a yield in an object spread (2026-10-22)

- Fix (all versions, compiled mode): a yield or an await in the source of a spread in an object literal
  (`{ ...yield }`, `{ a: 1, ...await p }`) failed to compile and ran in the interpreter. The spread node is
  both a child of the literal and one of its property ids, and `NodeTransformer` visited it under both, so its
  yield was registered twice as a resumption point ("FAILED ASSERTION", or an `ArrayIndexOutOfBoundsException`
  in the nested case). Once that was fixed, the class failed JVM verification: the spread pushed the context and
  the scope before its source, and a yield saves the operand stack as untyped values; the source is now
  evaluated first. Upstream bugs, from the object spread of upstream Rhino 2.0 (1.8.0 has no object spread). The 33 remaining test262 scripts that fell
  back compile.
- Diagnostics (`BACKWARD_COMPATIBILITY.md` 2.4): a fallback after a `VerifyError`, when the class is loaded, is
  reported like a compiler failure; it was silent. The full check shows 103 test262 scripts in that case, all
  with a call that has a yield or an await in its arguments.

### Compiled generators with a direct construction in a yield or await (2026-10-22)

- Fix (all versions, compiled mode): `yield new C()` or `await new C()`, where `C` is a function declaration of
  the script (a direct call), failed to compile ("bad local variable type") and ran in the interpreter. The
  local holding the new object of a direct construction was never released, so the next yield saved it, unset
  on the regular path. Since "Direct calls evaluate their arguments once"; it also kept one local per direct
  construction in any function. The two remaining test262 scripts of the previous entry compile.

### Compiled generators with a return through nested try statements (2026-10-22)

- Fix (all versions, compiled mode): a generator or an async function returning out of nested try statements,
  such as a for-of or for-await-of loop whose head is a `var` destructuring pattern (its iterator guard is a try
  around the loop), failed to compile ("bad local variable type") and ran in the interpreter. A finally block of
  a generator returns to its callers through one table, so the verifier merges their locals; the scope saved by
  an inner try, which an exception thrown before it skips, was then unset where its handler reads it. The locals
  of the try statements and local blocks of a generator are now reserved and set to null on entry. The 52
  test262 scripts that fell back for that reason compile.

### A fallback to the interpreter is reported (2026-10-22)

- Diagnostics (all versions, `BACKWARD_COMPATIBILITY.md` 2.4): when the class compiler fails on a script with
  generators and the script is interpreted instead, the compilation reports a warning to its error reporter and
  logs it at `WARNING` with the JDK platform logger `org.monflabs.mozilla.javascript`, with the exception. The
  previous entry's bug went unnoticed for that reason. Scripts too large for a class file still fall back
  silently.

### Compiled increment of an element indexed by an element read (2026-10-22)

- Fix (all versions, compiled mode): `r[d[1]]++` failed to compile ("Stack underflow"): the code generator took
  the index `d[1]`, an element read whose own index is a number (`ISNUMBER_PROP` `RIGHT`), for a double, and
  called the variant of `elemIncrDecr` that takes a double index. It now requires a number result (`BOTH`), for
  `super` elements too. Upstream bug (Rhino 1.8.0 fails the same way). A script with generators compiles them in
  the interpreter when the class compiler fails, so the error went unnoticed there: since the previous entries
  (let/const in registers), the JavaScriptPerformance benchmark `generator_iterable_collection` hit it and ran
  interpreted, 2.5 times slower (181 → 410 ms in the harness; 2.5 s → 6.5 s for 20 runs alone, back to 2.5 s).

### The temporal dead zone of the bindings of switch clauses (2026-10-22)

- Fix (`VERSION_ECMASCRIPT`, both modes, `BACKWARD_COMPATIBILITY.md` 1.91): a let/const declared in a clause
  of a `switch` is uninitialized in the clauses entered past its declaration: a read, `typeof`, an assignment
  or an increment there throws a ReferenceError. In a function it read `undefined` (or `0` in compiled mode, and
  the value of a previous execution in a loop) and was written. The check recognized the switch by the
  `SwitchStatement` node, which IRFactory moves out of the scope holding the bindings; the previous entry
  therefore also put such bindings in registers in functions with closures, where reads had thrown. Bindings
  in registers are made uninitialized when the switch is entered, and checked by the references outside their
  clause; references in their clause, after the declaration, are not checked.

### let and const in registers in functions with closures (2026-10-22)

- Performance (plan M16, 16.11; `VERSION_ECMASCRIPT`, both modes): in a function with an activation object, the
  let/const bindings of the function and of its blocks that no nested function refers to live in registers, with
  their temporal dead zone checked from the syntax; a block or a loop head whose bindings are all registers gets
  no scope object and no per-iteration copies. 3 million iterations of a `let` loop in a function with a closure:
  84 → 6 ms compiled. Code evaluated in the scope of such a function other than a direct eval no longer sees
  these bindings (`BACKWARD_COMPATIBILITY.md` 1.88, updated).

### The arguments object of strict functions without an activation (2026-10-21)

- Performance (plan M16, 16.13; `VERSION_ECMASCRIPT`, both modes): a strict function that uses `arguments` and
  needs no activation object for anything else keeps its unmapped arguments object in a variable, created on
  entry, and its variables in registers; a function that keeps an activation keeps its other variables in
  registers when its arguments object is unmapped (strict, or non-strict without parameters); the arguments
  object gets its properties in one map. A strict function summing `arguments`: 818 → 200 ms compiled for 1
  million calls. Code evaluated in the scope of such a function other than a direct eval no longer sees its
  variables (`BACKWARD_COMPATIBILITY.md` 1.88, updated).

### Function objects created with their properties laid out (2026-10-21)

- Performance (plan M16, 16.12; all versions, both modes, no observable change): a function created under
  `VERSION_ECMASCRIPT`, or by code that is not strict under `VERSION_ES6`, gets its own properties (`length`,
  `name`, `arguments` and `caller` of a sloppy function, `arity`, `prototype`) in one map at once, with the same
  attributes and order. The prototype object of a function that is not a generator is created when `prototype`
  is first read. 1 million closures, compiled: 355 → 167 ms (`VERSION_ECMASCRIPT`), 505 → 187 ms
  (`VERSION_ES6`).
- Fix of the previous entry: a name that an activation or block scope on the way has is read from the slot found,
  not looked up again (6 million reads of the variables of a function with a closure under `VERSION_ES6`: 610 →
  480 ms compiled).

### Global names read from nested functions through the name cache (2026-10-21)

- Performance (plan M16, 16.14; all versions, both modes, no observable change): a name read from code whose scope
  is not the top scope (a nested function, a function with an activation, a block) checks the activations and
  block scopes on the way and then reads the slot that the per-site `GlobalNameCache` holds for the top scope,
  instead of looking the name up in the top scope and the global object. A function in a wrapper reading
  `Math.abs`: 205 → 88 ms compiled; SunSpider in one JVM (each file wrapped in a function): −4%, `access-nbody`
  −16%.

### Calls without `this` (2026-10-21)

- Performance (all versions, both modes, no observable change): a call of a non-strict function that cannot
  read its `this` (no `this`, `super` or direct `eval` in its body or its arrow functions; not a generator or an
  async function) no longer computes it: for an undefined `this`, that was a walk up to the global object at
  every call, and for a primitive, a wrapper object. The `this` is still computed when a debugger is set.
  Callbacks of `map`, `reduce` and `forEach` and calls through a variable: 122 → 106 ms compiled, 1,100 →
  1,060 ms interpreted.

### Number variables of functions with an activation (2026-10-21)

- Performance (`VERSION_ECMASCRIPT`, compiled mode, no observable change): the optimizer also runs on functions
  with an activation object, for the variables they keep in registers (the ones no nested function refers to):
  those that only hold numbers are doubles, and count as numbers for the parameters and returns of the
  functions they call. A function wrapping its declarations benefits. SunSpider in one JVM:
  `controlflow-recursive` 1,143 → 925 ms, `3d-morph` 773 → 694 ms.

### Number return values (2026-10-21)

- Performance (all versions, compiled mode, no observable change): a nested function declaration that only its
  direct calls can call and that always returns a number (each `return` has a number value: a literal, a number
  variable, arithmetic that cannot give a BigInt, a `?:` of numbers, or a call of such a function) returns it as
  a double to the direct calls from optimized code, which no longer box it; the other calls get it boxed.
  Recursive functions get their number parameters and returns together. A `?:` whose branches are numbers is a
  double. `fib` and `tak` in a wrapper 74 → 61 ms, SunSpider `controlflow-recursive` 1,000 → 950 ms.

### Number parameters of recursive functions (2026-10-21)

- Performance (all versions, compiled mode, no observable change): the nested function declarations that call
  themselves or each other get number parameters too: they are assumed to take numbers, then each parameter a
  call may pass something else is dropped until nothing changes (an argument is a number when it is a number
  literal, a number parameter never assigned, or arithmetic on those). The literal arguments of a caller that
  is not optimized (one with an activation, such as a wrapping function) now count as numbers. SunSpider
  `controlflow-recursive` 1,130 ms → 1,000 ms.

### Number parameters, and direct calls without `this` (2026-10-20)

- Performance (all versions, compiled mode, no observable change): the parameters of a nested function
  declaration are doubles when only its direct calls can call it (its name is used nowhere else in the enclosing
  function, which has no direct `eval` or `with`) and every call passes a number in that position; the
  optimizer handles the callers first. A direct call no longer computes the `this` of a function that cannot
  read it (no `this`, `super` or direct `eval` in its body or its arrow functions): for a non-strict function,
  that was a walk up to the global object at every call. SunSpider in one JVM: `math-spectral-norm` 745 ms →
  560 ms (alone 635 → 400 ms), `controlflow-recursive` 1,538 → 1,131 ms, `crypto-md5` 556 → 496 ms.
- Fix (all versions, compiled mode): a comparison of numbers passed to a direct call (`f(i < j)`, with `i` and
  `j` number variables) failed to compile with "Stack underflow" (an upstream bug, also in Rhino 1.8.0); the
  call passed the boolean as a double.

### Nested functions optimized like top-level functions (2026-10-20)

- Performance (all versions, compiled mode, no observable change): the optimizer, which keeps the variables that
  only hold numbers in double registers, ran on the top-level functions of a script only (as upstream); it now
  runs on nested functions too. Code wrapped in a function (a module pattern, the JavaScriptPerformance
  wrapper) was compiled with boxed numbers. SunSpider in one JVM: `math-spectral-norm` 1,839 ms → 745 ms,
  `bitops-3bit-bits-in-byte` 18,804 → 6,086 ms, `bitops-nsieve-bits` 919 → 312 ms, `access-fannkuch` 741 → 414 ms,
  `3d-morph` 1,258 → 765 ms, `access-nbody` 4,333 → 3,154 ms, `math-cordic` 1,628 → 1,142 ms.
- Conformance (`VERSION_ECMASCRIPT`, BACKWARD_COMPATIBILITY.md 1.90): in a function called directly, arithmetic
  whose two operands can both be BigInts (two parameters, or a parameter and an operand of unknown type) uses
  the generic operation instead of converting the parameters with ToNumber, which threw a TypeError for
  `mul(2n, 3n)`. Nested functions use this rule in every version, since they were not optimized before.

### Closure variables read from the activation found once per call (2026-10-20)

- Performance (`VERSION_ECMASCRIPT`, compiled mode, no observable change): a compiled nested function that reads
  or writes the variables of an enclosing function at their position (M14) keeps that function's activation in a
  register once it has found it, instead of walking the scope chain at every access
  (`ScriptRuntime.getOuterActivation`); generators keep the walk. SunSpider `math-spectral-norm` 2,150 ms →
  1,985 ms alone and 2,116 → 1,905 ms after the other SunSpider files; a closure updating a captured variable in
  a loop 380 → 235 ms.

### Array elements linked per call site (2026-10-20)

- Performance (all versions, compiled mode, no observable change): element reads and writes on a dense array
  link, per call site, to small methods that read or replace the element directly
  (`NativeArray.getDenseElement`, `setDenseElement`), with the general path for holes, growth, accessors, frozen
  and non-extensible arrays and other receivers. SunSpider `access-fannkuch` 1,319 ms → 830 ms, `access-nsieve`
  320 → 244 ms, `bitops-nsieve-bits` 1,175 → 934 ms compiled.

### Direct calls to nested function declarations (2026-10-20)

- Performance (all versions, compiled mode, no observable change): a call to a function declared in an
  enclosing function is a direct call, like a call to a top-level function: a static call guarded by a check
  that the name holds that function, with the regular call otherwise. The shared call path loses its inlining
  in a JVM that has run other scripts; SunSpider `math-spectral-norm` after the other SunSpider files 2,806 ms →
  2,296 ms, `controlflow-recursive` 3,534 → 2,591 ms.

### Function declarations at their position in the activation (2026-10-20)

- Performance (`VERSION_ECMASCRIPT`, no observable change): the function declarations of a function with an
  activation object that its nested functions refer to are read at their position in the activation, like its
  captured `var`s (M14), and a call of such a name in compiled code reads that position instead of looking the
  name up (`ScriptRuntime.getVarAndThis`, `this` undefined as for a name found in an activation). The names of
  nested function expressions stay dynamic (bound inside the expression). SunSpider `math-spectral-norm` in the
  JavaScriptPerformance wrapper: 2,450 ms → 2,358 ms compiled; level for a function with few names.

### Compiled functions called without a method handle (2026-10-20)

- Performance (all versions, compiled mode, no observable change): upstream calls a compiled function through
  the `MethodHandle` of its method, held in a field of its `MHJSFunctionCode`; the JIT does not inline through a
  handle that is not a constant, so every call through `Function.call` (not a direct call of a top-level
  function) was a real call. On its first call, a function now gets an instance of a class generated by
  `LambdaMetafactory` that calls the compiled method directly. SunSpider `math-spectral-norm` (in the
  JavaScriptPerformance wrapper): 2,790 ms → 2,500 ms; 2,000 functions run once: level.

### Method calls on primitive strings without a String object (2026-10-20, plan M16)

- Fixed and performance (`VERSION_ECMASCRIPT`): `s.m()` on a primitive string looks `m` up on `String.prototype`
  and its plain prototypes directly and calls it with the string as `this` when it is a data property holding a
  user function or a built-in that takes a primitive `this` (all the `String.prototype` methods now do), without
  creating a String object (`ScriptRuntime.stringMethod`, `LookupResult.getThisValue`). The built-ins no longer
  call an overridden `String.prototype.toString` (`BACKWARD_COMPATIBILITY.md` 1.89); a non-strict function
  still gets a String object. `indexOf`, `charCodeAt`, `slice` and `startsWith` in a loop, 3 million times:
  598 ms → 425 ms compiled, 1,425 ms → 1,099 ms interpreted. `VERSION_ES6` keeps the String object.

### Direct calls evaluate their arguments once (2026-10-20)

- Performance (all versions, compiled mode, no observable change): a call to a top-level function compiles to a
  direct call of its static method, with a regular call when the name no longer holds that function. The
  arguments were generated twice, once for each path; they are now evaluated once into locals that both paths
  read (not in generators, whose saved locals are references). A function that calls itself shrinks below the
  325 bytes of bytecode that C2 inlines into a hot caller: the recursive `fib` of the JavaScriptPerformance
  `ubench` suite, 345 → 311 bytes, runs 100 ms → 83 ms.

### Four compiled-mode fixes found by the JavaScriptPerformance benchmarks (2026-10-19)

- Fixed (all versions, compiled mode): in a generator or async function, a `yield` or `await` in the value of a
  destructuring pattern (`const [a, b] = await Promise.all(...)`, `var { x } = yield`, `[a, b] = yield`) lost the
  scope holding the pattern's temporaries: the code generator marked the scope local live only after the
  initializers of `ENTER_SCOPE`, so it was not saved at the suspension, and the pattern failed with
  `ReferenceError: "$0" is not defined`. An upstream bug.
- Fixed (all versions, compiled mode): a generator or async function that returned `null` completed with
  `undefined` (`OptRuntime.getGeneratorReturnValue` took the Java `null` for "no value"). An upstream bug.
- Fixed (all versions, compiled mode): an object literal held its object, the home object of its methods, in a JVM
  local that was never released, so a function with more than about a thousand inline object literals failed to
  compile ("Program too complex (out of locals)"); and after a nested literal, a method of the outer literal got
  the inner object as its home object (`super` looked up the wrong prototype). Upstream moves large literals to
  separate methods, which hid the leak, but not in a function with variables in registers (M14), so Octane's
  `pdfjs` no longer compiled under `VERSION_ECMASCRIPT`.
- Fixed (`VERSION_ECMASCRIPT`, compiled mode): a function with an activation object and more than 256 variables
  that no closure refers to keeps them in the activation instead of registers, within the 1024 JVM locals of a
  method.

### `push` and `unshift` without a lookup per element (2026-10-19, plan M16)

- Performance (`VERSION_ECMASCRIPT`): the fast path of `push` and `unshift` on a dense array checked that no
  prototype has a property at the indexes written with a lookup per element (`push`) or a scan of the prototypes'
  keys (`unshift`). An array whose prototype is an empty `Array.prototype` followed by plain objects without index
  keys now skips it: `Array.prototype` is checked by its length, and the other prototypes once, then again only
  after a change to an object of a cached prototype chain (`PropertyCache.epoch()`, kept in
  `TopLevel.indexFreeArrayPrototype`). 4 million calls on 20-element arrays, compiled: `push(x)` 100 ms → 80 ms,
  `push(x, y, z)` 82 ms → 55 ms, `unshift(x)` 400 ms → 150 ms; interpreted `unshift(x)` 190 ms → 110 ms.

### Array patterns and array species without lookups (2026-10-19, plan M16)

- Performance (`VERSION_ECMASCRIPT`): an array pattern assigns a plain name element the iterator step directly,
  its temporaries are no longer initialized to `undefined`, and a pattern that only binds names in a `let`/`const`
  declaration or a parameter list is no longer wrapped in the `try`/`finally` that closes its iterator (nothing in
  it can throw while the iterator is open). `IteratorRecord.open` recognizes an array whose iteration methods are
  the original ones from slots cached in the realm (`TopLevel.arrayIteration`), and steps a `NativeArray` by `int`
  index. 300,000 executions, compiled / interpreted: `let [x, y, z] = a` 7 ms → 4 ms / 130 ms → 58 ms,
  `[x, y] = [y, x]` 9 ms → 5 ms / 104 ms → 79 ms, `for (const [k, v] of pairs)` 7 ms → 5 ms / 71 ms → 43 ms.
- Fixed (`VERSION_ECMASCRIPT`): the target of a name element is resolved before the iterator is stepped
  (13.15.5.5 IteratorDestructuringAssignmentEvaluation), observable with a `with` statement over a proxy.
- Performance (all versions, no observable change): ArraySpeciesCreate (`slice`, `splice`, `concat`, `map`,
  `filter`, `flat`, `flatMap`) creates a plain array directly when the array inherits the original
  `Array.prototype.constructor` and `Array[Symbol.species]` of the realm, checked from slots cached in the realm
  (`TopLevel.arraySpecies`). Compiled, 200,000 calls: `concat` 41 ms → 24 ms, `slice` 22 ms → 17 ms, `splice`
  23 ms → 17 ms.
- Fixed (all versions, compiled mode): in a compiled generator or async function, a `return`, `break` or
  `continue` that leaves a block scope held in a scope object (such as the `const` of a `for await` loop) made the
  code generator treat the scope as closed for the code after the jump, so a later `await` or `yield` in that scope
  did not save it: `for await (const x of …) { return; }` failed with a `NullPointerException`, or a
  "redeclaration" error when an outer `x` existed. The `LEAVE_SCOPE` of a jump (`Node.JUMP_EXIT_PROP`) no longer
  counts. The statement-wide guard of array patterns hid it in test262 (`for-await-of/*-ary-ptrn-rest-id-iter-close`).
- Tests: `ArrayIterationCacheTest`, `ArraySpeciesCacheTest`, `AsyncIterationTest.forAwaitLeftByAJump`.

### A write in the temporal dead zone throws after its right-hand side (2026-10-19, plan M16)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.2): an assignment from a closure to a `let`/`const`
  binding that is not initialized yet threw before evaluating its right-hand side; it now evaluates it, then throws
  (PutValue: SetMutableBinding, ECMA-262 §9.1.1.1.5 step 3), as a write in the same function already did. In
  `NodeTransformer`, the runtime check sits between the value and the store (`Token.TDZ_AFTER`, which both backends
  compile to the existing operations). Found by the M16 analysis; test262 does not cover it. A compound assignment
  (`c += …`) reads the binding first and still throws before its right-hand side.
- Tests: `TemporalDeadZoneWritesTest`.

### Arrays stay dense across small gaps (2026-10-19, plan M16)

- Performance (all versions, no observable change): a write to an index below 1,024 grows the dense array of a
  `NativeArray` whatever its capacity (before, only up to 1.5 times the capacity). An array filled from its last
  index down (`for (i = n - 1; i >= 0; i--) a[i] = …`, as `v8-crypto` does) or with an early gap no longer moves
  its elements to the slot map for good, where every access looked the index up in a hash map first. Holes are
  stored as `NOT_FOUND` in the dense array, as before. `v8-crypto` −22% (compiled), −3% (interpreted); a
  300-element array filled downward: 26 ms → 13 ms.
- Tests: `ArrayHolesTest`.

### Integers convert to strings without the double formatter (2026-10-19, plan M16)

- Performance (all versions, no observable change): `ScriptRuntime.toString` gives an `Integer` its `Integer.toString`
  and an integral double below 2^53 (but `-0`) its `Long.toString`, instead of the shortest-digits algorithm of
  `DoubleFormatter`: below 2^53 the digits of the integer are the shortest that round-trip, so the result is the
  same. Compiled, 1 million conversions: `String(i)` 32 ms → 15 ms, `"x" + i` 22 ms → 7 ms; `[...].join()` of
  1,000 integers 2.8 times faster in both modes; `JSON.stringify` of objects with integer values 94 ms → 81 ms.
  Fractional numbers are unchanged.
- Tests: `NumberToStringTest.integersAroundTheSafeRange`.

### Tests of property assignments (2026-10-19, plan M16)

- `PropertyAssignmentTest`: assignments to own, inherited, accessor, read-only, frozen, sealed and non-extensible
  properties, in loops where the prototype changes. Written for 16.5 (assignments looking the property up once),
  which was dropped: every version of it regressed `v8-richards` in the perf gate (see `OPTIMIZATION.md`). No
  engine change.

### Compiled generators complete without a stack trace (2026-10-19, plan M16)

- Performance (all versions, no observable change): a compiled generator (and so an async function) signals its
  completion with a `NativeIterator.GeneratorCompletion`, a `JavaScriptException` holding the `StopIteration` that
  records no Java stack trace and whose details do not convert the value. Converting it threw and caught a
  TypeError, with its own stack trace and message formatting: together about 10 µs per completed generator, which
  made compiled generators 5 times slower than interpreted ones. 30,000 calls, compiled: a generator returning a
  value 333 ms → 7 ms, an async function 365 ms → 13 ms, `for-of` over a generator 49 ms → 13 ms. Legacy
  generators still throw `StopIteration` to the script.
- Tests: `GeneratorCompletionTest`.

### Object literals put their properties directly (2026-10-19, plan M16)

- Performance (`VERSION_ECMASCRIPT`, no observable change): the properties of a plain object literal that defines no
  getter or setter are put directly, as under `VERSION_ES6`, instead of `defineOwnProperty` with a descriptor (the
  CreateDataPropertyOrThrow semantics, kept for the literals with accessors: a data property replaces an accessor
  of the same literal). Nothing in such a literal can be anything but a data property of the object, which is new.
  1 million literals, compiled: `{a, b, c, d}` 118 ms → 102 ms, `{x, y}` 61 ms → 44 ms, a nested literal
  49 ms → 36 ms; interpreted 10–15% faster.
- Tests: `ObjectLiteralPropertiesTest`.

### Per-iteration copies of loop scopes only where a closure can capture them (2026-10-19, plan M16)

- Performance (`VERSION_ECMASCRIPT`, no observable change): a `for (let/const …)`, `for-in` or `for-of` loop whose
  bindings live in a scope object copies that scope on each iteration (`COPY_SCOPE`) only if its head or body
  creates a function or a class or calls `eval` directly (`IRFactory.mayCapture`): without them, nothing can
  observe that the iterations share one scope. 3 million iterations of a top-level `let` loop: 271 ms → 180 ms
  (compiled), 441 ms → 360 ms (interpreted); `for (const v of a)` in a function with a closure: 92 ms → 67 ms.
- Tests: `PerIterationBindingsTest`.

### Writes of global let bindings through the name cache (2026-10-19, plan M16)

- Performance (`VERSION_ECMASCRIPT`, no observable change): an assignment or `++`/`--` to a global `let` writes the
  slot that `GlobalNameCache` holds, as for a global `var`, when the binding is initialized and the top scope is not
  sealed; a `const`, the temporal dead zone and any other slot take the lookup, which throws as before. 3 million
  writes from a function: `G++` 140 ms → 12 ms, `G = i` 103 ms → 29 ms (compiled); `G++` 325 ms → 135 ms
  (interpreted).

### `VERSION_ECMASCRIPT` is the default language version (2026-10-19, plan M15)

- Breaking (embeddings that do not set a version, BACKWARD_COMPATIBILITY 2.3): a new `Context` and a new
  `CompilerEnvirons` use `VERSION_ECMASCRIPT` instead of `VERSION_ES6`, and so do the shell (`-version 250` by
  default), the debugger and the `javax.script` engine (`LANGUAGE_VERSION` `"250"`). `VERSION_ES6` and the older
  versions keep their behavior; the gates stay.
- `javax.script` engine: the scope of a script is kept while the engine and global bindings are the same, so the
  global `let`, `const` and `class` declarations of a script are visible to the next ones; `BindingsObject` stores
  the data properties defined on it (a global function declaration under `VERSION_ECMASCRIPT`) in the bindings.

### Property accesses cache the property found on the prototype chain (2026-10-18, plan M14)

- Performance (all versions, no observable change): a named property get or method lookup (`o.p`, `o.m()`) has a
  `PropertyCache`: per call site in compiled code, linked by `DefaultLinker` (with the name as a constant) when the
  first receiver is an object that inherits the property, the sites of own properties keeping the direct path; per
  name of the code in the interpreter (`InterpreterData.propCaches`). For a receiver of the cached class it looks
  the name up in the receiver only: an own property is read directly; otherwise the slot found on the prototype
  chain is used when the receiver's prototype is the cached one, the slot is not stale and no object of the chain
  changed since. The objects of a cached chain are marked (`SlotMapOwner.cachedPrototype`): adding or removing one
  of their properties (`EmbeddedSlotMap`, `HashSlotMap`), replacing their map (`setMap`) or changing their
  prototype (`setPrototype`) increments a global counter that every cache checks. Only objects whose class looks
  named properties up in its slot map and whose map is one of these (not the thread-safe maps) are cached; the
  cache is held in one immutable entry, and a site stops filling it after 64 attempts. Compiled, 3 million
  accesses three levels up: a method 66 ms → 41–54 ms, a property 45 ms → 18–23 ms (one level up and
  interpreted: level); `protochain` benchmark −28% compiled, −13% interpreted.

### Nested functions read captured variables at their position in the activation (2026-10-18, plan M14)

- Performance (`VERSION_ECMASCRIPT`): a nested function reads and assigns a variable of an enclosing function at its
  slot in that function's activation (`Node.OUTER_VAR_PROP`: the number of functions out and the index;
  `ScriptRuntime.getOuterVar`/`setOuterVar`) instead of a name lookup through the scope chain. `NodeTransformer`
  hands the slot variables of a function down to its nested functions (`FunctionNode.getOuterVars`), only those that
  no scope inside it declares (a nested function then resolves the name to it whenever it does not resolve it
  itself). At runtime the activation is the first `NativeCall` on the scope chain whose function has the owner's
  descriptor (the descriptor of the nested function, that many parents out), its variable checked by name; the
  name is looked up otherwise. The interpreter reuses `Icode.ACTIVATION_GETVAR`/`ACTIVATION_SETVAR` (the number of
  functions out in the high byte of the index, the name in the string register), as the icodes fill their byte. A
  closure reading and assigning captured variables in a loop: 202 ms → 50 ms (compiled), 571 ms → 517 ms
  (interpreted).

### Captured variables at a fixed position of the activation (2026-10-18, plan M14)

- Performance (`VERSION_ECMASCRIPT`): in a function with an activation object, the reads and assignments of its own
  variables that nested functions refer to (`Node.ACTIVATION_VAR_PROP`, set by `NodeTransformer`) go to their slot
  in the activation (`NativeCall.getVar`/`setVar`, the slots kept by index at its creation and looked up again when
  stale) instead of a name lookup; the nested functions still look them up by name. Compiled code keeps the
  activation in a register (and no longer moves literals to separate methods then); the interpreter has
  `Icode.ACTIVATION_GETVAR`/`ACTIVATION_SETVAR`. A loop updating a variable that a closure captures: 143 ms →
  65 ms (compiled), 767 ms → 635 ms (interpreted), close to the same loop without a closure (58 ms).

### Activation objects without the variables in registers (2026-10-17, plan M14)

- Performance (`VERSION_ECMASCRIPT`): `NativeCall` no longer defines the parameters and variables that live in
  registers (`JSDescriptor.isParamOrVarInRegister`), the array of a rest parameter aside (compiled code reads it
  from there): each was a property created on every call. A function with a `catch` clause and 7 variables,
  called 3 million times: 592 ms → 87 ms (compiled), 1,295 ms → 866 ms (interpreted).

### Variables in registers in functions with closures (2026-10-17, plan M14)

- Performance (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.88): a function that needs an activation object
  (a closure, a `catch` clause, `super`, ...) no longer keeps all its parameters and variables in it, where each
  access was a name lookup: `NodeTransformer.keepVarsInRegisters` leaves there only the names that a nested function
  refers to (and the catch parameters, function declarations, let/const and class bindings); the other `var`s and
  parameters become registers (`FunctionNode.isVarInRegister`), in both backends. Not done with a direct eval or
  `with` in the function or a nested one, with `arguments`, or for generators. A loop in a function with a `catch`
  clause: 156 ms → 52 ms (compiled); with a closure over one of its variables: 171 ms → 115 ms (compiled),
  890 ms → 760 ms (interpreted).

### Spread and iterator records without iterator objects (2026-10-17, plan M14)

- Performance (`VERSION_ECMASCRIPT`): array spread opens an `IteratorRecord`, which reads an array with the original
  iteration methods by index (as `for-of` and destructuring already did), without creating an iterator. An
  `IteratorRecord` (for-of, destructuring, spread) steps the other built-in iterators (`Map`, `Set`, `String`, ...)
  through `ES6Iterator.step`, without result objects. Spreading an 8-element array: 40 ms → 19 ms (compiled) and
  50 ms → 38 ms (interpreted) for 200,000 spreads; `for (const [k, v] of map)` 39 ms → 19 ms (compiled);
  `f(...args)` 63 ms → 50 ms (compiled).

### Built-in iterators stepped without result objects (2026-10-17, plan M14)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.87): `ES6Iterator.makeIteratorResult` creates an
  ordinary object of the intrinsic `%Object.prototype%` with own data properties, rather than `cx.newObject` and
  `putProperty`, which called setters inherited from `Object.prototype`.
- Performance (`VERSION_ECMASCRIPT`): with the result objects unobservable, `IteratorLikeIterable` (spread,
  `Array.from`, the `Map`/`Set`/`WeakMap`/`WeakSet` constructors, `Promise.all`, ...) steps a built-in iterator whose
  `next` is the original one (`ES6Iterator.isNextMethod`) through `ES6Iterator.step`, without calling `next` or
  creating `{ value, done }` objects. Spreading an 8-element array: 170 ms → 40 ms (compiled) and 184 ms → 50 ms
  (interpreted) for 200,000 spreads.

### Typed arrays use the intrinsic constructors (2026-10-16, plan M14)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.86): the buffer of a new typed array and the result of
  `toReversed`, `toSorted` and `with` are created with the intrinsic `%ArrayBuffer%` and typed array constructors
  (`TopLevel.getBuiltinCtor`), not by looking up the global property of that name, which a script may have replaced.
  Found while making the built-in cache lazy.

### Lazily loaded built-ins stay lazy (2026-10-16, plan M14)

- Performance (all versions, no behavior change): `TopLevel.cacheBuiltins` no longer builds every lazily loaded
  constructor (`Map`, `Set`, `Promise`, `BigInt`, `Proxy`, the typed arrays, `ArrayBuffer`, `DataView`, ...) when a
  scope is initialized; the cache keeps their `LazilyLoadedCtor` and builds the constructor on first use. If the
  script has replaced or deleted the global property by then, the constructor is built in a slot of its own and the
  property is put back as the script left it (no setter called, attributes kept). Isolates share the lazy entries
  of their parent.
- Perf gate against the previous commit: `startup.50scopes` −33% (`VERSION_ECMASCRIPT`) and −42% (`VERSION_ES6`),
  now below `perf-baseline` (the cache built about 45% of the initialization); the other metrics unchanged.

### Cache of top-level names (2026-10-15, plan M14)

- Performance (all versions, no behavior change): the names of top-level code, and of the script's functions that
  keep their variables in registers, are resolved through a per-site `GlobalNameCache`: the slot of the global object
  (or of a global let/const) the name was found in, used again while the lookup would find the same slot. Compiled
  code links them in a new `GNAME` namespace (`GNAME:GET`, `BIND`, `SET`, `GETWITHTHIS`, and `NAME:INCRDECR`, which
  replaces the static call to `ScriptRuntime.nameIncrDecr`); the interpreter keeps one cache per name of each
  `InterpreterData`, used when the scope is the top scope. A slot that leaves its map (removed, replaced, or copied
  into a promoted map) is marked `Slot.stale`; a global let/const shadowing a property is seen through the size of
  the top scope, which only grows. The cache holds the scope and the slot weakly.
- Found with the perf gate against `perf-baseline`: the scripts of `testsrc/perf` spend most of their time looking up
  global variables, and under `VERSION_ECMASCRIPT` those lookups were 10–25% slower in compiled mode (the JIT
  profile left by the larger `VERSION_ECMASCRIPT` initialization; `run.strbuild.cmp.ecma` failed the gate at
  +18.7%). Perf gate against the previous commit: `typedarray` −42% to −66%, `toprimitive` −31% to −50%,
  `strbuild` −34% to −49%, `instanceof` −31% to −44%, `protochain` −28% to −53%, `megamorphic` −21% to −52%,
  `arith` −30% to −35%, `concat`, `regexp`, `stringmethods`, `wideobject` −10% to −28%, `v8-earley-boyer` −3% to
  −16%; the other V8 benchmarks unchanged (`v8-richards.cmp`, bimodal, measured −49% over 7 rounds).

### Last M13 residuals (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.83): with parameter expressions, the function
  declarations of the body are instantiated after the parameters (an EMPTY node with `Node.FUNCTION_DECLS_PROP`
  after the parameter initialization; `CallFrame` and the compiled prologue skip them). In an arrow function, a body
  function declaration that a parameter names becomes an assignment to a renamed body binding
  (`Parser.separateBodyVars`), and `arguments` is renamed like the other names.
- Fixed (`VERSION_ECMASCRIPT`): a `break` or `continue` that leaves a `finally` block completes with the value of
  the finally statements before it (a temp of the block, `IRFactory.jumpOutOfFinally`).
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.84): a compound assignment inside `with` reads the value
  from the scope its `BINDNAME` found (`Node.BOUND_NAME_PROP`, `Icode.BOUND_NAME`, `ScriptRuntime.boundName`).
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.85): built-in getters declared after
  `withPrimitiveThis` receive a primitive `this` through `call` and `apply`; the `flags` getter of RegExp then
  throws a TypeError.
- Tests: `ConformanceResidualsTest.functionDeclarationsAfterParameters`, `breakInFinallyCompletionValue`,
  `compoundAssignmentInWithResolvesOnce`, `regExpFlagsGetterRejectsPrimitives`.
- test262: 42,215 → 42,223 of 42,616.

### Primitive receivers and super increment (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.81): a strict getter read on a primitive receives the
  primitive (the context records the temporary wrapper during the read, `AccessorSlot.FunctionGetter` swaps it);
  an assignment to a property of a primitive is the wrapper's [[Set]] with the primitive as receiver, failing in
  strict code only when [[Set]] fails.
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.82): `super[key]++` and `super.x++` go through
  `ScriptRuntime.superElemIncrDecr` in both modes: the key is evaluated once, the value converted with ToNumeric.
- Tests: `ConformanceResidualsTest.accessorsReceiveThePrimitive`, `superIncrementEvaluatesKeyOnce`.
- test262: 42,210 → 42,215 of 42,616.

### Parser and TypedArray residuals (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`): `await` stays an identifier after a `"use strict"` directive of a script, so
  `await: 1;` is a label.
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.79): a generator declared in a block or a `switch` case is
  not hoisted to the function in sloppy mode.
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.80): `"NaN"` is a canonical numeric key of a TypedArray.
- Fixed (`VERSION_ECMASCRIPT`): an anonymous class that is the value of a property is named after its key, computed
  keys and symbols included.
- Docs: cross-realm behavior is a documented limit in `doc/CONFORMANCE_MONFLABS.md`.
- Tests: `ConformanceResidualsTest.awaitLabelInStrictScript`, `blockGeneratorsAreNotHoisted`, `typedArrayNaNKey`,
  `anonymousClassNamedByComputedKey`.
- test262: 42,206 → 42,210 of 42,616.

### Proxy and String object internal methods (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.78): `Object.prototype.toString` checks IsArray before
  reading `@@toStringTag`; `Object.defineProperties` goes through [[OwnPropertyKeys]] and [[GetOwnProperty]];
  `Reflect.ownKeys` keeps the key order of a proxy; a String object rejects an incompatible definition of one of its
  indexes.
- Javadoc of `Context.VERSION_ECMASCRIPT`: added the missing entries for 1.74–1.77.
- Tests: `ConformanceResidualsTest.toStringReadsIsArrayBeforeTheTag`, `definePropertiesUsesOwnPropertyKeys`,
  `reflectOwnKeysKeepsProxyOrder`, `stringIndexesCannotBeRedefined`.
- test262: 42,202 → 42,206 of 42,616.

### Destructuring target order (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.77): an object pattern evaluates the reference of a
  property, element or private field target (object and key expression, in temps) before reading the source
  property, and converts a computed key of the pattern right away.
- Tests: `ConformanceResidualsTest.destructuringTargetReferenceBeforeGet`.
- test262: 42,198 → 42,202 of 42,616.

### push and unshift with prototype indexes (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.76): the dense fast path of `push` and `unshift` is taken
  only when no prototype has a property at the indexes written (a lookup per pushed element; for `unshift`, the
  integer keys of the prototypes that are not empty arrays).
- Tests: `ConformanceResidualsTest.pushAndUnshiftHonorPrototypeIndexes`.
- test262: 42,194 → 42,198 of 42,616.

### Loop head temporal dead zone (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.75): a closure in the head expression of
  `for (let/const ... in/of ...)` that reads a loop binding sees it in its temporal dead zone: the parser renames
  those references to bindings of a block around the loop that are never initialized (only for that shape).
- Tests: `ConformanceResidualsTest.loopHeadClosuresSeeTheTemporalDeadZone`.
- test262: 42,188 → 42,194 of 42,616.

### Switch discriminant and catch parameter scopes (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.74): the discriminant of a `switch` and the parameter of
  a `catch` do not see the `let`/`const` declarations of the block (the parser renames those they name, as for the
  parameters of functions).
- Tests: `ConformanceResidualsTest.switchDiscriminantAndCatchParameterSeeOutside`.
- The ReferenceError and TypeError messages name a renamed binding as written.
- test262: 42,185 → 42,188 of 42,616.

### Generator return inside a destructuring pattern (2026-10-15, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.73): the `finally` that closes the iterators of a
  destructuring statement reads the completion in the local of its `try` (the throwable, in both backends; only
  generators can return there, so compiled non-generator code passes null): a generator's return closes them as a
  return completion, whose errors are thrown.
- Tests: `ConformanceResidualsTest.generatorReturnClosesDestructuringIterators`.
- test262: 42,168 → 42,185 of 42,616 (99.0%).

### Parameters and the body's lexical declarations, ArrayBuffer allocation order (2026-10-14, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.68): the parameters do not see the `let`/`const`
  declarations of the body (the parser renames those the parameters name, as for the `var` declarations).
- Fixed (`VERSION_ECMASCRIPT`, 1.72): `new ArrayBuffer(length)` reads the prototype of newTarget before allocating.
- Tests: `ConformanceResidualsTest.parametersDoNotSeeBodyLexicals`, `arrayBufferPrototypeBeforeAllocation`.
- test262: 42,164 → 42,168 of 42,616.

### %ThrowTypeError% on Function.prototype (2026-10-14, plan M13)

- Changed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.71, decision 2026-10-14): `Function.prototype.caller`
  and `arguments` are accessors of %ThrowTypeError% (AddRestrictedFunctionProperties); sloppy functions get own
  `arguments` (the legacy arguments of the running call) and `caller` (undefined, as the caller is not tracked)
  properties.
- Tests: `ConformanceResidualsTest.restrictedFunctionProperties`.
- test262: 42,157 → 42,164 of 42,616.

### Object literal accessors, class heritage strictness, AsyncIterator this (2026-10-14, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.70): a data property of an object literal with
  accessors is defined, so it replaces an accessor of the same name.
- Fixed: a function in the heritage of a class is strict code even when the script is sloppy (a function parsed in
  strict code is marked strict); `%AsyncIteratorPrototype%[@@asyncIterator]` returns a primitive `this` unchanged.
- Tests: `ConformanceResidualsTest.dataPropertyAfterAccessorInLiteral`, `classHeritageIsStrict`.
- test262: 42,154 → 42,157 of 42,616.

### Primitive this of strict methods and built-ins (2026-10-14, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.69): a method call on a primitive hands the
  primitive as `this` to a strict function, or to a built-in that takes it (the lookup wraps the method in a call
  that binds the primitive; no backend change): `Object.prototype.toLocaleString`, the String matcher methods,
  `isWellFormed`/`toWellFormed`, RegExp `@@matchAll`/`@@split`, `Date.prototype[@@toPrimitive]`. `flatMap` passes
  its `thisArg` unchanged, and `ScriptRuntime.getV` (GetV with a primitive receiver) serves `JSON.stringify` (the
  `toJSON` of a BigInt) and `Iterator.from` (`@@iterator` of a string).
- `ClassDescriptor.Builder.withPrimitiveThis(boolean)` opts methods in and out.
- Tests: `ConformanceResidualsTest.primitiveThis`.
- test262: 42,138 → 42,154 of 42,616.

### Parameter closures and the body's var declarations (2026-10-14, plan M13)

- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.68): with parameter expressions, the `var` bindings of a
  function body that a closure of the parameters names are renamed by the parser (a separate var environment,
  FunctionDeclarationInstantiation step 28), so the closure resolves the name outside the function; nothing changes
  at run time or in the backends. Skipped when the body uses a direct `eval` or `with`.
- Tests: `ConformanceResidualsTest.parameterClosuresDoNotSeeBodyVars`.
- test262: 42,118 → 42,138 of 42,616 (98.9%).

### Functions without arity, yield in arrow parameters (2026-10-14, plan M13)

- Changed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.66, decision 2026-10-14): functions have no `arity`
  property (JavaScript 1.2, a copy of `length`), as in ECMAScript; `VERSION_ES6` keeps it.
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.67): a `yield` expression in the parameters of an arrow
  function is an early error.
- Tests: `ConformanceResidualsTest.noArity`, `yieldInArrowParameters`.
- test262: 42,112 → 42,118 of 42,616.

### Long tail: class early errors, decodeURI, Math.log2, final sigma, Proxy.revocable (2026-10-14, plan M13)

- Fixed (classes, a `VERSION_ECMASCRIPT` feature): a generator or async generator `constructor` and a static
  generator `prototype` method are early errors, and so is an escaped `static` used as a modifier.
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.65): `decodeURI` decodes U+FFFE/U+FFFF to themselves;
  `Math.log2` is exact for powers of two; lower casing applies Final_Sigma over code points (the JDK misses a
  supplementary case-ignorable before the sigma); the revoke function of `Proxy.revocable` has no `prototype`.
- Tests: `ConformanceResidualsTest`.

### JSON source text access, Array.fromAsync (2026-10-14, plan 12.6-12.8)

- New (`VERSION_ECMASCRIPT`): a `JSON.parse` reviver gets a third argument, a context object whose `source` is the
  source text of a primitive value still holding the value parsed from it (12.6); `JSON.rawJSON(text)` (a frozen,
  null-prototype object for the text of a JSON primitive, emitted verbatim by `JSON.stringify`) and
  `JSON.isRawJSON`. The JSON parser records the source of the values only when a reviver is given.
- New (`VERSION_ECMASCRIPT`): `Array.fromAsync(items, mapfn, thisArg)` (12.7), over an async iterable, a sync
  iterable (through an Async-from-Sync iterator) or an array-like, awaiting each value and each result of `mapfn`;
  each step runs in the reaction of the awaited promise. An error of `mapfn` or of a definition closes an iterator
  (its `return` result is awaited first). An array-like longer than 2^32 - 1 with a `this` that is not a
  constructor is a RangeError.
- `Date.parse` (12.8) already passed test262.
- Tests: `JsonSourceTextTest`, `ArrayFromAsyncTest`.
- test262: 41,981 → 42,097 of 42,616 (98.5% → 98.8%); `json-parse-with-source` and `Array.fromAsync` 100%.

### Math.sumPrecise, Map and WeakMap upsert, Iterator.concat, Uint8Array base64 (2026-10-14, plan 12.1-12.5)

- `Error.isError` (12.1) already passed (stock Rhino has it).
- New (`VERSION_ECMASCRIPT`): `Math.sumPrecise(items)` (12.2), the exactly rounded sum of an iterable of Numbers
  (no coercion: anything else is a TypeError, and the iterator is closed). The sum is Shewchuk's algorithm with the
  overflow handling of the proposal's polyfill (non-overlapping partials, a count of 2^1024), measured against an
  exact `BigDecimal` sum (Nashorn's choice): equal on 300,000 random and edge cases, 18 times faster on usual values
  (8 ms against 145 ms for a million values) and 2.7 times faster on values spread over the whole exponent range.
- New (`VERSION_ECMASCRIPT`): `Map.prototype.getOrInsert`/`getOrInsertComputed` and the `WeakMap` ones (12.3); a
  key the callback sets meanwhile has its value replaced. The test262 runner no longer skips `upsert`.
- New: `Iterator.concat(...items)` (12.4), an Iterator Helper over each iterable in turn (each argument must be an
  object with a `@@iterator` method; its iterator is opened when the concatenation reaches it; `return()` closes the
  current one).
- New (`VERSION_ECMASCRIPT`): `Uint8Array.fromBase64`/`fromHex` and `Uint8Array.prototype.toBase64`/`toHex`/
  `setFromBase64`/`setFromHex` (12.5), with the `alphabet` (`base64`, `base64url`), `lastChunkHandling` (`loose`,
  `strict`, `stop-before-partial`) and `omitPadding` options; the `setFrom` methods write the bytes decoded before an
  invalid character, then throw, and return `{read, written}`. Encoding uses `java.util.Base64` and `HexFormat`.
- Noticed: stock Rhino prints the subnormal `2 * 5e-324` as `9.9e-324` instead of the shortest `1e-323` (M13).
- Tests: `MathSumPreciseTest`, `UpsertTest`, `IteratorConcatTest`, `Uint8ArrayBase64Test`.
- test262: 41,810 → 41,981 of 42,616 (98.1% → 98.5%); `Math.sumPrecise`, `upsert`, `iterator-sequencing` and
  `uint8array-base64` 100% (the immutable `ArrayBuffer` tests of `setFromBase64`/`setFromHex` are a later proposal).

### Import attributes and JSON modules (2026-10-14, plan 11.6)

- New (modules and `import()`, which are `VERSION_ECMASCRIPT` features): the `with { key: "value", ... }` clause
  of `import` and `export ... from` (a key repeated is an early SyntaxError), and the `with` option of `import()`
  (its own enumerable string keys, string values, else a rejected TypeError). A module request is the specifier
  with its attributes, so the same specifier imported as JavaScript and as JSON gives two modules.
- `type: "json"` loads a JSON module (decision 2026-10-14, as in Nashorn the engine builds it): the loaders return
  the text as before, the engine parses it as JSON into a module whose only export, `default`, is the value, shared
  by every JSON import of that module in the realm; invalid JSON is a SyntaxError. A loader that returns a module of
  Java values gives it as is. The `ModuleLoader` API is unchanged.
- Another attribute key is a SyntaxError when the module is loaded (a TypeError for `import()`), another `type` a
  TypeError.
- The test262 runner no longer skips `import-attributes` and `json-modules`; it skips the `import-text` and
  `import-bytes` proposals (after ES2026), whose tests it skipped before through `import-attributes`.
- Tests: `ModuleTest.jsonModules`.
- test262: 41,721 → 41,810 of 42,616 (97.9% → 98.1%); `import-attributes` and `json-modules` 100%.

### RegExp pattern modifiers (2026-10-14, plan 11.4)

- New (`VERSION_ECMASCRIPT`): modifiers groups `(?ims-ims:...)`, which set or clear the `i`, `m` and `s` flags for
  their disjunction, with the early errors (repeated or unknown flags, `(?-:`). The flags are recorded on the parse
  tree and selected at emit time where the engine decides at compile time (case-insensitive literals, the case
  folding of each class); a `SETFLAGS` opcode at the entry and exit of the group sets a flags register the matcher
  reads for the rest (back references, `.`, `^`/`$`, `\b` under `iu`), saved in the backtrack frames so that
  backtracking out of the group restores the outer flags. A static `RegExp.multiline` still makes `^` and `$`
  multiline inside `(?-m:...)`.
- Duplicate named groups (11.4) already passed.
- Tests: `RegExpModifiersTest` (gated syntax, each flag added and removed, classes, back references, nesting,
  lookbehind, quantified groups, backtracking, early errors).
- test262 (with 11.3): 41,631 → 41,721 of 42,616 (97.7% → 97.9%); `regexp-modifiers` 69.6% → 100%,
  `RegExp.escape` 0% → 100%.

### RegExp.escape (2026-10-14, plan 11.3)

- New (`VERSION_ECMASCRIPT`): `RegExp.escape(string)` (EncodeForRegExpEscape: syntax characters and `/` with a
  backslash, control escapes, the other punctuators, white space and lone surrogates as `\x`/`\u` escapes, and a
  leading ASCII letter or digit as `\x`); a TypeError for a non-string.
- Tests: `RegExpEscapeTest`.

### Iterator helpers (2026-10-14, plan 11.1)

- New (`VERSION_ECMASCRIPT`): the ES2025 `Iterator` global, an abstract constructor (a subclass constructs, `new
  Iterator()` and `Iterator()` throw), `Iterator.from` (with `%WrapForValidIteratorPrototype%`), and the helpers of
  `Iterator.prototype`: lazy `map`, `filter`, `take`, `drop`, `flatMap` (Iterator Helper objects, with the generator
  states: a helper resumed from its own callback is a TypeError, `return()` closes the underlying iterators) and
  eager `reduce`, `toArray`, `forEach`, `some`, `every`, `find`, with the `constructor` and `@@toStringTag`
  accessors (SetterThatIgnoresPrototypeProperties). Iterators are closed as the spec says (invalid callback or
  limit, a callback that throws, `some`/`every`/`find` stopping early, `take` reaching its limit).
- Changed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.64): the `Iterator` function of JavaScript 1.7 is
  replaced; the prototypes of the built-in iterators (including the Java iterable and map iterators) and of
  generators inherit `%Iterator.prototype%` and its `@@iterator` instead of having their own, so every iterator
  gets the helpers (`Iterator.from(javaList).map(...)` works).
- Built-ins can opt in to a primitive `this` from `call`/`apply` (`ClassDescriptor.Builder.withPrimitiveThis`);
  the iterator built-ins do, the other built-ins still get the wrapper object (M13).
- `ClassDescriptor.populate` fills an intrinsic prototype without defining a global property.
- Tests: `IteratorHelpersTest` (the gated global, the prototype chains, lazy and eager helpers, iterator closing,
  `Iterator.from`, subclassing, reentrancy, the accessors, primitive `this`).
- test262: 41,283 → 41,631 of 42,616 (96.9% → 97.7%); `iterator-helpers` 12.5% → 99.7% (`from/iterable-primitives`
  needs a getter to see a primitive receiver, M13).

### Atomics.waitAsync and host job schedulers (2026-10-13, plan 10.3)

- New (`VERSION_ECMASCRIPT`, like `Atomics`): `Atomics.waitAsync`. The result is `{async: false, value:
  "not-equal" | "timed-out"}` when the wait would not block, otherwise `{async: true, value: promise}`; the promise
  settles with `"ok"` in a job posted by the `Atomics.notify` (from any agent), or `"timed-out"` in a job scheduled
  for the timeout. Notified async waiters count in the result of `notify`.
- New API: `HostJobScheduler` (jobs posted from another thread, jobs after a delay), set with
  `Context.setHostJobScheduler`. A server implements it over its own executor or event loop. `EventLoop` is the
  default implementation: `run(cx)` runs the jobs on the Context's thread until none is posted, expected or
  scheduled (no timer thread; jobs falling due while microtasks run, as with a script polling through promise
  reactions, run between them). Without a scheduler, `waitAsync` throws a TypeError when it would have to wait.
- Embeddings are unaffected: there is no scheduler unless the host sets one.
- The test262 runner and its `$262.agent` agents run an `EventLoop` after the script (async tests).
- Tests: `AtomicsWaitAsyncTest` (same-agent and cross-thread notify, timeouts, a timeout while microtasks poll, a
  host scheduler).
- test262: 41,182 → 41,283 of 42,616 (96.6% → 96.9%); `Atomics.waitAsync` 0% → 100%.

### RegExp v flag (2026-10-13, plan 10.2)

- New (`VERSION_ECMASCRIPT`): the RegExp `v` flag (`unicodeSets`), in literals and for the constructor, with
  `RegExp.prototype.unicodeSets` and `v` in `flags`. Classes take the ES2024 class-set grammar: nested classes,
  intersection `&&`, difference `--`, string disjunctions `\q{a|bc}`, and the `v`-mode syntax restrictions
  (reserved double punctuators, syntax characters to escape). A class is a set expression evaluated per code point;
  under `i` each operand is case folded before the set operations, so a complement differs from `u` mode
  (`/[^\P{Lowercase}]/vi` matches `"A"`). A class with strings matches them longest first, then its code points.
  `u` and `v` together are a SyntaxError.
- Limit: the properties of strings (`\p{RGI_Emoji}`, `Basic_Emoji`, `Emoji_Keycap_Sequence`, ...) are a
  SyntaxError, as in Nashorn: the JDK carries no emoji sequence data and Unicode data comes from the JDK only
  (decision 4.3).
- Fixed (`VERSION_ECMASCRIPT`, `BACKWARD_COMPATIBILITY.md` 1.63): in a lookbehind, every alternative is matched
  backwards, and alternatives starting with a literal are no longer preselected on their first character; with
  `u`, a class in an alternative matches a supplementary character (the alternation no longer preselects on one
  UTF-16 code unit).
- Tests: `RegExpUnicodeSetsTest`.
- test262: 41,080 → 41,182 of 42,616 (96.4% → 96.6%); `regexp-v-flag` 27% → 75% (the rest needs emoji sequence
  data), `built-ins/RegExp/CharacterClassEscapes` passes (the `u` alternation fix).

### Language residuals, Annex B, generators and realms only under VERSION_ECMASCRIPT (2026-10-13, plan G7)

- `BACKWARD_COMPATIBILITY.md` 2.35-2.46 are gated, with the undocumented changes of the same commits. Under
  `VERSION_ES6`, stock Rhino again for: logical assignment writing back, `set: undefined` accessors, compound
  assignment keys, error messages of null bases, strict writes to deleted globals, `with` and
  `Symbol.unscopables`, `instanceof`, arrow and nested cover initializers, `eval(...args)`, ASI after multi-line
  comments, object rest/spread of proxies and numeric pattern keys, `in` in for heads, strict `eval`/`arguments`
  targets, generator method prototypes, `>>>` with BigInt, the compiled `finally` and exception ranges
  (`ClassFileWriter.setKeepLiveExceptionRanges`), `for-in` shadowing, inexact Use Strict Directives,
  `trimLeft`/`trimRight` and the HTML method lengths (a second String descriptor), the RegExp legacy statics
  (enumerable, non-configurable), `compile` on subclasses, `setYear`, HTML close comments, optional element
  accesses and calls, strict generators resumed from sloppy code, `yield` in a `finally` run by `return()`,
  array-likes too long for Java (`IllegalArgumentException`) and the GetPrototypeFromConstructor fallbacks.
- `BACKWARD_COMPATIBILITY.md`: section 2 moves into section 1 (1.17-1.62, formerly 2.1-2.46); the platform section
  is now 2. The entries of 2.40-2.46 are corrected (frozen writes and `delete` in strict generators, same-realm
  prototype fallbacks, optional element calls).
- Tests: `SyntaxResidualsTest`, `AnnexBTest`, `OptionalChainingOperatorTest`, `NativeProxyTest` and
  `ObjectLiteralSyntaxTest` assert both sides; new `LanguageResidualsGateTest`. The compiled `finally` and the
  generator `return()` behaviors differ by mode under `VERSION_ES6`, as in stock Rhino, and are asserted per mode.
- test262: unchanged (41,080/42,616, 96.4%).

### Array, Promise, Set, typed array and RegExp residuals only under VERSION_ECMASCRIPT (2026-10-13, plan G6)

- `BACKWARD_COMPATIBILITY.md` 2.29-2.34 are gated, with the undocumented changes of the same commits. Under
  `VERSION_ES6`, stock Rhino again for: ArraySpeciesCreate, `pop`/`shift`/`splice`/`copyWithin`/`flat`/`flatMap`/
  `reverse` (the stock bodies kept as `legacy*` methods), `slice` with species, `toString`, `push` past 2^53-1 and
  array length truncation; the Promise combinators (`resolve` read lazily, iterator closing, the `then` getter,
  the `" rejected"` status); iterator `return` of the built-ins; IsRegExp in `startsWith`/`endsWith`/`includes`;
  ToPrimitive with `null`; bound function `length`; the immutable `Object.prototype`, `__proto__` getter and
  setter-only descriptors; the Set methods (`legacyUnion` and friends); the Error prototypes, `cause`, Date
  `@@toPrimitive`, MakeTime/TimeClip and `Date.parse("-000000...")`; BigInt conversions of Numbers; the typed array
  constructors, `from`, `with`, `set`, `subarray`, `toReversed`/`toSorted`, `@@species` (absent) and `@@iterator`
  (its own function); the RegExp prototype, constructor, `compile(re, flags)`, `flags` order (`gimsyu`), `source`,
  `toString`, quantifiers, negative `lastIndex`, `lastIndex` writes, RegExpExec, `@@search`, `@@replace` and
  format-control characters in regexp literals.
- Tests: the stock `harmony/typed-array-ctor.js`, `harmony/typedarrays.js` and `es2023/typedArray-with.js` are
  restored, with a gated twin in `BuiltinsResidualsTest`; `BuiltinsResidualsTest` and `RegExpCoreTest` assert both
  sides. The interpreter keeps a stock bug for rest parameters with `apply`/`bind` under `VERSION_ES6`.
- test262: unchanged (41,080/42,616, 96.4%).

### Typed arrays, Reflect, Proxy and built-in residuals only under VERSION_ECMASCRIPT (2026-10-13, plan G5)

- `BACKWARD_COMPATIBILITY.md` 2.23-2.28 are gated, with the undocumented changes of the same commits. Under
  `VERSION_ES6`, stock Rhino again for: typed array keys, descriptors, definitions, deletions and stores (only the
  rare branches check the version: in-bounds element writes stay free of it); `Reflect.defineProperty`,
  `deleteProperty`, `get`, `has`, `set` and `setPrototypeOf` (the stock bodies kept as `legacy*` methods); the proxy
  `get`/`has`/`put`/`delete`/`getOwnPropertyDescriptor`/`setPrototype` and the public 3-argument
  `defineOwnProperty` override (restored), index keys passed to traps as numbers, no lookup ending at a proxy;
  `Object.setPrototypeOf` and `copyWithin` with proxies and undefined; own keys with the integer keys first (the
  public `ScriptableObject.KeyComparator` is stock again; the spec order is a private comparator);
  `String.prototype` methods using the Symbol methods of primitives; Array methods ignoring failed writes; Date
  setters; `__defineGetter__` and friends; `hasOwnProperty`, `propertyIsEnumerable`, `isPrototypeOf` and
  `Object.prototype.toString`; `indexOf`/`lastIndexOf`; JSON revivers and replacers; `Object.hasOwn` (length 1),
  `Object.assign` and `Date.prototype.toJSON`.
- Java API: `AbstractEcmaObjectOperations.ordinarySet(..., Scriptable receiver)` is back (`@Deprecated`, with its
  stock semantics), next to the new `Object` receiver overload.
- Tests: the stock `date.tojson.doctest` and the `NativeProxyTest` message are restored.
- test262: unchanged (41,080/42,616, 96.4%). Perf gate: no regression.

### Iteration, literals, yield and function environments only under VERSION_ECMASCRIPT (2026-10-13, plan G4)

- `BACKWARD_COMPATIBILITY.md` 2.15-2.22 are gated, with the undocumented changes of the same commits. Under
  `VERSION_ES6`: for-of uses the stock iteration (`ScriptRuntime.enumInitInOrder`/`enumNextInOrder` restored: `next`
  read at each step, the result converted to an object) and never closes its iterator; getters and setters accept
  any parameters and are constructors; a rest parameter may have an initializer; duplicate `__proto__`, escaped
  `get`/`set` and the token after a `"use strict"` are accepted as before; any anonymous function stored in a literal
  is named after its key; `yield` keeps its JavaScript 1.7 rules (`yield*` may span lines, a function expression in a
  generator cannot be named `yield`), generator parameters are destructured at the first `next()`, a generator's
  prototype has a `constructor` and `%GeneratorPrototype%` none, `yield*` calls `next()` without an argument for
  undefined, and a generator whose body throws stays resumable; generators the class compiler cannot handle are not
  interpreted instead; function-expression names are ordinary variables and `name = null` stores `this.name`;
  `Object.defineProperty` without `enumerable` on a non-configurable property throws as before (internal [[Set]]
  keeps the existing enumerability); `length` of functions cannot be redefined; `Function.prototype.bind` results
  are constructors as before; `Object`, `WeakRef`, `FinalizationRegistry` and `DataView` ignore NewTarget as before,
  `ArrayBuffer[Symbol.species]` does not exist, the RegExp legacy statics read through any object;
  `new.target` in eval code is a SyntaxError.
- Tests: `LegacyBuiltinsGateTest`; the stock `LambdaPropertyTest` and `es6/NewTargetTest` are restored.
- Performance: the stock for-of reads an array whose iteration is not observable (the original
  `Array.prototype.values` and array iterator `next`) by index, as the array iterator does (own elements, the length
  at each step); without it, the gate measured for-of under `VERSION_ES6` 35-58% slower.
- test262: unchanged (41,080/42,616, 96.4%). Perf gate: no regression (for-of re-measured).

### Parameters, toString, eval and destructuring only under VERSION_ECMASCRIPT (2026-10-13, plan G3)

- `BACKWARD_COMPATIBILITY.md` 2.10-2.14 are gated, with the undocumented changes of the same commits: under
  `VERSION_ES6`, only already-strict code rejects duplicate simple parameters, rest parameters are names,
  `arguments` in a default value needs no activation, destructuring parameters are desugared in hash order; method
  and `Function` constructor source texts, proxy `toString`, built-in names and the internal `[Symbol.getSize]` of
  Map/Set prototypes are those of stock Rhino; eval in parameters and indirect eval behave as before.
- Destructuring under `VERSION_ES6` is stock again: `Parser.destructuringArrayLegacy` keeps index access and the
  partial iterator path of parameters (global `Symbol`, holes skipped, closed with the old ternary, lazy default);
  defaults apply when the target is undefined too; object patterns do not check null, computed keys are evaluated
  first; no names for default functions; `for ({x = 1} of ...)` and member targets with defaults are syntax errors;
  `for (const x = ...;;)` is rejected by the interpreter, as in stock; the array iterator reads own holes only.
- test262: unchanged (41,080/42,616, 96.4%). Perf gate: no regression.

### Lexical declarations and functions only under VERSION_ECMASCRIPT (2026-10-13, plan G2)

- `BACKWARD_COMPATIBILITY.md` 2.1-2.9 are gated: `VERSION_ES6` keeps the stock behavior of `const` in loops
  (registers initialized once, `for (const x of ...)` heads), loop heads without per-iteration bindings, `let x;`,
  assignable block-level consts, `typeof this` ("object") and boxed `call`/`apply` receivers of strict functions, no
  `Function.prototype.caller` (bound functions get their own throwing `caller`), the old
  `Function.prototype.arguments` accessor, `bind` (null `this`, dynamic name, the target's arity as length), and the
  stock arguments object (restored next to the spec one in `Arguments`; destructured parameters keep it mapped).
- The interpreter's per-function check uses the new `JSDescriptor.isLatestEcmaScript()`.
- Fix of the 2.9 example: the old value of a non-configurable index was 7 (still mapped), not 1.
- test262: unchanged (41,080/42,616, 96.4%; it runs under `VERSION_ECMASCRIPT`). Perf gate: no regression.

### New features only under VERSION_ECMASCRIPT (2026-10-13, plan G1)

- Decision: `VERSION_ES6` and the older versions keep the behavior of stock Rhino; the features stock Rhino did not
  have are `VERSION_ECMASCRIPT`-only, as stock Rhino ties its ES6 features to `VERSION_ES6`.
- Before `VERSION_ECMASCRIPT`, these are syntax errors again: classes (with fields, private names and static
  blocks), async functions, arrows, methods and generators, `for await`, spread arguments, `import()`, the RegExp
  `d` flag; `await` is a reserved word again. The globals and properties the fork added do not exist:
  `SharedArrayBuffer`, `Atomics`, `Symbol.asyncIterator`, `RegExp.prototype.hasIndices`, the async iteration
  prototypes. `Context.loadModule` and `evaluateModule` throw unless the version is `VERSION_ECMASCRIPT`.
- Tests: the tests of these features run under `VERSION_ECMASCRIPT`; `LatestFeaturesGateTest` checks both sides.
- test262: unchanged (41,080/42,616, 96.4%). Perf gate: no regression.

### ES2022 residuals; M8 done (2026-10-13, plan 8.6)

- Fix: the computed keys of the static and instance elements of a class are evaluated in source order (a 8.1
  limit): when both kinds have computed keys, each is evaluated into a temporary of the class scope once the heritage
  is, and the literals of members read them (Token#FIELD_KEY kind 5 converts a method key).
- The other ES2022 items need no work: `.at()`, `Object.hasOwn` and the error `cause` pass.
- test262: 41,080/42,616 (96.4%), 3 more tests pass. Perf gate: no regression against 8.5.

### Top-level await (2026-10-13, plan 8.5)

- New: `await` and `for await` at the top level of a module. A module that uses them is compiled as an async
  generator (its body is driven by AsyncFunctionDriver), and module evaluation follows the async-evaluation
  algorithm of ES2022 (InnerModuleEvaluation with async parents and evaluation order, as in Nashorn); a graph
  without top-level await evaluates synchronously, as before.
- API: `ModuleRecord.evaluate` (and `Context.evaluateModule`) runs the promise jobs while an asynchronous module
  graph is pending, then throws its evaluation error, so embedders keep a synchronous contract. `import()` settles
  through the evaluation promise of the module (ContinueDynamicImport), one job after a failed load.
- Fix: an export of a name bound by a destructuring declaration (`export var { x } = o`) is no longer reported as
  undeclared; an escaped `await` (`\u0061wait`) is not the keyword.
- test262: `top-level-await` is no longer an unsupported feature: 41,077/42,616 (96.4%), 260 more tests pass.
  Perf gate: no regression against 8.4.

### RegExp match indices (2026-10-13, plan 8.4)

- New (ES6 and later): the RegExp `d` flag, in literals and for the constructor; `RegExp.prototype.hasIndices`; a
  match of a regexp with `d` has an `indices` array of `[start, end]` pairs (undefined for a capture that did not
  participate) with a `groups` object for the named groups (a duplicate name keeps the pair of the group that
  matched).
- test262: 40,817/42,616 (95.8%), 26 more tests pass. Perf gate: no regression against 8.3.

### Class static blocks (2026-10-13, plan 8.3)

- New: `static { ... }` in a class body, run in order with the static fields, with the class as `this`, `super.x`
  and the private names of the class; its `var`s are local to it.
- Implementation: like a static field, an entry of the statics literal (Token#FIELD_KEY kind 4) whose value is a
  synthetic method with the statements of the block as body, called once the class name is bound.
- Early errors: `return`, `arguments`, `await` (as an identifier or an expression; a function expression named
  `await` stays valid), `super()`.
- test262: 40,791/42,616 (95.7%), 36 more tests pass (every in-scope `class-static-block` test). Perf gate: no regression against 8.2.

### Private names (2026-10-12, plan 8.2)

- New: private fields, methods and accessors, instance and static (`#x`, `#m() {}`, `get #a() {}`), `obj.#x` (also
  in optional chains, calls, compound assignments, `++`, destructuring targets) and `#x in obj`, with their brand
  checks (a TypeError of the accessing code's realm) and early errors (undeclared or duplicate names,
  `#constructor`, `delete this.#x`, `super.#x`), also in direct eval code.
- Implementation: each private identifier a class declares is a const binding `#x` of the class scope, initialized
  with a new PrivateName each time the class is evaluated; `obj.#x` is an element access with that key, which
  ScriptRuntime hands to PrivateName (PrivateGet/PrivateSet/`in`). Private elements live in a lazily allocated
  identity map of the ScriptableObject (a weak side table for other Scriptables), invisible to reflection, Java
  interop and Proxy. Private methods and accessors are entries of the member literals keyed by a FieldKey
  (Token#FIELD_KEY kind 2), added to each instance before its fields, or to the constructor.
- `eval` inside a class sees its private names (checked against the scope chain at compile time); `arguments` in
  eval code in a field initializer is now a SyntaxError (a 8.1 limit), using a new JSDescriptor flag.
- Gated by `VERSION_ECMASCRIPT`: ZWNJ and ZWJ in identifiers are no longer stripped (BACKWARD_COMPATIBILITY.md
  1.16).
- test262: `class-fields-private` is no longer an unsupported feature: 40,755/42,616 (95.6%), 3,911 more tests
  pass; no new failure. Perf gate: no regression against 8.1.

### Public class fields (2026-10-12, plan 8.1)

- New: public instance and static class fields, with computed keys, initializers (`this` is the instance or the
  constructor, `super.x` works, an anonymous function is named after its key) and ASI between fields.
- Implementation: a field is an entry of the object literal of the members of its class (the prototype's, or the
  statics') whose key is a ClassFieldKey (Token#FIELD_KEY) and whose value is its initializer, a synthetic method; the
  literal keeps such entries aside, and ClassDefinition records them on the constructor. A base class defines its
  instance fields when the instance is created, a derived class when super() returns; static fields are defined once
  the class name is bound (Token#CLASS_STATIC), and an anonymous class is named first.
- Early errors: `arguments` in an initializer, a field named `constructor`, a static field named `prototype`.
- Known limits: computed keys of static and instance elements are evaluated per literal (statics after) rather than
  in source order; `arguments` inside a direct eval in an initializer is not a SyntaxError.
- test262: `class-fields-public` is no longer an unsupported feature: 36,844/42,616 (86.5%), 771 more tests pass;
  the newly failing class tests need private names (8.2) or are the limits above. Perf gate: no regression against M7.

### Prototypes from another realm's newTarget; M7 done (2026-10-12, plan 7.x)

- All versions: GetPrototypeFromConstructor falls back to the intrinsic of newTarget's realm for the native errors
  (each constructor now passes its own type; before, the realm's Error.prototype), `WeakRef`,
  `FinalizationRegistry` and ordinary objects; see BACKWARD_COMPATIBILITY.md 2.46.
- The other ES2021 items need no work: logical assignment, `replaceAll`, `Promise.any`/`AggregateError`, numeric
  separators pass but for tests that need class fields (M8).
- test262: 36,073/42,616 (84.6%), 11 more tests pass. Perf gate: no regression against M6.

### Dynamic import and import.meta; M6 done (2026-10-12, plan 6.x)

- New: `import(specifier [, options])` in scripts and modules (IR: Token#IMPORT_CALL): the specifier is converted at
  once, and a promise job loads (through the module loaders), links and evaluates the module, then settles with its
  namespace; a module that does not parse rejects with a SyntaxError. The referrer is the script or module the call
  is in (for eval code, the one that contains the eval). Import attributes are validated but not supported (M11).
- New: `import.meta` in modules, an ordinary object with a null prototype whose `url` is the module's origin, or its
  name (as in Nashorn); a SyntaxError in scripts.
- Fixes: a module that fails to load is not kept in the realm's registry; promise jobs do not run while a module
  graph is being loaded (`Context.loadModule`, `import()`); `PathModuleLoader` only loads regular files.
- All versions: an array-like longer than 2^31 - 1 is a RangeError (before, a Java IllegalArgumentException); see
  BACKWARD_COMPATIBILITY.md 2.45.
- The other ES2020 items need no work: `globalThis`, optional chaining, nullish coalescing, BigInt, `matchAll`,
  `allSettled`, for-in order, `export * as ns` pass but for later features (Iterator helpers, `waitAsync`, private
  names) and the primitive `this` residual.
- test262: `dynamic-import` is no longer an unsupported feature, its directories run, and every test gets a
  `PathModuleLoader` rooted at its directory (import() from a script): 36,062/42,616 (84.6%), 559 more tests pass.
  The newly failing tests need `import.defer`, source phase imports or import attributes. Perf gate: no regression against M5.

### M5 (ES2019) needs no work (2026-10-12, plan 5.1)

- Every ES2019 feature passes its in-scope tests (`flat`/`flatMap`, `trimStart`/`trimEnd`, `Symbol.prototype.description`,
  `Object.fromEntries`, well-formed `JSON.stringify`, stable sort, optional catch binding, JSON superset). The
  remaining failures need private methods (M8), or a primitive `this` that reaches a callback or an accessor as a
  wrapper object, a residual recorded in the plan.

### ES2018 residuals; M4 done (2026-10-12, plans 4.2-4.4)

- 4.2 (object rest/spread) and 4.4 (`Promise.prototype.finally`, template literal revision) needed no work: every
  in-scope test passes but those needing private names (M8).
- 4.3 (RegExp ES2018): dotAll, named groups and lookbehind pass. Unicode property escapes keep the JDK's data
  (decision 4.3): `Script_Extensions` and the binary properties the JDK does not carry are not supported, and the
  generated General_Category and Script tests follow a newer Unicode version than the JDK's.
- All versions: the getters of the RegExp flags and `source` answer for the RegExp.prototype of their own realm only;
  see BACKWARD_COMPATIBILITY.md 2.44.
- test262: 35,503/42,616 (83.3%), 7 more tests pass. Perf gate: no regression against 4.1 (the RegExp benchmarks re-measured
  on an idle machine).

### Async iteration (2026-10-12, plan 4.1)

- New: async generators (`async function*`, async generator methods), `yield*` in them, `for await`,
  `Symbol.asyncIterator`, `%AsyncGeneratorFunction%`, `%AsyncGeneratorPrototype%`, `%AsyncIteratorPrototype%` and
  `%AsyncFromSyncIteratorPrototype%`.
- Implementation: an async generator body is a generator (decision 3.1) that yields its awaits as `AwaitRequest`s,
  its `yield*` as a `DelegateRequest`, and the steps of its `for await` loops (next, close) as `AsyncIteration`
  requests (IR: Token#AWAIT and its kinds). `NativeAsyncGenerator` queues next/return/throw requests and drives the
  body, awaiting as the specification does (`return x` awaits `x`; a yielded promise is awaited before it is
  produced; a `return()` at a yield awaits its value). An async function runs the `for await` requests the same way.
- `VERSION_ECMASCRIPT`: `for (async of ...)` is a SyntaxError; see BACKWARD_COMPATIBILITY.md 1.15.
- All versions: a `finally` block run by a generator's `return()` can yield (before, a TypeError in interpreted
  mode), and the return value is kept when it completes; in compiled mode, a `catch` around a `try`/`finally` whose
  `finally` yielded catches what the `finally` rethrows (the exception information of a generator's nested `try`
  was not popped). See BACKWARD_COMPATIBILITY.md 2.43.
- Known issue: in a compiled generator, a labeled `continue` out of a nested for-of loop whose loops both declare
  `const` bindings fails (NullPointerException).
- test262: `async-iteration` is no longer an unsupported feature, and its directories run: 35,496/42,616 (83.3%),
  3,949 more tests pass. The newly failing tests need private methods (M8) or explicit resource management
  (`Symbol.asyncDispose`), or are the 2 noted above. Perf gate: no regression against 3.4 (re-measured on an idle machine;
  compiled typedarray +11%, within tolerance).

### Atomics.wait and notify, test262 agents (2026-10-12, plan 3.4)

- New: `Atomics.wait` and `Atomics.notify`. The waiter lists of a SharedArrayBuffer belong to its storage and are
  used under its lock, so a wait cannot miss a notify between reading the value and suspending. Every agent can
  block, the main thread included. Not yet: `Atomics.waitAsync` (ES2024, 10.3). The test262 tests flagged `CanBlockIsFalse`
  are written for hosts whose main agent cannot block, and are skipped.
- New API: `NativeSharedArrayBuffer.share(scope, buffer)` returns a SharedArrayBuffer of another realm (another
  context, possibly on another thread) over the same memory.
- test262 harness: `$262.agent` (start, broadcast, getReport, sleep, monotonicNow; receiveBroadcast, report,
  leaving in an agent). An agent is a daemon thread with a context and a realm of its own; the agents of a test are
  interrupted when it ends. `$262` is installed before the harness files, which use it (atomicsHelper.js).
- test262: 31,547/42,616 (74.0%), 80 more tests pass. Perf gate: no regression against 3.3 (properties and deltablue re-measured on
  an idle machine).

### SharedArrayBuffer and Atomics (2026-10-12, plan 3.3)

- New: `SharedArrayBuffer` (growable with `maxByteLength`, `grow`, `slice`, `@@species`), and the `Atomics` object:
  `add`, `and`, `compareExchange`, `exchange`, `isLockFree`, `load`, `notify`, `or`, `pause`, `store`, `sub`,
  `xor` over integer and BigInt typed arrays, shared or not. Not yet: `Atomics.wait`, `Atomics.waitAsync` and
  the `$262.agent` harness (3.4); `notify` wakes nobody until then.
- A SharedArrayBuffer is an ArrayBuffer over a storage record (the bytes, allocated up to the maximum length of a
  growable buffer, and the current length), so typed arrays and DataView work on it unchanged. An atomic
  operation holds the lock of its storage, then revalidates the access (RevalidateAtomicAccess), since converting
  the arguments may have detached or shrunk the buffer. `ArrayBuffer.prototype` methods reject a
  SharedArrayBuffer.
- All versions: a strict generator or async function body runs in strict mode when sloppy code resumes it (before,
  a direct `eval` in it was sloppy); see BACKWARD_COMPATIBILITY.md 2.42.
- test262: `SharedArrayBuffer` and `Atomics` are no longer unsupported features, and the `built-ins/AsyncFunction`,
  `async-function` and `await` directories, which 3.1a had left skipped, run: 31,469/42,616 (73.8%), 617 more
  tests pass. The 93 newly failing tests need `$262.agent` or `Atomics.wait`/`waitAsync` (3.4), immutable
  ArrayBuffers, or async iteration (M4). Perf gate: no regression against 3.1b.

### Async functions: early errors; optional chains (2026-10-12, plan 3.1b)

- Early errors: `label: async function f() {}`, and an `await` expression in the parameters of an arrow function
  nested in an async function.
- All versions: `a?.b[c]` short-circuits the element access when `a` is null or undefined (before: a TypeError,
  and `c` was evaluated), and `a?.b[c]()` is undefined (before: a TypeError; `c` is still evaluated there);
  see BACKWARD_COMPATIBILITY.md 2.41.
- 3.2 needs no work: `Object.values`/`entries`/`getOwnPropertyDescriptors`, `padStart`/`padEnd` and trailing
  commas pass every in-scope test.
- test262: 30,852/42,616 (72.4%), 3 more tests pass. Perf gate: no regression against 3.1a (properties and regexptest re-measured
  on an idle machine).

### Async functions (2026-10-12, plan 3.1a)

- New: `async function` declarations and expressions, async arrow functions, async methods (object literals and
  classes), `await`, and `%AsyncFunction%` (the constructor reached from an async function). Not yet: async
  generators and `for await` (M4), top-level `await` (M8).
- Implementation (decision 3.1): an async body is compiled as a generator in both backends, and `await` is a
  yield. `AsyncFunctionDriver` runs the body up to its first `await` before the call returns. It then resumes the
  body from the reactions to each awaited promise (Await without a result capability, on the `Context` microtask
  queue), and settles the promise that the call returned. Parameter initialization runs in the body, so an error
  there rejects the promise.
- `await` is an identifier outside async functions and modules (before, a reserved word in ES6 mode); see
  BACKWARD_COMPATIBILITY.md 2.40.
- Compiled mode: generator arrow functions (async arrows) get the arrow activation (no own `arguments`) and the
  `new.target` of their closure.
- test262: `async-functions` is no longer an unsupported feature: 30,849/42,616 (72.4%), 357 more tests pass. The 24
  async private-method tests it unskips need private methods (M8). Perf gate: against 1.12c, no regression (compiled `instanceof` +7%, within
  tolerance); against the baseline, compiled `instanceof` is at +15%, the drift of earlier milestones (+10-13%).

### ES modules: `super` assignment to a namespace (2026-10-12, plan 1.12c)

- `super.x = v` in a method whose `this` is a module namespace reads the binding (a ReferenceError before its
  initialization) and then fails with a TypeError, as OrdinarySetWithOwnDescriptor specifies (before, always a
  TypeError).
- test262: 30,493/42,616 (71.6%), 1 more test passes. Perf gate: no regression.

### ES modules: early errors (2026-10-11, plan 1.12b)

- Module code: HTML-like comments are not comments, top-level function declarations are lexical (a duplicate
  or a `var` of the same name is a SyntaxError), and `export d\u0065fault` is a SyntaxError.
- test262: 30,492/42,616 (71.6%), 8 more tests pass. Perf gate: no regression (the flagged metrics re-measured on an idle machine).

### ES modules (2026-10-11, plan 1.12a)

- New: ES2015 modules. `import` and `export` in their ES2015-ES2022 forms (named, default, namespace,
  `export * from`, `export * as ns from`, string export names), live bindings, cycles, module scope, namespace
  objects, link before evaluation, a module evaluated once per realm. Not yet: dynamic `import()` and
  `import.meta` (M6), top-level `await` (M8), import attributes and JSON modules (M11).
- New API, a port of Nashorn's `api.modules`: package `org.monflabs.mozilla.javascript.modules` with
  `ModuleLoader` (a chain, first answer wins), `Module` (`source`, `values`, `referrer`), `PathModuleLoader`,
  `ResourceModuleLoader` and `JavaModuleLoader`. The chain is set with `ContextFactory.setModuleLoaders` and can
  be overridden with `Context.setModuleLoaders`; with no loader, a specifier is a file path relative to the
  importing module. `Context.evaluateModule` returns the namespace object; `Context.loadModule` returns a
  `ModuleRecord` (`link`, `evaluate`, `getNamespace`).
- Implementation: a module is parsed with the module goal and rewritten into a strict generator function whose
  scope resolves the imports; no change to the backends.
- test262: the `module` tests run (once each: modules are strict); `top-level-await`, `dynamic-import`,
  `import-attributes` and `json-modules` are unsupported features until their milestones.
- test262: 30,484/42,616 (71.5%); 340 module tests in scope, 336 pass. Perf gate: no regression (compiled
  regexp, strbuild and splay re-measured).

### `__proto__` in object literals, global vars (2026-10-11, plan 1.11b)

- `VERSION_ECMASCRIPT`: only `__proto__: value` sets the prototype of an object literal (B.3.1); a computed
  `["__proto__"]`, a shorthand `{ __proto__ }` and a method define an own property (before, they set the
  prototype).
- `VERSION_ECMASCRIPT`: a global `var` creates a binding unless the global object (or a shared global it inherits
  from) has the property: `var __proto__` and `var toString` shadow the properties of Object.prototype
  (CreateGlobalVarBinding).
- From `VERSION_ES6`: `RegExp.prototype.compile` throws a TypeError of its own realm for an instance of another
  realm.
- test262: 30,156/42,616 (70.8%), 4 more tests pass. Perf gate: no regression (strbuild re-measured).

### Annex B: built-ins, RegExp, comments, calls as targets (2026-10-11, plan 1.11a)

- All versions: `String.prototype.trimLeft`/`trimRight` are the same functions as `trimStart`/`trimEnd`;
  `anchor`, `fontcolor`, `fontsize` and `link` have length 1; `Date.prototype.setYear` applies the two-digit rule
  to ToIntegerOrInfinity(year) (`setYear(-0.5)` is 1900).
- All versions: the legacy static accessors of `RegExp` (`input`, `$_`, `lastMatch`, `$1`–`$9`, ...) are
  non-enumerable and configurable; from `VERSION_ES6`, their receiver must be the `RegExp` of their own realm.
  `RegExp.prototype.compile` throws a TypeError for an instance of a subclass and for a RegExp pattern with
  flags.
- `VERSION_ECMASCRIPT`, RegExp patterns without `u` (B.1.2): `\x` and `\u` need all their hex digits (`/\xa/`
  matches `"xa"`), `\c` followed by a digit or `_` in a class is a control character, a legacy octal escape has
  three digits at most (`/\0022/` is `\x02` then `2`).
- All versions: `-->` after a block comment at the start of a line is an HTML-like comment.
- `VERSION_ECMASCRIPT`: a block function is not hoisted (B.3.3) when a destructured catch parameter binds its
  name; `f() = v` (and `f()++`, `f() += v`, `for (f() in o)`) calls `f` before throwing the ReferenceError;
  `for (var a = 0 in o)` is a SyntaxError in strict code and with a pattern.
- test262: 30,152/42,616 (70.8%), 76 more tests pass. Perf gate: no regression (RegExp and properties benchmarks re-measured).

### Cover initializers, `for-in` shadowing, directives (2026-10-11, plan 1.10g)

- All versions from `VERSION_ES6`: a CoverInitializedName nested in an array or object literal that becomes an
  assignment pattern is accepted (`[{ x = 1 }] = [{}]`, `({ a: { x = 1 } } = o)`; before, a SyntaxError).
- `VERSION_ECMASCRIPT`: a literal containing a CoverInitializedName that is not used as a pattern is a
  SyntaxError (`({ x = 1 }).y`, `[{ x = 1 }] + 1`; before, accepted).
- All versions: `for-in` skips a property of a prototype that is shadowed by a non-enumerable property of an
  object already enumerated; a directive containing an escape or a line continuation (`'use str\<LF>ict'`) is
  not a Use Strict Directive.
- test262: 30,076/42,616 (70.6%), 10 more tests pass. Perf gate: no regression (v8-regexp re-measured).

### Parameters, generators, `finally` in compiled code (2026-10-11, plan 1.10f)

- `VERSION_ECMASCRIPT`: early errors for `let`/`const` redeclaring a parameter, `yield` in the parameters of a
  generator or in a non-generator function nested in a generator (strict code; compiled mode failed with an
  internal error), `new.target` in an arrow function outside any function.
- All versions: generator methods of object literals have a `prototype` (inheriting %GeneratorPrototype%);
  `>>>` converts both operands before throwing for a BigInt.
- Compiled mode, all versions: a `finally` block inlined for a `return` in a `try` with a `catch` is no longer
  covered by the `finally` handler (an exception thrown by it ran the `finally` block a second time); the class
  file writer keeps the live part of an exception range that starts in dead code (a `try` ending with an
  unreachable `return` lost the `finally` handler of its `catch` block).
- test262: 30,066/42,616 (70.6%), 10 more tests pass. Perf gate: no regression (v8-earley-boyer compiled +11%, within tolerance; v8-crypto compiled -10%).

### Early errors (2026-10-10, plan 1.10e)

- `VERSION_ECMASCRIPT`: the static semantics early errors are reported at compile time (before, most of them were
  accepted, and some failed at run time):
  - AssignmentTargetType: `f() = 1` in strict code, `f() &&= 1`, `({}) = 1`, `a?.b = 1`, `` f()`` = 1 ``,
    `() => {} = 1`, and the same targets for `++`/`--` and as `for-in`/`for-of` heads;
  - strict code: `delete x`, `eval++`/`arguments--`, legacy octal (`"\1"`) and `\8`, `\9` escapes in string
    literals, including a string of the directive prologue before `"use strict"`;
  - escaped keywords (`tru\u0065`, `n\u0065w.target`, `new.t\u0061rget`, `o\u0066` in `for-of`);
  - numeric literals: `3in []` (a literal followed by an identifier), `08n`/`00n`, `08_0`;
  - `const x;` without an initializer, `l: const x = 1`, `l: let x`, `l: function* g() {}`, `l: function f() {}` in
    strict code, `if (a) let [x] = y`, `with (o) function f() {}`, `if (a) function* g() {}`, `if (a) l: function
    f() {}`;
  - `catch (e) { let e; }` and `catch (e) { function e() {} }`;
  - `continue l` where `l` labels a block (before, it continued the inner loop);
  - `a?.b`` ` `` (a tagged template in an optional chain);
  - the right-hand side of `for-of` is an AssignmentExpression (`for (x of a, b)`).
- `VERSION_ECMASCRIPT`: `eval?.(x)` and `` eval`x` `` are indirect calls of eval.
- test262: 30,056/42,616 (70.5%), 111 more tests pass.

### Global declarations, supplementary identifiers (2026-10-10, plan 1.10d)

- `VERSION_ECMASCRIPT`: GlobalDeclarationInstantiation of scripts: the global let/const/class are checked
  (CanDeclare…, a name already declared or a non-configurable global is a SyntaxError) and the functions and vars
  (CanDeclareGlobalFunction, CanDeclareGlobalVar: a TypeError on a non-extensible global object or a
  non-configurable, non-writable property) before any binding is created; a global function replaces a
  configurable property with a writable, enumerable, non-configurable one (CreateGlobalFunctionBinding); `var NaN`,
  `var undefined` and `var Infinity` are allowed (before, a "redeclaration of const" TypeError).
- All versions: identifiers may contain supplementary characters (U+10000 and above, e.g. U+13000); the tokenizer
  took them for the BMP character with the same low 16 bits (U+13000 was read as the ideographic space U+3000).
- test262: 29,945/42,616 (70.3%), 22 more tests pass.

### Language residuals: arrow covers, eval spread, instanceof, rest, `let` (2026-10-10, plan 1.10b–c)

All versions unless stated (`BACKWARD_COMPATIBILITY.md` 1.9 and 2.36):

- An object literal with a CoverInitializedName in parentheses (`({ x = 1 }) => x`) is accepted when an arrow
  follows (before, a SyntaxError); without the arrow, it stays a SyntaxError.
- A multi-line comment that contains a line terminator counts as one for automatic semicolon insertion.
- `eval(...args)` is a direct eval (both backends; before, an indirect call).
- From `VERSION_ES6`: `instanceof` follows InstanceofOperator: `Symbol.hasInstance` is called for any left
  operand (a primitive included), a non-callable `Symbol.hasInstance` or a right operand that is neither callable
  nor has one is a TypeError (`1 instanceof Math`); Function.prototype[@@hasInstance] returns false for a
  primitive without reading `prototype`.
- Object rest and spread with a proxy source use CopyDataProperties ([[GetOwnPropertyDescriptor]] for each key
  that is not excluded); numeric keys of a rest pattern (`{ 0: a, ...r }`) are excluded; a symbol computed key is
  excluded in interpreted mode too.
- `in` is allowed inside brackets and braces of a `for` head (`for ([x = "a" in o] of …)`).
- From `VERSION_ES6`: destructuring assignment to a `let`/`const` binding in its temporal dead zone throws a
  ReferenceError (with `VERSION_ECMASCRIPT`, which has the TDZ).
- `VERSION_ECMASCRIPT`: a pattern in a `for-in` head destructures the key (`for ([a] in o)` takes the first
  character); JavaScript 1.7 read `[key, value]` from it, which `VERSION_ES6` keeps.
- In strict code, `eval` and `arguments` as targets of a destructuring assignment are an early SyntaxError.
- `VERSION_ECMASCRIPT`: `let` is an identifier in sloppy code where it does not start a declaration (`var let`,
  `let = 1`, `{ let }`, `for (let in o)`, `if (a) let ⏎ x` — a line terminator after `let` in a single-statement
  position ends the expression statement `let`); `l\u0065t` is always an identifier. `let [` and `let` followed by
  an identifier or `{` still declare.
- test262: 66 more files pass; 29,923 of 42,616 in-scope files (70.2%).

### Language residuals: completion values, assignments, `with` (2026-10-10, plan 1.10a)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 1.8 and 2.35) unless stated:

- `VERSION_ECMASCRIPT`: completion values (the result of `eval` and of scripts) follow the ES2015 reform: `if`,
  loops, `switch`, `try` and `with` complete with `undefined` when their body produces no value
  (`eval("1; if (true) {}")` is `undefined`), a `catch` block starts from `undefined`, and a `finally` block that
  completes normally does not change the value (`eval("6; try { 7; } finally { 8; }")` is 7).
- Logical assignment (`&&=`, `||=`, `??=`) evaluates its target once and does not assign when it short-circuits
  (before, it always wrote back, which threw on a read-only property); all versions.
- A compound assignment or `++`/`--` on an element converts an object key with ToPropertyKey once, and the
  TypeError of a `null`/`undefined` base comes before the key is converted (its message no longer calls the key's
  `toString`).
- An accessor defined with `set: undefined` has no setter: a strict assignment throws a TypeError (before, the
  assignment was silently ignored); all versions.
- In strict code, assigning a global variable that was deleted after its reference was resolved is a
  ReferenceError (Object Environment Record SetMutableBinding).
- `with` honors `Symbol.unscopables` (HasBinding: HasProperty, then the unscopables of the object) and
  GetBindingValue checks the binding again.
- test262: 171 more files pass; 29,857 of 42,616 in-scope files (70.1%).

### RegExp, ES2015 core (2026-10-10, plan 1.9a)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 1.7 and 2.34) unless stated:

- `RegExp.prototype` is an ordinary object: `Object.prototype.toString` gives `[object Object]`, `exec`/`test`
  throw on it, and the flag getters return `undefined` (`source` gives `"(?:)"`) for it and throw a TypeError for
  any other non-RegExp.
- `get flags` reads `hasIndices`, `global`, `ignoreCase`, `multiline`, `dotAll`, `unicode`, `unicodeSets` and
  `sticky` in this order (a missing property is false); `toString` is generic (`source` and `flags`).
- The constructor follows 22.2.4.1: IsRegExp (`Symbol.match`), `RegExp(re)` returns `re` only when
  `re.constructor` is `RegExp`, a regexp-like object gives its `source` and `flags`, and the prototype is taken
  from `new.target` before the pattern is converted.
- `source` escapes line terminators and gives `"(?:)"` for an empty pattern (EscapeRegExpPattern), so it reads
  back as the same literal.
- Patterns: a quantifier bound may exceed 65535 (larger bounds behave as unbounded); a braced quantifier with
  nothing to repeat (`x{1}{1,}`) is a SyntaxError.
- `exec`/`test` treat a negative `lastIndex` as 0 (ToLength). RegExpExec throws a TypeError when a custom `exec`
  returns neither an object nor null; `@@search` compares `lastIndex` with SameValue and writes it with
  Set(…, true); `@@replace` takes `global` from the `flags` property.
- All versions: format-control characters (U+00AD, U+200B, …) belong to a regexp literal instead of being
  stripped.
- `VERSION_ECMASCRIPT`: `\p`/`\P` without the `u` flag are identity escapes (Annex B.1.2); before, Rhino read
  them as property escapes.
- test262: 58 more files pass; 29,686 of 42,616 in-scope files (69.7%).

### Built-ins residuals: typed arrays (2026-10-10, plan 1.8c, part 9)

All versions unless stated (`BACKWARD_COMPATIBILITY.md` 1.6 and 2.33):

- `VERSION_ECMASCRIPT`: typed arrays store their elements little endian (`FEATURE_LITTLE_ENDIAN` defaults to
  true), as test262 and the web expect.
- The constructors apply ToIndex to a primitive argument (a negative or infinite length is a RangeError, a symbol a
  TypeError; before, ToInt32 or an Error); BigInt typed arrays, `DataView.prototype.setBigInt64`/`setBigUint64`
  and `BigInt.asIntN` use ToBigInt (a Number is a TypeError).
- `%TypedArray%.from` iterates any source with a `Symbol.iterator` method (arrays included, so the values are
  read before they are converted and holes become `undefined`); a `null` iterator method is ignored, also in the
  constructors. `%TypedArray%[Symbol.species]` exists; `%TypedArray%.prototype.toString` is
  `Array.prototype.toString` and `[Symbol.iterator]` is `values`.
- `set` converts a primitive source with ToObject; `subarray` and `with` use ToIntegerOrInfinity (Infinity and
  -0.5 work); `with` converts the value before checking the index against the current length; `toReversed`,
  `toSorted` and `with` throw on a detached or out-of-bounds array; `toLocaleString` reads the elements with Get.
- An array iterator that is done stays done, even when its typed array then goes out of bounds.
- A strict assignment through a typed array in the prototype chain throws when the receiver cannot be written.
- The getters of symbol-keyed built-in accessors are named `get [Symbol.toStringTag]` (before, `get
  Symbol(Symbol.toStringTag)`); ToIntegerOrInfinity gives +0 for values in (-1, 0).
- test262: 36 more files pass; 29,628 of 42,616 in-scope files (69.5%).

### Built-ins residuals: Set methods, Date, BigInt, Error (2026-10-10, plan 1.8c, part 8)

All versions unless stated (`BACKWARD_COMPATIBILITY.md` 2.32):

- The Set methods (`union`, `intersection`, `difference`, `symmetricDifference`, `isSubsetOf`, `isSupersetOf`,
  `isDisjointFrom`) follow the spec: GetSetRecord reads and converts `size` (a negative size is a RangeError)
  before reading `has` and `keys`; the iterator returned by `keys()` is used through its `next` method (not
  `Symbol.iterator`) and closed when `isSupersetOf`/`isDisjointFrom` return early; `symmetricDifference` does not
  call `has`; `isSupersetOf` returns false without iterating when the argument is larger.
- Date: TimeClip gives +0 for -0 (`new Date(-0.5)`), MakeTime adds its products in the spec's order, the year
  `-000000` is rejected by the ISO format; from `VERSION_ES6`, `Date.prototype[Symbol.toPrimitive]` is read-only
  and throws for a primitive receiver.
- `BigInt.asIntN`/`asUintN` throw a TypeError for a Number (ToBigInt).
- From `VERSION_ES6`: the options of the Error constructors may be any object (a proxy included), and `cause` is
  read with HasProperty then Get; the prototypes of TypeError, RangeError, … are ordinary objects
  (`Object.prototype.toString` gives `[object Object]`).
- test262: 32 more files pass; 29,589 of 42,616 in-scope files (69.4%).

### Built-ins residuals: Object, array length (2026-10-10, plan 1.8c, part 7)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.31) unless stated:

- ArraySetLength deletes the elements from the end and stops at a non-configurable one: the length stays above
  it and the definition fails (`Object.defineProperty` throws, a strict assignment throws). An array index at or
  above a read-only `length` cannot be defined, and `length` grows only once the element is defined.
- `Object.prototype` is an immutable prototype exotic object: changing its prototype throws (`Object.setPrototypeOf`,
  `__proto__`) or returns false (`Reflect.setPrototypeOf`).
- The index properties of a String object are read-only: a strict assignment throws, and `Object.assign` onto a
  string throws a TypeError (it writes with [[Set]]).
- The `__proto__` getter throws on `undefined`/`null`; an accessor defined with only a setter reports `get:
  undefined` in its descriptor.
- All versions: `Object.freeze`/`seal` of a proxy call its `defineProperty` trap with the partial descriptors of
  SetIntegrityLevel and throw when it refuses; `Object.keys`/`values`/`entries` of a proxy call
  `getOwnPropertyDescriptor` then `get` for each key; `Object.assign` from a proxy source copies index keys as
  indexes.
- test262: 39 more files pass; 29,557 of 42,616 in-scope files (69.4%).

### Built-ins residuals: Promise, String, conversions (2026-10-10, plan 1.8c, part 6)

All versions unless stated (`BACKWARD_COMPATIBILITY.md` 2.30):

- `Promise.all`/`allSettled`/`any`/`race` get `C.resolve` (GetPromiseResolve) before the iterator, and a TypeError
  when it is not callable rejects the promise; when the iteration fails, the error of the iterator's `return`
  method is ignored (IteratorClose with a throw completion). `allSettled` reports `"rejected"` (before,
  `" rejected"`). An abrupt Get of `then` in a promise resolution rejects the promise instead of throwing.
- Iterators used by the built-ins (`IteratorLikeIterable`) read their `return` method when they are closed, not
  when the iteration starts.
- From `VERSION_ES6`: `startsWith`, `endsWith` and `includes` use IsRegExp (`Symbol.match`) before converting the
  argument; a `valueOf`/`toString` that returns `null` gives `null` to ToPrimitive (before, the other method was
  tried).
- The TypeError of a non-callable `Symbol.match`/`replace`/`search`/`split`/`matchAll` method no longer converts
  the argument to a string; `Function.prototype.toString` of a function no longer calls its `valueOf`.
- Interpreted mode: a rest parameter receives the bound arguments of a call through `apply` or a bound function
  (before, `f.bind(null, 7)(0, 1)` gave `[0, 1, 1]` to `...args`).
- From `VERSION_ES6`: the `length` of a bound function comes from the target's own `length` property (Infinity, or
  above 2^31−1, is kept); ToIntegerOrInfinity maps NaN and -0 to +0 (`TypedArray.prototype.subarray`).
- Constructing through a revoked proxy whose `prototype` is not an object throws a TypeError (GetFunctionRealm).
- test262: 44 more files pass; 29,518 of 42,616 in-scope files (69.3%).

### Built-ins residuals: Array methods (2026-10-10, plan 1.8c, part 5)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.29) unless stated:

- ArraySpeciesCreate uses IsArray (a proxy of an array gets its species, a revoked proxy throws) and passes the
  length of the result to the species constructor (`slice`, `splice`).
- `Array.prototype.toString` calls the `join` method of the object, or Object.prototype.toString when it is not
  callable; `Object.prototype.toString` gives `Object` (or `Function`) for a proxy that is not an array.
- `push` throws a TypeError when the new length would exceed 2^53−1; assigning `length` converts the value before
  checking that it is writable (a conversion that freezes the length makes a strict assignment throw).
- All versions: `flat`/`flatMap` follow FlattenIntoArray (HasProperty then Get, no final `length` write) and
  `flatMap` reads the length before checking the callback; `reverse` and the elements copied by `splice` use
  HasProperty then Get; `splice()` without arguments reads and writes `length`; `splice` no longer throws a
  RangeError for a delete count above 2^31−1 when a species constructor creates the result; `copyWithin` takes the
  generic path when the conversion of its arguments changed the array; `pop` on a hole reads the prototype.
- All versions: the Array.prototype iteration methods (`every`, `forEach`, `map`, `reduce`, …) skip the indexes of a typed array
  that are out of bounds after its buffer shrank; `Reflect.has` converts the key with ToPropertyKey (`"0"` finds
  index 0).
- Not yet: the dense fast paths of `push`/`unshift` ignore index setters of `Array.prototype`.
- test262: 42 more files pass; 29,474 of 42,616 in-scope files (69.2%).

### Built-ins residuals: JSON, Object.hasOwn, Object.assign (2026-10-10, plan 1.8c, part 4)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.28) unless stated:

- `JSON.parse` revivers follow InternalizeJSONProperty: IsArray (a proxy of an array is walked by its `length`),
  EnumerableOwnProperties for objects (the `ownKeys` and `getOwnPropertyDescriptor` traps of a proxy), string keys
  (`"0"`, not `0`), and the revived value is written with CreateDataProperty (a read-only but configurable property
  is replaced; a refused definition is ignored) and removed with [[Delete]].
- `JSON.stringify` passes string keys to the replacer function and `undefined` for a property deleted during the
  serialization. All versions: a proxy of an array is serialized, and accepted as a replacer, as an array (IsArray,
  LengthOfArrayLike, Get); a proxy object is serialized with its enumerable own keys.
- `Object.hasOwn` converts the object before the key, consults a proxy's `getOwnPropertyDescriptor` trap, and has
  length 2; `Object.assign` writes with Set(…, true) (a TypeError for a read-only target property) and reads the keys
  of a proxy source through its traps.
- All versions: `Date.prototype.toJSON` returns the result of `toISOString` as is.
- Not yet: the reviver `context` argument (JSON source access, plan 12.6), `toJSON` of a BigInt called with the
  primitive as `this`.
- test262: 27 more files pass; 29,432 of 42,616 in-scope files (69.1%).

### Built-ins residuals: Date setters, Object.prototype methods (2026-10-10, plan 1.8c, part 3)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.27) unless stated:

- All versions: the Date setters (`setDate`, `setHours`, …, not `setFullYear`) read the date value before converting
  their arguments, and leave an invalid date unchanged (ES2023).
- `__defineGetter__`/`__defineSetter__`/`__lookupGetter__`/`__lookupSetter__` follow Annex B (ToObject, ToPropertyKey,
  DefinePropertyOrThrow; the lookups walk [[GetOwnProperty]]/[[GetPrototypeOf]], so proxies are consulted);
  `hasOwnProperty` and `propertyIsEnumerable` convert the key with ToPropertyKey (a symbol from an object) before
  `this`; `isPrototypeOf` returns false for a primitive argument before converting `this`.
- `Object.prototype.toString` uses the builtinTag when `Symbol.toStringTag` is absent or not a string: `Object` for
  the standard objects that rely on the tag (Promise, Map, Symbol, Math, …), `Array` for a proxy of an array.
- All versions: the source text of a class getter or setter starts with `get`/`set`.
- `Array.prototype.indexOf`/`lastIndexOf` return -1 for an empty array before converting `fromIndex`, use
  HasProperty before Get, and take the generic path when the conversion changed the array.
- test262: 57 more files pass; 29,405 of 42,616 in-scope files (69.0%).

### Array methods throw when a write fails (2026-10-10, plan 1.8c, part 2)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.26; `js1_6/Array/regress-304828.js` keeps the 1.x behavior):

- The generic paths of the Array methods store elements and the length with Set(O, P, V, true) and delete with
  DeletePropertyOrThrow (the context is strict while they write): a read-only property, a non-extensible object, a
  non-configurable property or a refusing proxy is a TypeError (before, the write was ignored). The dense fast paths
  of `push`, `pop`, `shift`, `unshift`, `reverse` and `copyWithin` only apply to arrays with a writable length that
  are extensible.
- Not yet: the fast paths ignore index properties of `Array.prototype` (a setter there is not called).
- test262: 16 more files pass; 29,348 of 42,616 in-scope files (68.9%).

### Built-ins residuals: String symbol methods, key order (2026-10-10, plan 1.8c, part 1)

All versions (`BACKWARD_COMPATIBILITY.md` 2.25):

- `String.prototype.match`, `matchAll`, `replace`, `replaceAll`, `search` and `split` look up the `Symbol.match`
  (etc.) method of their argument only when it is an object (ES2025): a primitive is converted to a string.
- OrdinaryOwnPropertyKeys order: the array indexes kept as strings (from 2**31 to 2**32 - 2) are sorted with the
  other indexes, and symbols come after strings (`ScriptableObject.sortKeys`, which leaves keys already in order
  untouched).
- Proxy traps receive property keys as strings (before, an index was passed as a number).
- test262: 29 more files pass; 29,332 of 42,616 in-scope files (68.8%).

### [[Delete]], [[DefineOwnProperty]] and [[SetPrototypeOf]] with results (2026-10-10, plan 1.8b, part 2)

All versions (`BACKWARD_COMPATIBILITY.md` 2.24):

- `ScriptableObject.delete(cx, key)` and `setPrototypeOf(cx, proto)` are [[Delete]] and [[SetPrototypeOf]] returning
  whether they succeeded, overridden by proxies (traps, invariants, or the target's method) and typed arrays;
  `Reflect.deleteProperty`/`setPrototypeOf` return them, `delete` and `Object.setPrototypeOf` on a proxy throw on
  failure (strict code for `delete`), without calling its `has` or `getPrototypeOf` traps afterwards.
- A proxy's [[DefineOwnProperty]] (also the 4-argument `defineOwnProperty`, which bypassed the trap) returns the
  trap's result or the target's, validated without throwing; `Object.defineProperty`/`defineProperties` throw when
  it is false. `Reflect.defineProperty` converts its key first, validates the descriptor and no longer turns every
  error into false (a proxy invariant violation, an abrupt key conversion propagate).
- A proxy without a `get` trap reads `target.[[Get]](P, Receiver)` through the target's prototype chain, the
  receiver staying the proxy (or the object inheriting from it).
- Updated test: `NativeProxyTest.definePropertyFreezedWithoutHandler` (message of the TypeError).
- test262: 18 more files pass; 29,303 of 42,616 in-scope files (68.8%).

### [[Set]] with a result; proxy descriptors (2026-10-10, plan 1.8b, part 1)

All versions (`BACKWARD_COMPATIBILITY.md` 2.24):

- `ScriptableObject.set(cx, key, value, receiver)` is [[Set]] returning whether it succeeded: OrdinarySet
  (`AbstractEcmaObjectOperations.ordinarySet`) through the prototype chain, overridden by proxies (the `set` trap and
  its invariants, SameValue) and typed arrays; `Reflect.set` returns it and accepts any receiver; a definition on the
  receiver returns false rather than throwing (`AbstractEcmaObjectOperations.defineOwn`).
- An assignment through a proxy whose [[Set]] fails throws in strict code; without a `set` trap, the receiver stays
  the proxy (before, the target), so its `getOwnPropertyDescriptor`/`defineProperty` traps run.
- A proxy in a prototype chain answers [[HasProperty]] and [[Set]] itself (`ScriptableObject.endsPropertyLookup`):
  its `getPrototypeOf` and `has` traps are not called by a lookup or an assignment through it;
  `Object.setPrototypeOf` stops its cycle check at a proxy.
- The `getOwnPropertyDescriptor` trap result is validated (ToPropertyDescriptor, CompletePropertyDescriptor,
  IsCompatiblePropertyDescriptor and the non-configurable invariants), and may be an accessor.
- A proxy without a `has` trap answers with the target's [[HasProperty]] (its prototype chain included); an
  assignment in a `with` statement checks the binding again (SetMutableBinding of an object environment).
- `Reflect.get` converts its key with ToPropertyKey and calls a getter of an index key (before, `Reflect.get(o, "4")`
  missed it); `Array.prototype.copyWithin` uses HasProperty and copies `undefined` values (before, deleted).
- test262: 64 more files pass; 29,285 of 42,616 in-scope files (68.7%).

### Typed array internal methods (2026-10-10, plan 1.8a)

All versions (`BACKWARD_COMPATIBILITY.md` 2.23):

- The internal methods of typed arrays follow ECMA-262 10.4.5: a canonical numeric key (`"-0"`, `"1.5"`, out of
  bounds) designates an element or nothing and never reaches the prototype chain (`ScriptableObject
  .endsPropertyLookup`, used by `hasProperty` and `getBase`); `[[OwnPropertyKeys]]` lists the indexes, then the other
  keys (`getIds(map, …)` is now protected); `[[GetOwnProperty]]` describes an element; `[[DefineOwnProperty]]`
  rejects a non-configurable, non-enumerable, non-writable or accessor descriptor; deleting an element fails (a
  TypeError in strict code); a store converts the value even for an invalid index; a store through an object
  inheriting from a typed array creates a property of that object.
- Not yet: `Reflect.set` returning false and receivers that are not objects (with the Reflect/Proxy step).
- test262: 49 more files pass; 29,221 of 42,616 in-scope files (68.6%).

### Environments of functions and eval code (2026-10-10, plan 1.2g)

From `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.9, 2.12, 2.21, 2.22) and under `VERSION_ECMASCRIPT` (1.4, 1.5):

- The name of a named function expression is an immutable binding: an assignment in the function is dropped, or
  throws in strict code (`Token.FN_NAME_ASSIGN`); from closures and eval code, the activation keeps it
  (`NativeCall.isSelfName`, `JSDescriptor.hasSelfNameBinding`). JavaScript 1.x's `name = null` → `this.name = null`
  rewrite is limited to versions before `VERSION_ES6`; a function compiled by `Context.compileFunction` keeps both
  JavaScript 1.x behaviors (`FunctionNode.isCompiledByContext`, `FunctionNullSetTest`).
- Updated tests: `NewTargetTest` (`new.target` in eval code of a function is allowed), `LambdaPropertyTest` (a
  writable non-configurable property may be redefined with a new value).
- Eval code's top-level `let`/`const`/`class` are in a block of their own (`IRFactory.evalLexicalScope`, under
  `VERSION_ECMASCRIPT`), unless the eval code declares functions; a `var` of sloppy eval code conflicting with a
  top-level `let`/`const` of the calling function is a SyntaxError (`JSDescriptor.getParamOrVarLexical`).
- A direct eval in the parameters of an arrow function is checked like one in a function's parameters (an arrow has
  no `arguments` binding); `new.target` in direct eval code is that of the enclosing function
  (`NativeCall.newTarget`).
- A destructured parameter makes `arguments` unmapped.
- `Object.defineProperty` of a non-configurable property compares `enumerable` only when the descriptor has it.
- Not done (see the plan): the separate var environment of a body whose parameters have expressions
  (`scope-paramsbody-var-open`), the TDZ scope of a for-in/of head, Annex B `skip-early-err-try`.
- test262: 56 more files pass; 29,172 of 42,616 in-scope files (68.5%).

### Classes: subclassing built-ins (2026-10-09, plan 1.7c)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.20):

- `WeakRef` and `FinalizationRegistry` take their prototype from `NewTarget` (`ScriptRuntime.findPrototype(f,
  nt)`); `Object` called with a NewTarget other than itself ignores its argument.
- `ArrayBuffer[Symbol.species]` is defined, so `slice` of a subclass instance creates a subclass instance.
- `DataView` reads the prototype of `NewTarget` before checking the buffer again (detached, resized).
- The Annex B legacy static properties of `RegExp` throw a TypeError when read through another constructor (2.20).
- test262: 27 more files pass; 29,116 of 42,616 in-scope files (68.3%).

### Classes: fixes from the class test directories (2026-10-09, plan 1.7)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.18, 2.19):

- Static getters and setters keep their accessor descriptors when copied to the constructor (they became data
  properties); a static `length` or `name` method replaces the built-in property (function `length` can now be
  redefined, like `name`).
- NamedEvaluation of anonymous classes (`var C = class {}`, defaults, properties), and of anonymous functions and
  classes that are the default value of a parameter (2.18).
- The inner binding of a class name is immutable (assigning it is a TypeError, the class code being strict) and in
  its temporal dead zone in the heritage and computed keys (`class C extends C {}`, under `VERSION_ECMASCRIPT`); a
  constructor no longer has its own binding of the class name. In function code, a `const` register of a scope is
  initialized with `SETCONSTVAR` (`NodeTransformer.visitLet`).
- Getters and setters have no `prototype` and are not constructors (2.19).
- A function bound to a non-constructor is not a constructor (`BoundFunction.isConstructor`); `extends` checks it
  before reading `prototype`, and its error message does not convert the value (a proxy).
- An instance created by a plain function for a derived class with a default constructor gets the class
  `prototype`.
- `super.x` in a derived constructor before `super()` is a ReferenceError (this binding checked first).
- The `{` after `extends new F()` starts the class body (not Rhino's `new F() {...}` initializer).
- test262: 226 more files pass; 29,089 of 42,616 in-scope files (68.3%).

### Class test directories un-skipped (2026-10-09, plan 1.7)

- `language/expressions/class` and `language/statements/class` were skipped as whole directories (`~`) in
  `test262.properties`; they now run, their failures listed as expected failures.
- test262: 2,372 more files pass; 28,863 of 42,616 in-scope files (67.7%).

### Classes: super and derived constructors (2026-10-09, plan 1.7b)

All versions from `VERSION_ES6` (additive):

- A derived class constructor (`JSDescriptor.isDerivedConstructor`) runs with a this binding
  (`ClassDefinition.DerivedThis`) as the `this` of its frame, also captured by its arrow functions. `this` in it
  (`Node.DERIVED_THIS_PROP`, `Icode.DERIVED_THIS`) throws a `ReferenceError` until `super(...)` has returned.
- `super(...)` calls the super constructor (the constructor's current `[[Prototype]]`, looked up before the
  arguments) with `new.target`, then binds `this` (`ReferenceError` when called twice); it is also allowed in
  arrow functions and direct `eval` in a derived constructor, and a `SyntaxError` elsewhere.
- [[Construct]] of a derived constructor returns an object result, else the bound `this`; any other result is a
  `TypeError`. The default derived constructor follows the same path.
- The home object of a class constructor is the prototype and that of a static method is the constructor, for
  `super.x`; `super.x` in a derived constructor uses the bound `this`.
- The instance of a base class takes the `prototype` of any new.target (GetPrototypeFromConstructor, e.g.
  `Reflect.construct(C, [], Object)`), not only of an interpreted function.
- The `SyntaxError` message of `super()` outside a derived constructor changed (`msg.class.super.call`).
- test262: 87 more files pass; 26,491 of 42,616 in-scope files (62.2%).

### Classes: syntax and definition (2026-10-09, plan 1.7a)

All versions from `VERSION_ES6` (additive: `class` was a reserved word):

- Class declarations and expressions: constructor, methods, getters/setters, static and computed members, an
  optional `extends` clause (including `null`), strict-mode bodies. The parser builds a `ClassNode`; `IRFactory`
  turns it into a `CLASS` node (constructor, heritage, and the prototype and static members as object literals)
  wrapped in a scope binding the class name; both backends call `ClassDefinition.define`
  (ClassDefinitionEvaluation).
- A class constructor throws a `TypeError` when called without `new` (`JSDescriptor` class-constructor flag); a
  class without a constructor gets a default one forwarding to its parent; `prototype` is non-writable, methods are
  non-enumerable, a computed `['constructor']` member replaces the `constructor` property.
- Early errors: duplicate constructors, special constructor methods, `static prototype`, unnamed declarations, a
  class declaration as a statement body or labeled item.
- Fixes found by the un-skipped tests: BigInt literal property keys in object literals, classes and destructuring
  patterns crashed the compiler.
- `class` removed from the unsupported test262 features. Not yet: `super`, derived constructors binding `this`,
  `new.target`, the home object of static methods (1.7b), subclassing built-ins (1.7c); the class name binding is
  not immutable.
- test262: 364 more files pass; 26,404 of 42,616 in-scope files (62.0%). The static member order tests still fail
  on Rhino's own `arity` property of functions.

### Generator details (2026-10-09, plan 1.6c)

All versions from `VERSION_ES6`:

- `yield*` takes its operand from the next line; a function expression nested in a generator may be named `yield`.
- `yield*` calls the delegate's `next` with the received value, also `undefined` (one argument).
- `%GeneratorPrototype%.constructor` is `%GeneratorFunction.prototype%` (defined also when the standard objects
  are sealed).
- A generator whose body throws is completed (`ES6Generator.resumeLocal`): resuming it again gives `{done: true}`;
  before, the interpreter resumed a frame that could not be resumed (an internal error), e.g. after calling the
  generator's own `next` from inside it.
- test262: 11 more files pass; 26,040 of 42,616 in-scope files (61.1%).

### Generator parameters bound at the call (2026-10-09, plan 1.6b)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.17):

- The destructuring of a generator's parameters joins its default values in the generator's parameter
  initialization block (`FunctionNode.getGeneratorParamInitBlock`), run by both backends before the generator object
  is created; `NodeTransformer` now transforms that block too. Without the abrupt-completion guard (no `try` in the
  prologue of a compiled generator).
- test262: 156 more files pass; 26,029 of 42,616 in-scope files (61.1%).

### yield (2026-10-09, plan 1.6a)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.17):

- The operand of `yield` is an AssignmentExpression (`[yield 1, 2]`); `yield` without operand before `,` and `:`;
  `yield` after a comma and as an argument (the JavaScript 1.7 "parenthesized" rule stays for older versions); a
  statement starting with `yield` is an expression statement; `yield*` must be on one line.
- `yield` is an identifier in non-strict code outside generator functions (`Parser.isYieldAnIdentifier`, applied
  when the token is peeked); generator methods are marked before their body is parsed; the name of a generator
  expression may not be `yield`.
- The `prototype` of a generator function has no `constructor`.
- `Context.compileImpl` runs a script with generators in the interpreter when the class compiler fails on it (a
  `yield` with typed values on the operand stack, inside a call or an object literal), as for class size limits.
- test262: 70 more files pass; 25,873 of 42,616 in-scope files (60.7%).

### Names of object literal values (2026-10-09, plan 1.5b)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.16):

- The runtime name inference of object literals (`NewLiteralStorage`) only names functions marked by `IRFactory` as
  written directly as a property value (`JSDescriptor.isNamedByLiteral`, also emitted by `ClassCompiler`); other
  anonymous functions stored in a property keep their name.
- test262: 1 more file passes (`fn-name-cover`); 25,803 of 42,616 in-scope files (60.5%).

### Early errors of object literals and functions (2026-10-09, plan 1.5a)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.16):

- A getter with parameters, a setter without exactly one (or with a rest parameter), and a rest parameter with an
  initializer are SyntaxErrors. Escaped `get`/`set` (`TokenStream.nameHadEscape`) are not accessor keywords.
- Two `__proto__: value` definitions in an object literal are a SyntaxError unless the literal is a pattern (the
  literal is flagged like `{ x = 1 }`, which is only valid as a pattern).
- A `"use strict"` directive applies to the token already peeked after it (`Parser.applyStrictToPeekedToken`):
  `"use strict"; public = 1` is a SyntaxError.
- `in` is allowed in a computed property name inside a `for` head.
- test262: 19 more files pass; 25,802 of 42,616 in-scope files (60.5%).
- Left: shorthand and computed `__proto__` defining an own property (needs a compile-time marker; plan 1.11); the
  runtime name inference of object literal values names any anonymous function stored in a property
  (`fn-name-cover`); `with` and `Symbol.unscopables` (1.8); `super` and class tests (1.7).

### Spread arguments and for-of IteratorClose (2026-10-09, plan 1.4a)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.15):

- Spread arguments in calls and `new` (`f(...a)`, `o.m(...a)`, `new F(...a)`) work in both backends (they did not
  compile in either): `IRFactory` turns the arguments into one array literal and marks the call with
  `Node.SPREAD_ARGS_PROP`; the interpreter has `Icode.CALL_SPREAD`/`CALL_SPREAD_ON_SUPER`/`NEW_SPREAD`, compiled
  code builds the argument array with `ScriptRuntime.spreadArguments`. A direct `eval(...args)` is an ordinary call.
- `for-of` iterates with `IteratorRecord` (array fast path, `next` read once, TypeError for a non-object result) and
  closes its iterator when left early: `NodeTransformer` emits `Token.ENUM_CLOSE` before a `break`, `continue` or
  `return` that leaves the loop, and the loop is wrapped in a `try`/`finally` whose `ENUM_CLOSE_ABRUPT` closes it
  after a throw. Comprehensions are unchanged. Host objects that are not `ScriptableObject`s keep the old checks
  (no symbol keys, or no `Symbol.iterator`: "is not iterable").
- test262: 85 more files pass; 25,783 of 42,616 in-scope files (60.5%).

### Destructuring evaluation order and for heads (2026-10-09, plan 1.3d)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.14):

- In assignment patterns, a property target (`o.p`, `o[k]`) is evaluated before the iterator is stepped or the
  source property read; computed keys are evaluated in order, right before their property (they were all
  evaluated first, in the pattern's `LET`). A property target with a default is accepted (`[o.p = 1] = …`).
- `for ({ x = 1 } of …)`: an object assignment pattern with defaults is accepted as a for-in/of head (it was a
  SyntaxError); `for ({ x = 1 }; …)` stays one.
- `for (let …)` heads: names bound by nested patterns (`for (let [{ x }] = …)`) are declared in the loop's let
  scope (they were unresolved: a ReferenceError in strict code, a global variable otherwise). `IRFactory.createFor`
  makes the let scope the loop's parent scope; `NodeTransformer.visitLet` no longer swaps it again (which made
  the scope its own parent, and name lookups loop forever).
- test262: 64 more files pass; 25,698 of 42,616 in-scope files (60.3%).

### Object patterns and default names (2026-10-09, plan 1.3c)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.14):

- Object patterns start with a new IR operation `Token.REQUIRE_OBJECT` (RequireObjectCoercible, after a parameter's
  default value): `null`/`undefined` throw a TypeError, also for an empty pattern.
- An anonymous function given as the default of a binding in a pattern is named after the binding
  (`Parser.nameAnonymousFunction`, once the function is transformed, so that the name is not a binding inside it).
- Fixed `for (const x = …; …; …)`: the const initializer was wrapped in an expression statement, which the
  interpreter's code generator rejected (any such loop crashed at compile time).
- test262: 328 more files pass; 25,634 of 42,616 in-scope files (60.2%).

### Iterators of array patterns are closed on abrupt completion (2026-10-08, plan 1.3b)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.13):

- A statement containing array patterns (expression statement, declaration, loop, `try`, parameter list) is
  wrapped by `IRFactory.guardIterators` in `LOCAL_BLOCK { ITER_GUARD_INIT; try { … } finally { ITER_GUARD_CLOSE } }`.
  Its `ITER_OPEN`s link their `IteratorRecord` into the guard local (array fast path excepted); the `finally`
  closes the records that are not done, ignoring errors of `return()`. After a normal completion all records are
  done, so the guard costs a `try`/`finally` and no allocation. Statements without array patterns are unchanged.
- test262: 4 more files pass (most abrupt-completion tests also need 1.3c); 25,306 of 42,616 in-scope files (59.4%).

### Array destructuring follows the iterator protocol (2026-10-08, plan 1.3a)

All versions from `VERSION_ES6` (`BACKWARD_COMPATIBILITY.md` 2.13):

- Array patterns in every context are desugared to new IR operations `Token.ITER_OPEN`, `ITER_STEP`, `ITER_REST`
  and `ITER_CLOSE` (both backends; `Icode` and `BodyCodegen`), implemented by `IteratorRecord` (GetIterator,
  IteratorStepValue, IteratorClose). This replaces index-based access and the separate, partial iterator path of
  parameters (which skipped holes). Plain arrays with the original `Array.prototype[Symbol.iterator]` and
  `%ArrayIteratorPrototype%.next` are read by index (no iterator object; no performance change).
- A default applies when the element is `undefined`; the desugaring no longer reads the target first.
- test262: 298 more files pass; 25,302 of 42,616 in-scope files (59.4%).
- `NativeArrayIterator` reads holes through the prototype chain. Found: `NativeArray.ITERATOR_DESCRIPTOR` is null
  (`Symbol.iterator` is an alias of `values`), so the typed-array constructor's array fast path never runs; left as
  is (enabling it would change typed-array results for holes).
- Next: closing the iterator on abrupt completion (1.3b); object patterns (1.3c). Found: `yield` in an array
  literal swallows the following elements (`[yield 1, b]`), left to 1.6.

### Temporal dead zone of parameters (2026-10-08, plan 1.2f)

Under `VERSION_ECMASCRIPT` (`BACKWARD_COMPATIBILITY.md` 1.2b):

- A default parameter value reading its own parameter or a later one throws a ReferenceError (`IRFactory`
  replaces such reads in the desugared default by the TDZ error node; closures are not affected).
- test262: 14 more files pass; 25,004 of 42,616 in-scope files (58.7%).
- The rest of the planned 1.2f (separate parameter/body environments, eval lexical environment, immutable
  function-expression name, `new.target` in eval) becomes 1.2g, after 1.3.

### Eval code declarations (2026-10-08, plan 1.2e)

All versions (`BACKWARD_COMPATIBILITY.md` 2.12):

- A sloppy direct eval in a parameter list may not declare a `var`/function named like a parameter or `arguments`
  (SyntaxError). The parser marks such calls (`Node.SPECIALCALL_EVAL_IN_PARAMS`); the eval code is compiled with
  the forbidden names (`CompilerEnvirons.setEvalForbiddenVarNames`), checked against its top-level symbols.
- An indirect eval is never strict mode code.

Under `VERSION_ECMASCRIPT` (`BACKWARD_COMPATIBILITY.md` 1.4):

- A `var`/function of sloppy eval code may not reuse the name of a `let`/`const` of an enclosing block or of a
  global lexical declaration (SyntaxError).
- Global functions and vars of eval code are checked (CanDeclareGlobalFunction/Var) before any is created; a
  function over a configurable global redefines it.
- test262: 113 more files pass (`language/eval-code`); 24,990 of 42,616 in-scope files (58.6%).
- `indirect/lex-env-distinct-let.js` and `-const.js` now fail in strict mode too: they passed only because indirect
  eval inherited strictness. Eval code's own lexical environment is plan 1.2g. Async variants wait for M3.

### Function.prototype.toString (2026-10-08, plan 1.2d)

All versions (`BACKWARD_COMPATIBILITY.md` 2.11):

- The source text of a method, getter or setter starts at its key (`get f() {}`, `*g() {}`, `[k]() {}`).
- `Function`/`GeneratorFunction` build their source as CreateDynamicFunction does (`"\n) {\n"` and `"\n}"`),
  so a `//` comment ending the parameters works; `function*` prefix. Error line numbers in the body move by 2.
- `Function.prototype.toString` on a callable proxy gives a NativeFunction string; a built-in whose name is not an
  identifier leaves it out.
- Removed the unused internal `[Symbol.getSize]` property of `Map.prototype` and `Set.prototype`.
- test262: 16 more files pass; 24,877 of 42,616 in-scope files (58.4%). Class members wait for 1.7.

### Function early errors (2026-10-08, plan 1.2c)

All versions (simplest; `BACKWARD_COMPATIBILITY.md` 2.7 and 2.10):

- The parameter list is checked once the body is parsed (`Parser.checkParamsAfterBody`), so a `"use strict"` body
  applies to it: `eval`/`arguments` as the function's name or a parameter, and duplicate parameters, are SyntaxErrors.
  Duplicates are also rejected in methods and with a non-simple list (defaults, rest, patterns).
- `"use strict"` with a destructured parameter is a SyntaxError; a strict `eval = …` / `arguments = …` is reported by
  the parser (a SyntaxError, also from the `Function` constructor, instead of an `InternalError`).
- `Function.prototype.arguments`: a TypeError for strict functions and built-ins, like `caller`.
- Rest parameters with a binding pattern (`...[a, b]`, `...{length}`), in functions and arrows; destructured
  parameters are bound left to right.
- `arguments` used only in a default value is available.
- test262: 83 more files pass (`language/statements|expressions/function`, `arrow-function`, `built-ins/Function`,
  `rest-parameters`); 24,861 of 42,616 in-scope files (58.3%).
- Left for 1.2f: default-parameter TDZ, the separate body scope, `eval` in parameters, the immutable name of a
  function expression. Left for 1.6: `yield` as an identifier in sloppy code.

### The arguments object (2026-10-08, plan 1.2b)

All versions (simplest; `BACKWARD_COMPATIBILITY.md` 2.9):

- `Arguments` follows the spec's arguments exotic object: the indexed values are ordinary own data properties created
  with the object, and a separate parameter map links each index to its parameter. `[[Get]]`, `[[Set]]`,
  `[[GetOwnProperty]]`, `[[DefineOwnProperty]]` and `[[Delete]]` follow ECMA-262 10.4.4 (a redefinition keeps the
  attributes it does not mention; making an index non-writable or an accessor, or deleting it, unmaps it).
- Functions with a rest parameter get an unmapped `arguments` object.
- The indexed values stay in the argument array until an index is redefined or deleted (a call with 2^24
  arguments must not create 2^24 slots); only that index becomes a slot.
- test262: 30 more files pass (`language/arguments-object`, `rest-parameters`, `built-ins/Object`); 24,778 of
  42,616 in-scope files (58.1%).
- Found while testing, left for plan 1.4: spread arguments in calls (`f(...a)`) are not implemented by the
  interpreter (compiled mode only).

### Strict function semantics (2026-10-08, plan 1.2a)

All versions (simplest; documented in `BACKWARD_COMPATIBILITY.md` 2.6–2.8):

- `typeof this` in a strict function called without a receiver is `"undefined"` (the internal
  `Undefined.SCRIPTABLE_UNDEFINED` placeholder was reported as `"object"`).
- `call`/`apply` pass a primitive `this` unboxed to a strict script function (not to built-ins)
  (`ScriptRuntime.getApplyOrCallThisValue`), in both backends.
- `Function.prototype.caller` accessor: a TypeError for strict functions and built-ins, `undefined` for other functions;
  bound functions no longer have an own `caller`.
- `bind`: the bound name is `"bound " +` the target's `name` property read at bind time; `bind()` /
  `bind(undefined)` keep `this` undefined for a strict target.
- test262: 123 more files pass (`language/function-code`, `built-ins/Function`); 24,748 of 42,616 in-scope files
  (58.1%).
- Gaps: getters/methods called on a primitive and `bind` to a primitive still box `this`; `Function.prototype`'s
  `caller`/`arguments` accessors are not the realm's %ThrowTypeError%; bound `length` beyond `int`.

### Global lexical declarations (2026-10-07, plan 1.1e)

- **Gated, `VERSION_ECMASCRIPT`:** the top-level `let`/`const` of a script (not of `eval` code) are declared in the
  `TopLevel` scope, the declarative record of the global environment, instead of on the global object. A script
  starts with a `GLOBAL_LEXICALS` operation (new token/icode) that checks them against earlier declarations
  (`let`/`const`, `var`s and functions, non-configurable globals) and throws a SyntaxError on a collision, then
  declares them uninitialized (temporal dead zone); `initScript` rejects a `var`/function named like a global
  `let`/`const`. Global `const` assignment and the global TDZ follow (1.1c, 1.1d). `TopLevel` routes `put`/`putConst`
  to its own map only once a lexical declaration exists.
- Documented in `BACKWARD_COMPATIBILITY.md` (1.3).
- Destructuring with defaults in a `let`/`const` declaration (`let [x = 1] = a`) no longer reads the new binding
  before assigning it (the desugaring tested `x === undefined`, always true for a new binding): no behavior change
  under `VERSION_ES6`, and no spurious temporal-dead-zone error under `VERSION_ECMASCRIPT`. Names created by a
  desugaring are never checked for the temporal dead zone.
- test262: 25 more files pass (global `let`/`const` declarations and their TDZ, cross-script declarations, global
  destructuring declarations, destructuring assignments to consts); 24,625 of 42,616 in-scope files (57.8%).

### Temporal dead zone (2026-10-07, plan 1.1d)

- **Gated, `VERSION_ECMASCRIPT`:** using a `let`/`const` binding before its declaration has run throws
  `ReferenceError: Cannot access "x" before initialization.` (read, write, `typeof`, `++`/`--`, call), in both
  backends. The compiler classifies each reference (`NodeTransformer.classifyTdz`): after the declaration in the same
  function, nothing is checked; textually before it, the reference always throws; otherwise (closures, `with`,
  `switch` cases) the binding holds `UniqueTag.UNINITIALIZED` until its declaration runs, and the name lookups in
  `ScriptRuntime` throw on it (one comparison). Bindings in registers never hold it, so their number
  specialization is unaffected.
- **All versions from `VERSION_ES6` (bug fix, `BACKWARD_COMPATIBILITY.md` 2.5):** `let x;` in a loop body is
  `undefined` on each iteration in functions without closures (it kept the previous iteration's value).
- New tokens/icodes `TDZ_SENTINEL` and `CHECK_TDZ`; symbols now record their declaration (`Symbol.getNode()`), and a
  block's symbol table is kept after its scope object is created. Only bindings declared by a `let`/`const`
  statement start uninitialized (parameters, catch parameters and desugared bindings are initialized before their
  scope runs); destructuring declarations are not covered yet (plan 1.3).
- test262: 18 more files pass (`let`/`const` before-initialization tests, `for-in`/`for-of` head TDZ); 24,600 of
  42,616 in-scope files.

### Backward compatibility document (2026-10-07)

- `BACKWARD_COMPATIBILITY.md` lists every change that makes code or an embedding behave differently from stock
  Rhino 1.9.0: changes gated by `VERSION_ECMASCRIPT`, bug fixes that also apply to `VERSION_ES6`, and platform
  changes, each with an example, the spec section and how to keep the old behavior. `RELEASE-NOTES.md` points to it.

### Assignment to a const (2026-10-07, plan 1.1c)

- **Gated, `VERSION_ECMASCRIPT`:** assigning to a `const` binding throws `TypeError: Assignment to constant variable
  "x".`, also outside strict mode, for every form of assignment (`=`, compound, `++`/`--`, destructuring, `for-in/of`
  targets) and in both backends. Checked where the assignment already had no effect, so other assignments pay
  nothing: a const register (both backends), and a read-only slot of a scope object (which is always a const).
  Global consts (top-level `const` of a script) are covered with 1.1e.
- **`VERSION_ES6`:** assigning to a block-level `const` used to succeed (its block scope stored it as a plain
  variable); it now has no effect, like every other const (TypeError in strict mode, as before).
- Documented in the `VERSION_ECMASCRIPT` Javadoc and `BACKWARD_COMPATIBILITY.md`.
- test262: 2 more files pass (the other const-assignment tests use a global const, see 1.1e).

### Lexical declarations in loops (2026-10-07, plan 1.1a/1.1b)

Bug fixes, for every language version from `VERSION_ES6` on (decided 2026-10-07):

- **`const` in a loop body takes each iteration's value.** `for (...) { const c = i; }` kept the first value of `c`
  in functions without closures (`0,0,0` instead of `0,1,2`), a JavaScript 1.x const behavior. Code compiled for
  versions before `VERSION_ES6` keeps it.
- **`for (const x of/in ...)`** initializes `x` on each iteration; it stayed `undefined` in functions without
  closures (a `NaN` sum, for example).
- **Per-iteration bindings** for `let`/`const` loop heads: closures created in `for (let i ...)`, `for (let k in
  ...)` or `for (const v of ...)` see their own iteration's value (`0,1,2` instead of `3,3,3`). Implemented with a
  new `COPY_SCOPE` operation that copies the loop's scope object; loops whose bindings live in registers (no
  closures) are unaffected and pay nothing.
- Compiled functions now record the language version they were compiled with (`JSDescriptor`); it was always 0.
- test262: 16 more files pass (`for`, `for-in`, `for-of`, `let`, `block-scope`, and three tests that use such
  loops); in-scope pass rate 57.6% → 57.7%. Committed before the perf gate could run (see `MONFLABS_PLAN.md`).

### Performance gate: longer warmup, backup guard (2026-10-07)

- 20 warmup runs instead of 5 (with shorter runs, `PERF_SCALE` 0.2/0.5): with 5, compiled-mode scripts settled in
  one of two JIT states from one JVM to the next and the gate reported false regressions. A gate run now takes about
  18 minutes. The tolerances in `perf-tolerances.properties` were calibrated with the old settings and still need
  recalibrating with the new ones.
- The gate refuses to run while a Time Machine backup is running (`PERF_ALLOW_BACKUP=1` overrides).

### Gating plumbing for `VERSION_ECMASCRIPT` (2026-10-07)

- `Context.isLatestEcmaScript()` and `CompilerEnvirons.isLatestEcmaScript()`: the single check for behavior that is
  only enabled under `Context.VERSION_ECMASCRIPT` (runtime and compile time respectively), so that every gated
  behavior can be found with one search.
- The Javadoc of `VERSION_ES6`/`VERSION_ECMASCRIPT` now carries the list of behavior changes. It is empty: the audit
  found that nothing in the engine currently behaves differently between the two versions (the previous Javadoc
  mentioned `const` and strict-mode enforcement, but no code tested for it).
- Test helpers `Utils.assertWithAllModes_ECMASCRIPT` and `Utils.assertGatedBehavior(es6, ecma, script)`.
- No behavior change.

### test262 harness upgrades (2026-10-07)

- **A test listed as failing that now passes fails the run** by default, so conformance only moves forward
  (`-Dtest262.allowUnexpectedPass` for exploratory runs). Regenerating `test262.properties` never fails on it.
- **`async` tests run**: `doneprintHandle.js` is loaded, `print` output is captured per test, the microtask queue is
  drained after the test, and only a `$DONE` completion passes. 458 tests that were skipped now run: 308 pass, 150
  fail (mostly tests that use async functions without declaring the feature) and are listed in `test262.properties`.
- **Per-test time limit** of 60 seconds (`-Dtest262.timeout=<seconds>`), enforced through the instruction observer in
  both modes; scripts cannot catch it.
- On a JDK other than the reference one (25), the Unicode-version-dependent tests run but their outcome is not
  checked, so the Java 21 CI job does not fail on Unicode 15/16 data.
- `test262.*` system properties now reach the test JVM.
- In-scope baseline: 24,564 of 42,616 test files pass (57.6%, was 56.9%). No engine change.

### Performance gate (2026-10-07)

- `buildtools/perf-gate.sh [base-ref]` compares the working tree with a base revision (default: the `perf-baseline`
  tag) on 114 metrics, and fails on a regression beyond each metric's tolerance: startup, compile time of a large
  script, and steady-state runs of 20 micro-benchmarks (ported from Nashorn's perf gate) and 7 V8 benchmarks, each in
  interpreted and compiled mode and under `VERSION_ES6` and `VERSION_ECMASCRIPT`. Base and head run the same
  harness (`benchmarks/src/perf`) in interleaved rounds; only the engine jar differs.
- Tolerances (`benchmarks/testsrc/perf-tolerances.properties`) are calibrated by `buildtools/perf-calibrate.py`
  from 12 recordings of identical code; most are 10–20%. Validated in both directions: identical code passes, and a
  deliberate `instanceof` slowdown of +15–19% fails.
- Findings for the final performance pass are recorded in `MONFLABS_PLAN.md` (M14). No engine change.

### Android integration tests removed (2026-10-07)

- The `it-android` module (Rhino's integration tests on an Android emulator) and the Android CI workflow are
  removed, since Android is not a target of this fork. No engine change.

### Bazel build removed (2026-10-07)

- The optional Bazel build that upstream added in March 2026 (as a faster, cacheable alternative for running the
  tests) is removed: `MODULE.bazel`, `.bazelrc`, every `BUILD.bazel`, the `bazel/` rules, `maven_install.json`, the
  Bazel CI workflow, the top-level `rhino-test.config` copy that only Bazel read, and the Bazel-only test support
  (`testutils` `Sharding` and the Bazel runfiles resolver in `TestSource`). Gradle is the only build.

### Java 21 minimum, Java 25 reference for test262 (2026-10-07)

- **Breaking for embedders:** the engine now compiles with `--release 21` (was 17) and requires Java 21 or later.
  This fork targets Java server applications; Android and micro JVMs are no longer supported. The OSGi bundles
  now require `JavaSE` 21 (they declared 11), and `rhino-kotlin` builds with a Java 21 toolchain.
- `test262.properties` is now generated on Java 25 (`RHINO_TEST_JAVA_VERSION=25`, enforced by the build and by CI),
  because Unicode data comes from the running JDK; it was generated on Java 17 before. Regenerating it removed 54
  expected failures (Unicode 14–16 identifier tests and RegExp `Script`/`General_Category` property escapes): the
  in-scope baseline is now 24,256 of 42,616 (56.9%).

### Plan and conformance tooling (2026-10-07)

- `MONFLABS_PLAN.md`: the milestone plan to full ECMAScript 2026 (ECMA-262 17th edition), with the scope, ordering,
  performance and decision rules agreed on 2026-10-07.
- `tests/test262-status.py`: reports the test262 pass rate per feature tag and per directory from the test262 front
  matter and `test262.properties`, restricted to the in-scope tests. Baseline: 24,202 of 42,616 in-scope test files
  pass (56.8%).
- No engine change.

### Package and Maven coordinates renamed (2026-10-07)

- **Breaking for embedders:** every package moved from `org.mozilla.*` to `org.monflabs.mozilla.*`, the Java module
  names from `org.mozilla.rhino*` to `org.monflabs.mozilla.rhino*`, the OSGi bundle symbolic names likewise, and
  the Maven group id from `org.mozilla` to `org.monflabs.mozilla`. This lets the fork and upstream Rhino live on the
  same classpath or module path. Migration: replace `org.mozilla.` with `org.monflabs.mozilla.` in imports, in
  `Packages.org.mozilla...` script references, and in service and dependency declarations.
- `AGENTS.md` documents the conformance goal and the `VERSION_ECMASCRIPT` gating rule.

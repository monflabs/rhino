# Backward compatibility

This fork of Rhino (`org.monflabs.mozilla`) moves the engine toward ECMAScript 2026. This document lists every change that can make code or an embedding behave
differently from **stock Rhino 1.9.0**, so that upgrading is a deliberate, informed step. It is updated with each
change; [CHANGELOG_MONFLABS.md](CHANGELOG_MONFLABS.md) has the full history.

The target is the language version `Context.VERSION_ECMASCRIPT`, the default language version since plan M15 (2.3).
A behavior change is only active under `VERSION_ECMASCRIPT` (section 1): `VERSION_ES6` and the older versions keep
the behavior of stock Rhino, so an embedding that needs it selects `VERSION_ES6`
(`cx.setLanguageVersion(Context.VERSION_ES6)`, or `-version 200` in the shell). The exception is a defect that no
script can rely on (a miscompilation, an exception of the engine itself): it is fixed in all versions, and the
"Applies to" column of its row says so (part of 1.53, 1.90, 1.92 to 1.94, 1.103, 1.107, 1.108, 1.111 to 1.114 in section 1; 2.5 to 2.7, 2.9).
Section 2 lists platform and API changes.

| # | Change | Applies to |
|---|--------|-----------|
| 1.1 | Assignment to a `const` throws a TypeError | `VERSION_ECMASCRIPT` |
| 1.2 | Temporal dead zone (TDZ) | `VERSION_ECMASCRIPT` |
| 1.2b | Temporal dead zone of parameters | `VERSION_ECMASCRIPT` |
| 1.3 | Global lexical declarations | `VERSION_ECMASCRIPT` |
| 1.4 | Declarations of eval code | `VERSION_ECMASCRIPT` |
| 1.5 | Lexical declarations of eval code | `VERSION_ECMASCRIPT` |
| 1.6 | Byte order of typed arrays | `VERSION_ECMASCRIPT` |
| 1.7 | `\p` in a regexp without the `u` flag | `VERSION_ECMASCRIPT` |
| 1.8 | Completion values of statements | `VERSION_ECMASCRIPT` |
| 1.9 | Destructuring in a `for-in` head | `VERSION_ECMASCRIPT` |
| 1.10 | `let` as an identifier | `VERSION_ECMASCRIPT` |
| 1.11 | Global declaration instantiation | `VERSION_ECMASCRIPT` |
| 1.12 | Early errors | `VERSION_ECMASCRIPT` |
| 1.13 | Annex B: RegExp patterns, calls as assignment targets | `VERSION_ECMASCRIPT` |
| 1.14 | `__proto__` in object literals, global vars shadowing Object.prototype | `VERSION_ECMASCRIPT` |
| 1.15 | `for (async of ...)` | `VERSION_ECMASCRIPT` |
| 1.16 | ZWNJ and ZWJ in identifiers | `VERSION_ECMASCRIPT` |
| 1.17 | `const` in a loop body takes each iteration's value | `VERSION_ECMASCRIPT` |
| 1.18 | `for (const x of/in …)` initializes `x` | `VERSION_ECMASCRIPT` |
| 1.19 | `let`/`const` loop heads create a binding per iteration | `VERSION_ECMASCRIPT` |
| 1.20 | Assignment to a block-level `const` | `VERSION_ECMASCRIPT` |
| 1.21 | `let x;` in a loop body is `undefined` on each iteration | `VERSION_ECMASCRIPT` |
| 1.22 | `this` of strict functions | `VERSION_ECMASCRIPT` |
| 1.23 | `caller` of strict functions throws | `VERSION_ECMASCRIPT` |
| 1.24 | Bound functions | `VERSION_ECMASCRIPT` |
| 1.25 | The `arguments` object | `VERSION_ECMASCRIPT` |
| 1.26 | Early errors of parameter lists | `VERSION_ECMASCRIPT` |
| 1.27 | `Function.prototype.toString` | `VERSION_ECMASCRIPT` |
| 1.28 | Eval code | `VERSION_ECMASCRIPT` |
| 1.29 | Array destructuring follows the iterator protocol | `VERSION_ECMASCRIPT` |
| 1.30 | Object patterns and default names | `VERSION_ECMASCRIPT` |
| 1.31 | `for-of` closes its iterator | `VERSION_ECMASCRIPT` |
| 1.32 | Early errors of object literals and functions | `VERSION_ECMASCRIPT` |
| 1.33 | `yield` | `VERSION_ECMASCRIPT` |
| 1.34 | Names of functions and classes in default values | `VERSION_ECMASCRIPT` |
| 1.35 | Getters and setters have no `prototype` property | `VERSION_ECMASCRIPT` |
| 1.36 | Legacy static properties of RegExp read through another object | `VERSION_ECMASCRIPT` |
| 1.37 | The name of a function expression is immutable | `VERSION_ECMASCRIPT` |
| 1.38 | `Object.defineProperty` on a non-configurable property | `VERSION_ECMASCRIPT` |
| 1.39 | Typed arrays as exotic objects | `VERSION_ECMASCRIPT` |
| 1.40 | Reflect.set and proxies | `VERSION_ECMASCRIPT` |
| 1.41 | String methods and the symbols of primitives | `VERSION_ECMASCRIPT` |
| 1.42 | Array methods on frozen objects | `VERSION_ECMASCRIPT` |
| 1.43 | Object.prototype residuals and Date setters | `VERSION_ECMASCRIPT` |
| 1.44 | JSON revivers and replacers, Object.hasOwn, Object.assign | `VERSION_ECMASCRIPT` |
| 1.45 | Array methods and species | `VERSION_ECMASCRIPT` |
| 1.46 | Promise combinators, IsRegExp, ToPrimitive and null | `VERSION_ECMASCRIPT` |
| 1.47 | Array length truncation, Object.prototype, String indexes | `VERSION_ECMASCRIPT` |
| 1.48 | Set methods, BigInt.asIntN, Error prototypes | `VERSION_ECMASCRIPT` |
| 1.49 | Typed array constructors and conversions | `VERSION_ECMASCRIPT` |
| 1.50 | RegExp.prototype, constructor and patterns | `VERSION_ECMASCRIPT` |
| 1.51 | Logical and compound assignment, setter-less accessors, `with` | `VERSION_ECMASCRIPT` |
| 1.52 | `instanceof`, arrow covers, `eval(...)`, object rest | `VERSION_ECMASCRIPT` |
| 1.53 | Generator methods, `>>>` with BigInt, `finally` in compiled code | `VERSION_ECMASCRIPT`; one compiled-mode fix in all versions |
| 1.54 | `for-in` shadowing, Use Strict Directives, nested cover initializers | `VERSION_ECMASCRIPT` |
| 1.55 | Annex B built-ins and HTML-like comments | `VERSION_ECMASCRIPT` |
| 1.56 | `await` is an identifier in scripts | `VERSION_ECMASCRIPT` |
| 1.57 | Element accesses and calls in an optional chain | `VERSION_ECMASCRIPT` |
| 1.58 | Strict generators resumed from sloppy code | `VERSION_ECMASCRIPT` |
| 1.59 | Generators: yield in a finally run by return(), catch after a resumed finally | `VERSION_ECMASCRIPT` |
| 1.60 | RegExp flag getters and another realm's RegExp.prototype | `VERSION_ECMASCRIPT` |
| 1.61 | Array-likes longer than 2^31 - 1 | `VERSION_ECMASCRIPT` |
| 1.62 | The prototype of objects constructed for a newTarget whose `prototype` is not an object | `VERSION_ECMASCRIPT` |
| 1.63 | RegExp alternatives in a lookbehind, supplementary characters in an alternative class | `VERSION_ECMASCRIPT` |
| 1.64 | `Iterator` is the ES2025 Iterator, built-in iterators inherit `Iterator.prototype` | `VERSION_ECMASCRIPT` |
| 1.65 | `decodeURI` noncharacters, `Math.log2`, final sigma, `Proxy.revocable` | `VERSION_ECMASCRIPT` |
| 1.66 | Functions have no `arity` property | `VERSION_ECMASCRIPT` |
| 1.67 | A yield expression in arrow parameters is an early error | `VERSION_ECMASCRIPT` |
| 1.68 | Parameter expressions do not see the declarations of the body | `VERSION_ECMASCRIPT` |
| 1.69 | Strict methods called on a primitive receive the primitive as `this` | `VERSION_ECMASCRIPT` |
| 1.70 | A data property of an object literal replaces an accessor of the same name | `VERSION_ECMASCRIPT` |
| 1.71 | `caller` and `arguments`: %ThrowTypeError% on `Function.prototype`, own properties of sloppy functions | `VERSION_ECMASCRIPT` |
| 1.72 | `new ArrayBuffer` reads the prototype of newTarget before allocating | `VERSION_ECMASCRIPT` |
| 1.73 | A generator's `return()` inside a destructuring pattern closes its iterator as a return | `VERSION_ECMASCRIPT` |
| 1.74 | The discriminant of a `switch` and the parameter of a `catch` do not see the block's `let`/`const` | `VERSION_ECMASCRIPT` |
| 1.75 | Closures in the head of `for (let/const ... in/of ...)` see the loop bindings in their TDZ | `VERSION_ECMASCRIPT` |
| 1.76 | `push` and `unshift` go through index properties of the prototypes | `VERSION_ECMASCRIPT` |
| 1.77 | An object pattern evaluates a property target before reading the source property | `VERSION_ECMASCRIPT` |
| 1.78 | Proxy and String object internal methods in `toString`, `defineProperties`, `ownKeys` and index definition | `VERSION_ECMASCRIPT` |
| 1.79 | Generator declarations in blocks are not hoisted to the function (sloppy mode) | `VERSION_ECMASCRIPT` |
| 1.80 | `"NaN"` is a numeric key of a TypedArray | `VERSION_ECMASCRIPT` |
| 1.81 | Accessors read or written on a primitive receive the primitive | `VERSION_ECMASCRIPT` |
| 1.82 | `super[key]++` evaluates the key once and converts the value with ToNumeric | `VERSION_ECMASCRIPT` |
| 1.83 | With parameter expressions, function declarations are instantiated after the parameters | `VERSION_ECMASCRIPT` |
| 1.84 | A compound assignment in `with` resolves the name once | `VERSION_ECMASCRIPT` |
| 1.85 | The `flags` getter of `RegExp.prototype` rejects a primitive `this` | `VERSION_ECMASCRIPT` |
| 1.86 | Typed arrays use the intrinsic constructors, not the global properties | `VERSION_ECMASCRIPT` |
| 1.87 | Iterator results define own data properties | `VERSION_ECMASCRIPT` |
| 1.88 | Code evaluated at runtime no longer sees the locals of functions with closures | `VERSION_ECMASCRIPT` |
| 1.89 | Methods called on a primitive string receive the string as `this` | `VERSION_ECMASCRIPT` |
| 1.90 | Arithmetic on BigInt parameters in compiled top-level functions | all versions |
| 1.91 | A `let`/`const` of a `switch` clause is uninitialized in the clauses entered past it | `VERSION_ECMASCRIPT` |
| 1.92 | A rest parameter of a function called directly in compiled code | all versions |
| 1.93 | A BigInt compared with a number in a compiled function | all versions |
| 1.94 | `===` of a parameter of a direct call with a number in compiled code | all versions |
| 1.95 | `console.log` of `Infinity` and `NaN` | `VERSION_ECMASCRIPT` |
| 1.96 | Format characters outside literals and comments | `VERSION_ECMASCRIPT` |
| 1.97 | `let` in a function of a single-statement body | `VERSION_ECMASCRIPT` |
| 1.98 | Destructuring declarations in a `switch` clause | `VERSION_ECMASCRIPT` |
| 1.99 | The temporal dead zone of a destructuring declaration | `VERSION_ECMASCRIPT` |
| 1.100 | `let` and `const` in a `catch` block or a `switch` that is the body of an `if` or a loop | `VERSION_ECMASCRIPT` |
| 1.101 | A `-` after a class escape at the end of a character class with the `u` flag | `VERSION_ECMASCRIPT` |
| 1.102 | A case-insensitive class range whose characters have case variants past its end | `VERSION_ECMASCRIPT` |
| 1.103 | BigInt arithmetic stored in a variable of a compiled function | all versions |
| 1.104 | The value of a `return` of a generator that leaves a scope, a loop or a `try` | `VERSION_ECMASCRIPT` |
| 1.105 | A `yield*` in the `catch` or `finally` block that a `throw()` or a `return()` runs | `VERSION_ECMASCRIPT` |
| 1.106 | A call stack that runs out is a `RangeError` | `VERSION_ECMASCRIPT` |
| 1.107 | The `next` method of a built-in iterator called on another kind of iterator | all versions |
| 1.108 | A Symbol on the left of `instanceof` | all versions |
| 1.109 | Unicode property escapes follow ECMA-262 | `VERSION_ECMASCRIPT` |
| 1.110 | Identifier characters are ID_Start and ID_Continue | `VERSION_ECMASCRIPT` |
| 1.111 | A sort comparator that returns -0 or NaN | all versions |
| 1.112 | A Symbol returned by a Java method | all versions |
| 1.113 | A hole of a JavaScript array converted to a Java array | all versions |
| 1.114 | `Symbol.prototype` and `%TypedArray%` sealed in a sealed scope | all versions |
| 1.115 | Parameters with both default values and patterns are initialized in order | `VERSION_ECMASCRIPT` |
| 1.116 | Interpreted frames with no line are left out of an error's position and stack | all versions |
| 2.1 | Packages and Maven coordinates renamed | all |
| 2.2 | Java 21 minimum; Android not supported | all |
| 2.3 | `VERSION_ECMASCRIPT` is the default language version | embeddings that do not set a version |
| 2.4 | A script that compiled mode falls back to interpreting is logged | all |
| 2.5 | Implementation limits and engine exceptions (string length, capture groups, and others) | all |
| 2.6 | Sixteen bug fixes taken from upstream Rhino | all |
| 2.7 | `jsc` compiles a script with a `for-in` loop | all |
| 2.8 | A compile spec numbers the first line 1 by default | all |
| 2.9 | A `ClassShutter` no longer blocks Java arrays of visible classes | all |

---

## 1. Changes of language behavior (under `VERSION_ECMASCRIPT` unless marked "all versions")

Code running under `VERSION_ES6` is not affected, except by the entries marked "all versions", which fix defects no
script can rely on. `VERSION_ECMASCRIPT` is the default (2.3): to keep the previous behavior, select `VERSION_ES6`.
Each gated change is also listed in the Javadoc of `Context.VERSION_ECMASCRIPT`, and every place in the engine that
implements one tests `isLatestEcmaScript()`.

Entries 1.17 to 1.62 were numbered 2.1 to 2.46 (the CHANGELOG uses these numbers) and applied to every version from
`VERSION_ES6` until plan G (2026-10-13), which restored the stock behavior under `VERSION_ES6`. In these entries,
"before" is the behavior under `VERSION_ES6` (stock Rhino) and "now" the one under `VERSION_ECMASCRIPT`.

### 1.1 Assignment to a `const` throws a TypeError

```js
const k = 1;
k = 2;       // VERSION_ES6: no effect (TypeError in a strict script or in a strict function with closures)
             // VERSION_ECMASCRIPT: TypeError: Assignment to constant variable "k".
```

- Covers every form of assignment: `=`, compound assignments (`+=`, …), `++`/`--`, destructuring
  (`[k] = [2]`, `({k} = o)`), and a `for-in/of` target (`for (k of a)`), in strict and sloppy code, interpreted and
  compiled.
- **Why:** a `const` creates a strict immutable binding, so changing it is a TypeError whatever the strictness of
  the code (ECMA-262 2026, §9.1.1.1.5 SetMutableBinding, step 2: "If the binding for N in envRec is a strict binding,
  set S to true").
- A `const` declared at the top level of a script is covered too, since it is a global lexical declaration (1.3).

### 1.2 Temporal dead zone (TDZ)

```js
function f() {
  g();             // VERSION_ES6: g returns undefined
  let x = 1;       // VERSION_ECMASCRIPT: ReferenceError: Cannot access "x" before initialization.
  function g() { return x; }
}
```

- Reading, writing, `typeof`, `++`/`--` or calling a `let`/`const` binding before its declaration has run throws a
  ReferenceError: textually before the declaration in the same function (`x; let x;`, `let x = x;`,
  `for (let a of a)`), or from a closure, a `with` statement or `eval` code that runs too early. Under
  `VERSION_ES6`, such a read gives `undefined` and a write succeeds.
- **Why:** a lexical binding is created uninitialized and only initialized when its declaration is evaluated
  (ECMA-262 2026, §9.1.1.1.6 GetBindingValue and §9.1.1.1.5 SetMutableBinding, step 3: "If the binding for N in
  envRec has not yet been initialized, throw a ReferenceError").
- **Cost:** none for `VERSION_ES6`. Under `VERSION_ECMASCRIPT`, references that can be proven safe at compile time
  (in the same function, after the declaration) are not checked; others are checked by one comparison. A function whose
  parameter list calls `eval`, or has a closure that names a parameter not initialized yet, keeps its variables by name.
- The bindings of a destructuring declaration (`let [a, b] = …`) are covered too (1.99), and so is a read that a
  `switch` clause reaches by jumping over a declaration (1.91).
- Plain assignments in eval code (`eval('x = 1'); let x;`) throw since 2026-11-25; its other references did before.
- Since 2026-11-25, so do an assignment to a global binding by a function of another script or of `new Function`, and
  the references to the bindings of a `for (let ...)` head by eval code and closures of its initializers, which
  resolved to a variable of the same name outside of the loop: `let x = 5; for (let x = (() => x)();;) break`.
- **Embedding note:** under `VERSION_ECMASCRIPT`, Java code that reads such a binding from a scope object before its
  declaration has run (`scope.get("x", scope)`) gets the internal marker `UniqueTag.UNINITIALIZED`.

### 1.2b Temporal dead zone of parameters

```js
function f(x = y, y) { return x; }
f();          // VERSION_ES6: undefined   VERSION_ECMASCRIPT: ReferenceError
function g(x = x) {}
g();          // VERSION_ES6: fine        VERSION_ECMASCRIPT: ReferenceError
```

- A default value may not read its own parameter or a later one: they are not initialized yet. A closure created in
  a default value and called later is not affected. Since 2026-11-25, nor may it assign them, or use them from eval
  code or a closure that it calls (`(a = eval('b'), b) => a`, `(a = (() => b)(), b) => a`).
  The same goes for the default values and the computed keys of patterns: `({a = b, b}) => a`, `({b = a}, a = 2) => b`.
- The order of the parameters is in 1.115.
- **Why:** ECMA-262 2026, §10.2.11 FunctionDeclarationInstantiation step 26 (IteratorBindingInitialization of the
  formals, in order).

### 1.3 Global lexical declarations

```js
// script 1                         // script 2, same scope
let x = 1;                          let x = 2;   // VERSION_ES6: fine (x becomes 2)
const c = 2;                                     // VERSION_ECMASCRIPT: SyntaxError: Identifier "x" has
"x" in globalThis;  // ES6: true                 //   already been declared.
                    // ECMASCRIPT: false
```

- The top-level `let`/`const` of a script are bindings of the global environment's declarative record (the
  `TopLevel` scope), shared by all the scripts run in that scope, and not properties of the global object:
  `globalThis.x`, `"x" in globalThis` and `Object.keys(globalThis)` do not see them; `x` does.
- Running a script that declares a `let`/`const` whose name is already a `let`/`const` of an earlier script, a
  `var` or function of an earlier script, or a non-configurable global (`undefined`, `NaN`, `Infinity`) throws a
  SyntaxError before the script runs; so does a `var` or function whose name is a global `let`/`const`.
- Assignment to a global `const` throws (1.1) and the temporal dead zone applies to global bindings (1.2).
- **Why:** ECMA-262 2026, §9.1.1.4 Global Environment Records and §16.1.7 GlobalDeclarationInstantiation.
- **Embedding notes:** Java code reads such a binding from the scope (`scope.get("x", scope)`,
  `ScriptableObject.getProperty(scope, "x")`), not from `scope.getGlobalThis()`. An application that runs the same
  script twice in one scope (a REPL re-running `let x = …`) gets a SyntaxError the second time. `let`/`const` in
  `eval` code are local to the eval code (1.5). With a custom top scope that is not a `TopLevel`, the declarations are
  made on that scope as before.
- A script that declares both `var`s or functions and a conflicting `let` creates none of them (1.11).

### 1.4 Declarations of eval code

```js
let x = 1;
(0, eval)("var x");                 // VERSION_ES6: fine   VERSION_ECMASCRIPT: SyntaxError
{ let y; { eval("var y"); } }       // VERSION_ES6: fine   VERSION_ECMASCRIPT: SyntaxError
function f() { let z; eval("var z"); }   // VERSION_ES6: fine   VERSION_ECMASCRIPT: SyntaxError at the call
```

- Sloppy eval code may not declare a `var` or function whose name is a `let`/`const` of a block between the eval
  and its variable scope, of the top level of the calling function, or (when its variable scope is the global one)
  a global lexical declaration. A catch parameter or a `with` object does not count.
- When eval code declares global functions and vars, it checks them all before creating any: a function whose name
  is a non-configurable global that is read-only or non-enumerable (`NaN`, `undefined`, …), or a new name on a
  non-extensible global object, throws a TypeError and declares nothing (before, a writable non-enumerable one was
  replaced, and a new name on a non-extensible global was dropped without an error). A function replacing a
  configurable global property redefines it as writable, enumerable and configurable (before, a read-only one was
  kept).
- **Why:** ECMA-262 2026, §19.2.1.3 EvalDeclarationInstantiation steps 3 and 10–11, §9.1.1.4.16
  CanDeclareGlobalFunction and §9.1.1.4.18 CreateGlobalFunctionBinding, §10.2.11 FunctionDeclarationInstantiation
  step 30 (the separate lexical environment of a non-strict function).

### 1.5 Lexical declarations of eval code

```js
eval("let a = 1; const b = 2;");
typeof a;                           // VERSION_ES6: "number"   VERSION_ECMASCRIPT: "undefined"
eval("typeof c; let c;");           // VERSION_ES6: "undefined"   VERSION_ECMASCRIPT: ReferenceError
eval("let d = 4; function f() { return d; }");
typeof d; f();                      // VERSION_ES6: "number", 4   VERSION_ECMASCRIPT: "undefined", 4
```

- The top-level `let`, `const` and `class` declarations of eval code (direct or indirect) belong to the eval code:
  they are in a block of their own, in their temporal dead zone until declared, and gone after the eval; its `var`s
  and functions still go to the caller's variable scope. Its functions close over the block: they are created at
  the start of the block and bound in the caller's variable scope, as Annex B hoists a block function. (`class` is a
  SyntaxError under `VERSION_ES6`, in eval code as elsewhere.)
- **Why:** ECMA-262 2026, §19.2.1.1 PerformEval step 16 (a new declarative environment for the lexical declarations).

### 1.6 Byte order of typed arrays

```js
new Uint8Array(new Uint16Array([1]).buffer)[0];   // VERSION_ES6: 0   VERSION_ECMASCRIPT: 1
```

- `Context.FEATURE_LITTLE_ENDIAN` is true by default under `VERSION_ECMASCRIPT`: the elements of typed arrays are
  stored little endian, the byte order of the platforms ECMAScript code is written for (and that test262 expects).
  A `ContextFactory` that overrides `hasFeature` still decides; `DataView` keeps its explicit `littleEndian`
  argument.
- **Why:** ECMA-262 2026, §25.1.3.17 RawBytesToNumeric and §25.1.3.18 NumericToRawBytes use the platform's
  byte order ([[LittleEndian]] is implementation-defined).

### 1.7 `\p` in a regexp without the `u` flag

```js
/\p{L}/.test("a");        // VERSION_ES6: true (property escape)   VERSION_ECMASCRIPT: false (matches "p{L}")
```

- Without the `u` (or `v`) flag, `\p` and `\P` are identity escapes that match the letters `p` and `P`; Rhino
  read them as Unicode property escapes in every mode.
- **Why:** ECMA-262 2026, Annex B.1.2 (IdentityEscape) and §22.2.1 (UnicodePropertyValueExpression only with
  [+UnicodeMode]).

### 1.8 Completion values of statements

```js
eval("1; if (true) {}");                   // VERSION_ES6: 1   VERSION_ECMASCRIPT: undefined
eval("6; try { 7; } finally { 8; }");      // VERSION_ES6: 8   VERSION_ECMASCRIPT: 7
```

- The value of a script or of `eval` code: `if`, loops, `switch`, `try` and `with` statements give `undefined`
  when their body produces no value, instead of keeping the previous statement's value; a `finally` block that
  completes normally no longer replaces the value. Function code is not affected.
- **Why:** ECMA-262 2026, §14 (UpdateEmpty in the evaluation of each statement), the ES2015 completion reform.

### 1.9 Destructuring in a `for-in` head

```js
for (var [k, v] in { ab: 1 }) print(k, v);   // VERSION_ES6: ab 1   VERSION_ECMASCRIPT: a b
```

- The pattern destructures the key, a string, like any other value; the JavaScript 1.7 `[key, value]` reading is
  kept for `VERSION_ES6` (`for each` and `for-of` are not affected).
- Any pattern is accepted (`for (var [a] in o)`, `for (var {length} in o)`); under `VERSION_ES6`, a pattern that is
  not an array of two elements is a SyntaxError.
- **Why:** ECMA-262 2026, §14.7.5 (ForIn/OfBodyEvaluation with a ForDeclaration or AssignmentPattern).

### 1.10 `let` as an identifier

```js
var let = 1;              // VERSION_ES6: SyntaxError   VERSION_ECMASCRIPT: a variable named let
if (a) let
x = 1;                    // VERSION_ES6: SyntaxError (let declaration)   VERSION_ECMASCRIPT: let; x = 1;
```

- In sloppy code, `let` is a keyword only where it starts a lexical declaration; elsewhere it is an identifier,
  and in a single-statement position (the body of `if`, loops, `with`, a label) a line terminator after `let` ends
  the statement. An escaped `l\u0065t` is always an identifier. `function let() {}` declares a function in sloppy
  code (before: a SyntaxError).
- **Why:** ECMA-262 2026, §14.3.1 (LexicalDeclaration), §14.5 (ExpressionStatement lookahead), §13.1
  (`let` is not a reserved word).

### 1.11 Global declaration instantiation

```js
var NaN;                  // VERSION_ES6: TypeError (redeclaration of const)   VERSION_ECMASCRIPT: allowed
// a script `let undefined; var x;`: VERSION_ES6 creates x then fails; VERSION_ECMASCRIPT fails before creating x
```

- The declarations of a script are validated before any of them is created; a `var` may name an existing
  non-writable global (`NaN`); a global function redefines a configurable property of the same name.
- **Why:** ECMA-262 2026, §16.1.7 (GlobalDeclarationInstantiation), §9.1.1.4.15–18.

### 1.12 Early errors

```js
f() &&= 1;                 // VERSION_ES6: ReferenceError at run time   VERSION_ECMASCRIPT: SyntaxError
"use strict"; delete x;    // VERSION_ES6: false, true or a TypeError   VERSION_ECMASCRIPT: SyntaxError
const x;                   // VERSION_ES6: x is undefined               VERSION_ECMASCRIPT: SyntaxError
l: { for (;;) continue l; } // VERSION_ES6: continues the loop          VERSION_ECMASCRIPT: SyntaxError
var r = 'g'; (function () { var r = 'l'; return eval?.('r'); })(); // VERSION_ES6: 'l'   VERSION_ECMASCRIPT: 'g'
```

- Code that the specification rejects with an early error no longer compiles: invalid assignment targets, strict
  mode restrictions (`delete` of an identifier, `eval++`, octal escapes), escaped keywords (any reserved word
  written with a Unicode escape, as `v\u0061r x`, except as a property name), a numeric literal
  directly followed by an identifier, `08n`, `const` without an initializer, declarations as the body of a
  label, `if`, `with` or a loop, a catch parameter redeclared by a lexical declaration, or a pattern
  catch parameter redeclared by a `var` of the block (`catch ([e]) { var e; }`), a function or a parameter named
  by a word that strict code reserves when the body of the function is strict
  (`function static() { "use strict"; }`, `function f(yield) { "use strict"; }`), `continue` to a label
  that is not a loop, a tagged template in an optional chain. The full list is in CHANGELOG_MONFLABS.md (plan
  1.10e).
- `eval?.()` and a tagged template on `eval` are indirect evals.
- Also (plan 1.10f): `let`/`const` redeclaring a parameter (`function f(p) { let p; }`), `yield` in the
  parameters of a generator or in a non-generator nested in one (strict code), `new.target` in an arrow function
  that is not inside a function.
- Also (plan 1.10g): an object or array literal containing a CoverInitializedName (`{ x = 1 }`) that is not an
  assignment pattern (`({ x = 1 }).y`, `[{ x = 1 }] + 1`).
- **Why:** ECMA-262 2026, the "Static Semantics: Early Errors" of §13–§14, §12.9.3 (numeric literals), §13.3.6.1
  (direct eval is a CallExpression only).

### 1.13 Annex B: RegExp patterns, calls as assignment targets

```js
/\xa/.test('\n');              // VERSION_ES6: true (\xa is \x0a)   VERSION_ECMASCRIPT: false (matches "xa")
/\0022/.test('\x12');          // VERSION_ES6: true (octal 22)       VERSION_ECMASCRIPT: false (\x02 then 2)
f() = 1;                       // VERSION_ES6: ReferenceError, f not called   VERSION_ECMASCRIPT: f called first
```

- RegExp patterns without the `u` flag follow the Annex B.1.2 grammar for incomplete hex escapes, class control
  letters and legacy octal escapes; a call as an assignment target is evaluated before the ReferenceError; Annex
  B.3.3 does not hoist a block function named by a destructured catch parameter; `for (var a = 0 in o)` is a
  SyntaxError in strict code.
- **Why:** ECMA-262 2026, B.1.2 (RegExp patterns), §13.15.1 (web-compat AssignmentTargetType), B.3.3, B.3.5.

### 1.14 `__proto__` in object literals, global vars shadowing Object.prototype

```js
Object.getPrototypeOf({ ['__proto__']: p }) === p;   // VERSION_ES6: true   VERSION_ECMASCRIPT: false (own property)
var toString; typeof toString;                       // VERSION_ES6: "function"   VERSION_ECMASCRIPT: "undefined"
```

- Only the non-computed, non-shorthand `__proto__: value` form sets the prototype. A global `var` is created
  unless the global object has the property itself or through a shared global it inherits from (Rhino's shared
  scopes keep working: `var x` in a per-request scope still sees the shared `x`); properties of Object.prototype
  no longer prevent the binding.
- **Why:** ECMA-262 2026, B.3.1 (`__proto__` property names), §9.1.1.4.17 (CreateGlobalVarBinding).

### 1.15 `for (async of ...)`

```js
for (async of []);   // VERSION_ES6: a for-of loop assigning to `async`   VERSION_ECMASCRIPT: SyntaxError
```

- The target of a for-of loop cannot be an unescaped, unparenthesized `async` (it would be ambiguous with an async
  arrow function); `for ((async) of [])`, `for (\u0061sync of [])` and `for await (async of [])` stay valid.
- **Why:** ECMA-262 2026, §14.7.5 (for-in, for-of and for-await statements: `[lookahead ≠ async of]`).

### 1.16 ZWNJ and ZWJ in identifiers

```js
var a‌b = 1; typeof ab;   // (a raw U+200C between a and b) VERSION_ES6: "number"   VERSION_ECMASCRIPT: "undefined"
```

- A raw ZERO WIDTH NON-JOINER or ZERO WIDTH JOINER in an identifier is one of its characters, as its `\u200C` or
  `\u200D` escape is; before, the lexer stripped it like any other format character (an ES3 rule), so `a‌b` was
  the identifier `ab`. The other format characters are not identifier parts (1.96).
- **Why:** ECMA-262 2026, §12.7 (Names and Keywords: `IdentifierPartChar` includes ZWNJ and ZWJ).

### 1.17 `const` in a loop body takes each iteration's value

```js
function f() {
  var r = [];
  for (var i = 0; i < 3; i++) { const c = i; r.push(c); }
  return r.join();
}
f();   // before: "0,0,0" (in functions without closures)   now: "0,1,2"
```

- **Why:** each evaluation of a `const` declaration initializes the binding (ECMA-262 2026, §14.3.1); the old
  behavior was JavaScript 1.x `const`, which ignored every evaluation but the first.

### 1.18 `for (const x of/in …)` initializes `x`

```js
function f() { var s = 0; for (const v of [1, 2, 3]) { s += v; } return s; }
f();   // before: NaN (v stayed undefined in functions without closures)   now: 6
```

- **Why:** the loop binding is initialized with each value (§14.7.5.7 ForIn/OfBodyEvaluation).

### 1.19 `let`/`const` loop heads create a binding per iteration

```js
var fs = [];
for (let i = 0; i < 3; i++) { fs.push(function () { return i; }); }
fs.map(function (f) { return f(); });   // before: [3, 3, 3]   now: [0, 1, 2]
```

- Applies to `for (let …; …; …)`, `for (let/const … in …)` and `for (let/const … of …)`.
- **Why:** §14.7.4.4 CreatePerIterationEnvironment and §14.7.5.7 ForIn/OfBodyEvaluation.
- **Performance:** only loops whose bindings live in a scope object (functions that create closures, and scripts)
  copy the scope once per iteration; other loops are unchanged.

### 1.20 Assignment to a block-level `const`

```js
function f() { { const k = 1; (function () {}); k = 2; return k; } }
f();   // before: 2 (the assignment succeeded)   now: TypeError (see 1.1)
```

- Before, a `const` declared in a block of a function with closures (or of a script) was stored as an ordinary
  variable, so assigning to it succeeded; every other `const` ignored the assignment. Under `VERSION_ECMASCRIPT`,
  every `const` is a binding of its block and the assignment throws (see 1.1).

### 1.21 `let x;` in a loop body is `undefined` on each iteration

```js
function f() {
  var r = [];
  for (var i = 0; i < 2; i++) { let x; if (i == 0) x = 1; r.push(x); }
  return r.join();
}
f();   // before: "1,1" (in functions without closures)   now: "1,"
```

- **Why:** a `let` declaration without an initializer initializes the binding to `undefined` each time it is
  evaluated (§14.3.1).

### 1.22 `this` of strict functions

```js
"use strict";
function f() { return typeof this; }
f();            // before: "object"   now: "undefined" (this === undefined was already true)
f.call(1);      // before: "object"   now: "number" (call/apply no longer box a primitive this)
```

- **Why:** in strict code, `this` is not coerced (ECMA-262 2026, §10.2.1.2 OrdinaryCallBindThis). A non-strict
  function still receives an object. A strict getter or method called on a primitive (`(5).x`, `"s".m()`) receives
  the primitive too (1.69, 1.81), and so does a strict function bound to a primitive with `bind`, called with
  `Reflect.apply(f, 1, [])`, or given a primitive `thisArg` by a callback method of Array, the typed arrays or `Map`
  (`[1].map(f, 1)`, `Array.from(a, f, 1)`): `typeof this` is `"number"` there (before: `"object"`). A `null`
  `thisArg` reaches a strict callback as `null`, and `%TypedArray%.from` accepts a primitive `thisArg` (before: a
  TypeError).

### 1.23 `caller` of strict functions throws

```js
(function () { "use strict"; function s() {} s.caller; })();   // before: undefined   now: TypeError
Math.max.caller;                                                // before: undefined   now: TypeError
```

- **Why:** `Function.prototype.caller` is a throwing accessor and strict functions have no own `caller` (§10.2.4
  AddRestrictedFunctionProperties, §17.1 Forbidden Extensions). Non-strict functions still answer `undefined`
  (their caller is not tracked). Bound functions no longer have an own throwing `caller` property (the prototype's applies).
- The `arguments` accessor of `Function.prototype` follows the same rule (plan 1.2c): reading or writing
  `f.arguments` is a TypeError when `f` is strict or built-in (before: `null` unless the strict function was running).

### 1.24 Bound functions

```js
var t = Object.defineProperty(function () {}, "name", { value: "target" });
t.bind().name;                                   // before: "bound "   now: "bound target"
(function () { "use strict"; return function () { return this; }.bind()(); })();   // before: null   now: undefined
```

- **Why:** §20.2.3.2 Function.prototype.bind reads the target's `name` property when binding, and a bound `this` of
  `undefined` stays `undefined` for a strict target.

### 1.25 The `arguments` object

```js
function f(x) { Object.defineProperty(arguments, "0", { configurable: false }); x = 7; return arguments[0]; }
f(1);   // before: the property became non-writable and non-enumerable (still 7)   now: 7, and writable and enumerable
function g(x, ...rest) { x = 2; return arguments[0]; }
g(1);   // before: 2   now: 1 (a rest parameter makes arguments unmapped)
```

- `Object.defineProperty` on an index keeps the attributes it does not mention; making it non-writable or an
  accessor, or deleting it, ends its link with the parameter (before, some of these threw "Cannot change the value
  of attribute" or kept the link). Functions with a rest parameter, like those with default values, get an unmapped
  `arguments` object.
- A destructured parameter, like a default value or a rest parameter, makes `arguments` unmapped.
- **Why:** ECMA-262 2026, §10.4.4 Arguments Exotic Objects and §10.2.11 FunctionDeclarationInstantiation step 18.

### 1.26 Early errors of parameter lists

```js
function f(a = 0, a) {}                 // before: accepted   now: SyntaxError (duplicate in a non-simple list)
function g(a, a) { "use strict"; }      // before: accepted   now: SyntaxError (the body makes it strict)
({ m(a, a) {} });                       // before: accepted   now: SyntaxError (methods)
function eval() { "use strict"; }       // before: accepted   now: SyntaxError
function h([a]) { "use strict"; }       // before: accepted   now: SyntaxError ("use strict" with a pattern)
new Function("'use strict'; eval = 1"); // before: InternalError   now: SyntaxError
```

- A `"use strict"` directive applies to the function's own name and parameter list, which are checked once the body
  is parsed. Duplicate parameter names stay allowed only in a non-strict function (or generator) with a simple
  parameter list.
- **Why:** ECMA-262 2026, §15.2.1 (FunctionDeclaration early errors), §15.4.1 (methods: UniqueFormalParameters) and
  §13.15.1 (strict assignment to `eval`/`arguments`).

### 1.27 `Function.prototype.toString`

```js
({ get f() {} }).__lookupGetter__("f").toString();  // before: "f() {}"          now: "get f() {}"
({ *g() {} }).g.toString();                         // before: "() {}"           now: "*g() {}"
String(Function("a", "return a"));     // before: "function anonymous(a) {return a\n}"
                                       // now:    "function anonymous(a\n) {\nreturn a\n}"
Function.prototype.toString.call(new Proxy(function () {}, {}));   // before: TypeError   now: "function () { [native code] }"
Object.getOwnPropertySymbols(Map.prototype).length;               // before: 3 (an internal "[Symbol.getSize]")   now: 2
```

- The source text of a method, getter or setter starts at its key, including `get`, `set`, `*` and computed keys.
- The `Function` and `GeneratorFunction` constructors build their source as the spec does: a line feed ends the
  parameters, and the body sits between two line feeds. Line numbers reported for errors in such a function's body
  are 2 higher than before (the body starts on line 3 of the generated source). The generator prefix is `function*`.
- A callable proxy gives a NativeFunction string. A built-in whose name is not an identifier (`RegExp`'s `$*`, a
  bound function: before `function bound f() {…}`, now `function () {…}`) leaves the name out of its source text.
- `Map.prototype` and `Set.prototype` no longer have an own, internal `[Symbol.getSize]` symbol property.
- **Why:** ECMA-262 2026, §20.2.3.5 Function.prototype.toString (source text of a MethodDefinition, NativeFunction
  syntax) and §20.2.1.1.1 CreateDynamicFunction; §24.1.3 (the properties of `Map.prototype`).

### 1.28 Eval code

```js
function f(a = eval("var a = 1")) {}
f();                                 // before: fine   now: SyntaxError (also "var arguments")
"use strict";
(0, eval)("var static = 1");         // before: SyntaxError (strict)   now: fine, a global var
```

- A sloppy direct eval in a parameter list may not declare a `var` or function named like a parameter or
  `arguments` (not `arguments` for an arrow function, which has none): they share the parameters' environment. This
  now applies to arrow functions too.
- An indirect eval is never strict mode code, even when called from strict code (before, it inherited the caller's
  strictness, and its `var`s did not reach the global object). That holds at run time too: called from a strict
  script, `(0, eval)("o.a = 2")` on a frozen `o` is silent (before: a TypeError), and eval code with its own
  `"use strict"` called from sloppy code throws there (before: silent).
- **Why:** ECMA-262 2026, §10.2.11 FunctionDeclarationInstantiation step 20, §19.2.1.3 EvalDeclarationInstantiation
  step 3 and §19.2.1.1 PerformEval steps 12–13.

### 1.29 Array destructuring follows the iterator protocol

```js
var [a] = { 0: 1, length: 1 };    // before: a is 1         now: TypeError (not iterable)
var [b, , c] = new Set([1, 2, 3]); // before: undefined      now: b is 1, c is 3
var x = 5; var [x = 1] = [];       // before: x stays 5      now: x is 1
function f([p, , q]) {} f([1, 2, 3]);  // before: q was 2    now: q is 3
```

- Array patterns (declarations, assignments, parameters, `catch`, `for` heads) get an iterator from the value,
  step it once per element or hole, collect the rest for a rest element, and close it (`return()`) when the
  pattern is done before the iterator. A value that is not iterable is a TypeError. Plain arrays are still read by
  index when that is not observable (the original `Array.prototype[Symbol.iterator]` and
  `%ArrayIteratorPrototype%.next`).
- A default value applies when the element is `undefined`, whatever the target held before.
- The array iterator (`values()`, `for-of`, spread) reads a hole through the prototype chain, like `a[i]` (before,
  it gave `undefined` even when `Array.prototype` had that index).
- **Why:** ECMA-262 2026, §8.6.2 IteratorBindingInitialization and §13.15.5.5 IteratorDestructuringAssignmentEvaluation.
- When a default value or a target throws (or a generator is returned from inside the pattern), the iterator is
  closed too; an error of its `return()` does not replace the error being thrown.

### 1.30 Object patterns and default names

```js
var {} = null;                       // before: fine           now: TypeError
var [f = function () {}] = [];       // before: f.name is ""   now: "f"
```

- An object pattern throws a TypeError when the value is `null` or `undefined`, also when it
  is empty or reads no property.
- An anonymous function, generator or arrow function given as the default value of a binding in a pattern is named
  after that binding, as `var f = function () {}` already was.
- In assignment patterns, a property target (`o.p`, `o[k]`) is evaluated before the value it receives is read (the
  iterator stepped, the source property read), and computed keys are evaluated in order, each right before its
  property (before, all computed keys were evaluated first). `[o.p = 1] = …` and `{ a: o.p = 1 } = …` are accepted
  (before: SyntaxError).
- **Why:** ECMA-262 2026, §8.6.2 BindingInitialization (RequireObjectCoercible), §8.6.3 KeyedBindingInitialization
  (NamedEvaluation of the initializer) and §13.15.5 DestructuringAssignmentEvaluation (order of evaluation).

### 1.31 `for-of` closes its iterator

```js
for (var x of iterable) break;   // before: iterable's iterator was left open   now: its return() is called
```

- A `for-of` loop left before its iterator is done (`break`, `continue` to an outer loop, `return`, a throw, a
  generator's `return()`) calls the iterator's `return()`. After a jump, an error of `return()` (or a result that
  is not an object) propagates; after a throw, the throw wins. `next` is read once, when the loop starts, and a
  result of `next()` that is not an object is a TypeError (before, it was converted to an object).
- **Why:** ECMA-262 2026, §14.7.5.7 ForIn/OfBodyEvaluation and §7.4.11 IteratorClose.

### 1.32 Early errors of object literals and functions

```js
({ get a(x) {} });                 // before: accepted   now: SyntaxError (a getter has no parameters)
({ set a() {} });                  // before: accepted   now: SyntaxError (a setter has exactly one)
function f(...rest = []) {}        // before: accepted   now: SyntaxError
({ __proto__: a, __proto__: b });  // before: accepted   now: SyntaxError (still valid as a pattern)
({ g\u0065t m() {} });             // before: a getter   now: SyntaxError
"use strict"; public = 1;          // before: ReferenceError at runtime   now: SyntaxError
```

- A `"use strict"` directive now also applies to the token right after it, which was read before
  the directive took effect; words reserved in strict code (`public`, `static`, `implements`, …) are rejected there
  like everywhere else in strict code.
- `in` is allowed in a computed property name inside a `for` head (`for (o = { ['x' in y]: 1 }; ; )`).
- Only an anonymous function written as a property value (`{ k: function () {} }`, also parenthesized) is named after
  its key; before, any anonymous function used as a value was renamed, e.g. `var f = (0, function () {});
  ({ x: f }); f.name` gave `"x"`, now `""`.
- **Why:** ECMA-262 2026, §15.4.1 (MethodDefinition early errors), §15.1.1 (FormalParameters), §B.3.1 (duplicate
  `__proto__`), §12.7.2 (escaped keywords), §11.2.2 (directive prologues).

### 1.33 `yield`

```js
var yield = 1;                               // before: SyntaxError   now: fine (non-strict code)
function f() { yield 1; }                    // before: a JavaScript 1.7 generator   now: SyntaxError
function* g() { var a = [yield 1, 2]; }      // before: a was [x]   now: [x, 2]
function* h() { yield\n* 1 }                // before: yield* 1   now: SyntaxError
```

- Outside generator functions, in non-strict code, `yield` is an identifier; a function that is
  not a `function*` is no longer made a (legacy) generator by a `yield` (versions 1.7 and 1.8 keep them). The
  operand of `yield` is an AssignmentExpression, so a comma after it ends it; `yield` may be an argument
  (`f(yield)`) or follow a comma. `yield*` must be on one line. The `prototype` of a generator function has no
  `constructor`.
- A script with a generator whose `yield` the class compiler cannot handle (inside a call or an object literal) is
  run by the interpreter instead (`Context.compileImpl`).
- The destructured parameters of a generator are bound when it is called, like its default values already were: a
  pattern that cannot be destructured throws at the call (before, at the first `next()`). Their iterators are not
  closed when a default or a target throws (the prologue of a compiled generator holds no `try`).
- **Why:** ECMA-262 2026, §15.5 (Generator Function Definitions), §13.1.1 (`yield` as an IdentifierReference),
  §10.2.11 FunctionDeclarationInstantiation.

### 1.34 Names of functions and classes in default values

```js
function f(g = function () {}) { return g.name; }   // before: ""   now: "g"
var [h = () => 1] = []; h.name;                      // before: ""   now: "h"
```

- An anonymous function, arrow function, generator or class that is the default value of a
  parameter or of a destructuring target is named after the binding, like one assigned to a variable already was.
- **Why:** ECMA-262 2026, §8.6.3 (IsAnonymousFunctionDefinition, NamedEvaluation in SingleNameBinding and
  AssignmentElement initializers).

### 1.35 Getters and setters have no `prototype` property

```js
var d = Object.getOwnPropertyDescriptor({ get a() { return 1; } }, "a");
"prototype" in d.get;   // before: true   now: false
d.get.hasOwnProperty("prototype");   // before: true   now: false (`new d.get()` is a TypeError in both)
```

- The getters and setters of object literals (and classes) are method definitions: they have
  no `prototype` property, like the methods of an object literal, which already had none. They already were not
  constructors.
- **Why:** ECMA-262 2026, §15.4.4 (MethodDefinition: DefineMethodProperty without MakeConstructor).

### 1.36 Legacy static properties of RegExp read through another object

```js
var F = Object.setPrototypeOf(function () {}, RegExp);
F.lastMatch;   // before: the last match   now: TypeError
```

- The legacy static properties `RegExp.input` (`$_`), `lastMatch` (`$&`), `lastParen` (`$+`),
  `leftContext`, `rightContext` and `$1`–`$9` are read (and `input` written) only on `RegExp` itself, not through
  an object inheriting from it, such as a class extending `RegExp`. `RegExp.multiline` (`$*`) is not affected.
- **Why:** ECMA-262 Annex B proposal "Legacy RegExp features" (GetLegacyRegExpStaticProperty), tested by test262.

### 1.37 The name of a function expression is immutable

```js
var f = function g() { g = 1; return typeof g; };
f();   // before: "number"   now: "function" (in strict code: TypeError)
var h = function k() { return function () { k = null; }; };   // JavaScript 1.x: this.k = null
```

- Inside a named function expression, assigning its name (directly, from a nested function or
  from eval code) has no effect, and throws a TypeError in strict code; so do `++` and `--`
  (`(function g() { g++; return typeof g; })()` is `"function"`; before: `"number"`). A parameter or a declaration
  of the same name in the function still makes it an ordinary variable, and so does a `var` or a function that
  sloppy eval code declares with that name (`(function g() { eval("var g"); return typeof g; })()` is
  `"undefined"`; before: `"function"`). In a `with` statement, the name reaches a property of the object first:
  `with (o) { g = 5 }` stores `o.g` when `o` has a `g`.
- `name = null` where `name` is the name of an enclosing function is an ordinary assignment
  (JavaScript 1.x rewrote it as `this.name = null`).
- A function compiled by `Context.compileFunction` (e.g. an event handler of an embedding) keeps both JavaScript 1.x
  behaviors: its name is a mutable variable, and `name = null` stores `this.name`.
- **Why:** ECMA-262 2026, §15.2.5 InstantiateOrdinaryFunctionExpression (CreateImmutableBinding of the name).

### 1.38 `Object.defineProperty` on a non-configurable property

```js
var o = Object.defineProperty({}, "x", { value: 1, writable: true, enumerable: true });
Object.defineProperty(o, "x", { value: 2 });   // before: TypeError   now: o.x is 2
```

- Redefining a non-configurable property with a descriptor that does not mention `enumerable` no
  longer throws "Cannot change the enumerable attribute".
- **Why:** ECMA-262 2026, §10.1.6.3 ValidateAndApplyPropertyDescriptor step 5.b (compares [[Enumerable]] only when
  the descriptor has one).

### 1.39 Typed arrays as exotic objects

```js
var ta = new Int8Array(2);
Reflect.ownKeys(ta);                          // before: []   now: ["0", "1"]
Object.getOwnPropertyDescriptor(ta, "0");     // before: undefined   now: {value: 0, writable, enumerable, configurable}
"use strict"; delete ta[0];                   // before: false   now: TypeError
Object.defineProperty(ta, "0", {configurable: false});   // before: fine (no effect)   now: TypeError
ta["-0"];                                     // before: from the prototype   now: undefined
Object.create(ta)[0] = 1;                     // before: set ta[0]   now: an own property of the new object
```

- The elements of a typed array behave as specified for its internal methods: canonical numeric keys
  that are not valid indexes are absent without consulting the prototype chain; the elements are listed by
  `Reflect.ownKeys` and have descriptors; they cannot be deleted, made non-configurable, non-enumerable, read-only or
  accessors.
- **Why:** ECMA-262 2026, §10.4.5 TypedArray Exotic Objects.

### 1.40 Reflect.set and proxies

```js
Reflect.set(Object.freeze({x: 1}), "x", 2);       // before: true   now: false
Reflect.set({}, "x", 1, "receiver");              // before: TypeError   now: false
var p = new Proxy({}, { set() { return false; } });
(function () { "use strict"; p.x = 1; })();        // before: fine   now: TypeError
var q = new Proxy({}, { getOwnPropertyDescriptor() { return { value: 1, configurable: false }; } });
Object.getOwnPropertyDescriptor(q, "x");          // before: a descriptor   now: TypeError (invariant)
```

- `Reflect.set` returns false when the assignment fails, and accepts a receiver that is not an object.
  Proxies check the invariants of their `set` and `getOwnPropertyDescriptor` traps; a failed assignment through a
  proxy throws in strict code; a proxy in a prototype chain handles a lookup itself (its `getPrototypeOf` trap is not
  called by `in` or an assignment).
- Likewise for deleting, defining and changing the prototype: `Reflect.deleteProperty`, `Reflect.defineProperty`
  and `Reflect.setPrototypeOf` return the result of the proxy's trap (or target), `delete` (strict code),
  `Object.defineProperty` and `Object.setPrototypeOf` throw when it is false, and invariant violations of these
  traps throw a TypeError (before, `Reflect.defineProperty` returned false for any error). A proxy without a `get`
  trap calls the target's getters with the proxy as `this` (before, the target).
- **Why:** ECMA-262 2026, §10.1.9 [[Set]], §10.5 (proxy internal methods), §28.1 (Reflect).

### 1.41 String methods and the symbols of primitives

```js
Number.prototype[Symbol.match] = function () { return "custom"; };
"a1b".match(1);          // before: "custom"   now: ["1"] (1 is converted to the string "1")
```

- `String.prototype.match`, `matchAll`, `replace`, `replaceAll`, `search` and `split` use the
  `Symbol.match`/`matchAll`/`replace`/`search`/`split` method of their argument only when it is an object.
- **Why:** ECMA-262 2025 and later, §22.1.3 (the "If regexp is an Object" steps).

### 1.42 Array methods on frozen objects

```js
Object.freeze([1]).push(2);                    // before: 2 (nothing changed)   now: TypeError
Array.prototype.pop.call("abc");               // before: "c"   now: TypeError (length is read-only)
```

- The Array methods that write (`push`, `pop`, `shift`, `unshift`, `splice`, `reverse`,
  `fill`, `copyWithin`, …) throw a TypeError when an element or the length cannot be written or deleted.
- **Why:** ECMA-262 2026, §23.1.3 (the methods use Set(O, P, V, true) and DeletePropertyOrThrow).

### 1.43 Object.prototype residuals and Date setters

```js
var d = new Date(NaN); d.setDate({ valueOf() { d.setTime(0); return 1; } });
d.getTime();                                       // before: NaN   now: 0 (an invalid date is left unchanged)
Object.prototype.__defineGetter__.call(Object.freeze({}), "x", f);   // before: ignored   now: TypeError
delete Math[Symbol.toStringTag]; Object.prototype.toString.call(Math);  // before: "[object Math]"   now: "[object Object]"
```

- A Date setter does not store a new value when the date was invalid before its arguments were
  converted.
- `__defineGetter__` and `__defineSetter__` define the accessor with DefinePropertyOrThrow (a
  TypeError on a frozen or non-extensible object) and convert `this` with ToObject; `__lookupGetter__`/`Setter__`
  use the [[GetOwnProperty]] of each object; `hasOwnProperty`, `propertyIsEnumerable` and `isPrototypeOf` follow
  the order of their spec steps; `Object.prototype.toString` gives `Object` for a standard object whose
  `Symbol.toStringTag` was removed (before, its class name); a proxy of an array is `Array` in both versions.
- The time value of a Date is an integer that is never `-0` (`Object.is(new Date(-0.5).getTime(), -0)`: before
  true, now false); `Date.parse("-000000-01-01T00:00:00Z")` is `NaN` (before, the time of year 0); MakeTime adds
  its terms in the order of the specification (`Date.UTC(1970, 0, 1, 80063993375, 29, 1, -288230376151711740)`:
  before 29248, now 29312).
- **Why:** ECMA-262 2026, §21.4.4 (Date setters), §20.1.3 (Object.prototype), Annex B.2.2.

### 1.44 JSON revivers and replacers, Object.hasOwn, Object.assign

```js
JSON.parse("[1]", function (k, v) { return typeof k; });     // before: "string" for "", "number" for 0   now: "string"
JSON.stringify([1], (k, v) => typeof k === "number" ? 2 : v); // before: "[2]"   now: "[1]"
Object.assign({ get a() {} }, { a: 2 });                      // before: ignored   now: TypeError
```

- The keys passed to a `JSON.parse` reviver and a `JSON.stringify` replacer are always strings;
  a revived value is defined with CreateDataProperty (it replaces a read-only configurable property, before ignored);
  the replacer gets `undefined` for a property deleted while serializing; `Object.assign` throws a TypeError when a
  target property cannot be written (before, only for a read-only data property or a non-extensible plain object: an
  accessor without a setter and a frozen array were ignored); `Object.hasOwn` converts its first argument before the
  key.
- `JSON.stringify` treats a proxy of an array as an array; `Date.prototype.toJSON` no longer throws when
  `toISOString` returns an object.
- **Why:** ECMA-262 2026, §25.5.1 (JSON.parse), §25.5.2 (JSON.stringify), §20.1.2.1 (Object.assign), §20.1.2.13
  (Object.hasOwn), §21.4.4.37 (Date.prototype.toJSON).

### 1.45 Array methods and species

```js
Array.prototype.toString.call({ join() { return "x"; } });   // before: ""   now: "x"
Array.prototype.push.call({ length: 2 ** 53 - 1 }, 1);       // before: length becomes 2^53   now: TypeError
Reflect.has([1], "0");                                        // before: false   now: true
```

- `Array.prototype.toString` calls `this.join` (or Object.prototype.toString); `push` throws a
  TypeError past 2^53−1; an assignment to an array's `length` converts the value before the writability check;
  ArraySpeciesCreate sees through proxies; `Object.prototype.toString` of a non-array proxy is `[object Object]` or
  `[object Function]` (before, the class of the target).
- `flat`/`flatMap` no longer write `length` on the result at the end; `splice()` with no argument reads
  and writes `length`; `reverse`, `splice`, `shift`, `unshift` and `flat` call HasProperty before Get, also for the elements they move; a generic Array method applied
  to a typed array (`Array.prototype.forEach.call(ta, f)`) skips the indexes out of bounds after a resize;
  `Reflect.has` converts its key (index keys given as strings are found).
- **Why:** ECMA-262 2026, §23.1.3 (Array.prototype), §10.4.2.3 (ArraySpeciesCreate), §10.4.2.4 (ArraySetLength),
  §28.1.9 (Reflect.has), §20.1.3.6 (Object.prototype.toString).

### 1.46 Promise combinators, IsRegExp, ToPrimitive and null

```js
Promise.allSettled([Promise.reject(1)]);    // before: status " rejected"   now: status "rejected"
"a".startsWith({ [Symbol.match]: true });   // before: false   now: TypeError
"x".indexOf({ valueOf() { return null; }, toString: null });   // before: TypeError   now: -1 (searches "null")
```

- `Promise.all`/`allSettled`/`any`/`race` read `C.resolve` before the iterator and reject (instead of
  throwing) when the iterator's `return` method is not callable; the iterators of the built-ins read `return` when
  they are closed; an abrupt `then` getter rejects the promise.
- The built-ins that consume an iterable (`new Set(it)`, `new Map(it)`, `WeakSet`, `WeakMap`, `Array.from`,
  `Object.fromEntries`, the typed array constructors and `from`, `Object.groupBy`, `Map.groupBy`) do not call the
  iterator's `return` method once it is exhausted, or once its `next` has thrown (before: `next, next, RETURN`).
- `startsWith`/`endsWith`/`includes` throw a TypeError for any object whose `Symbol.match` is
  truthy; `null` returned by `valueOf`/`toString` is a valid primitive for ToPrimitive.
- The `length` of a bound function is computed from the target's own `length` property (a
  redefined `length` is honored; before, the declared arity was used).
- **Why:** ECMA-262 2026, §27.2.4 (Promise combinators), §7.4.11 (IteratorClose), §7.2.6 (IsRegExp), §7.1.1.1
  (OrdinaryToPrimitive), §20.2.3.2 (Function.prototype.bind).

### 1.47 Array length truncation, Object.prototype, String indexes

```js
var a = [0, 1, 2]; Object.defineProperty(a, "1", { configurable: false });
a.length = 0;                               // before: length 0   now: length 2 (TypeError in strict mode)
Object.setPrototypeOf(Object.prototype, Object.create(null)); // before: allowed   now: TypeError
"use strict"; new String("ab")[0] = "x";     // before: ignored   now: TypeError
```

- Truncating an array stops at a non-configurable element; an index cannot be defined at or
  above a read-only `length`, nor assigned (`a[1] = 2` is ignored, a TypeError in strict code; before: stored, and
  the length grew); an assignment that would add an element to an array that is not extensible, above its length
  or in a hole, is a TypeError in strict code and ignored otherwise (before: ignored above the length, stored in a
  hole); the prototype of `Object.prototype` cannot be changed; assigning an index of a String
  object throws in strict mode, also from `Object.assign` (`Object.assign("a", [1])`); the `__proto__`
  getter throws for `undefined`/`null`; a setter-only accessor's descriptor has `get: undefined`.
- **Why:** ECMA-262 2026, §10.4.2 (Array exotic objects), §10.4.7 (immutable prototype exotic objects), §10.4.3
  (String exotic objects), §20.1.2.1 (Object.assign), §20.1.3.8.1 (`__proto__`).

### 1.48 Set methods, BigInt.asIntN, Error prototypes

```js
new Set([1]).symmetricDifference({ size: 1, has() { throw 0; }, keys() { /* ... */ } });  // before: throws 0
BigInt.asIntN(8, 1);                                    // before: 1n   now: TypeError
Object.prototype.toString.call(TypeError.prototype);    // before: "[object Error]"   now: "[object Object]"
```

- The Set methods read `size`, `has` and `keys` in the spec's order, use the `keys()` iterator
  directly and no longer call `has` in `symmetricDifference`; `BigInt.asIntN`/`asUintN` reject Numbers.
- `TypeError.prototype` and the other NativeError prototypes are plain objects (no
  `[[ErrorData]]`); `Date.prototype[Symbol.toPrimitive]` is read-only.
- **Why:** ECMA-262 2026, §24.2.4 (Set.prototype), §21.2.2.1 (BigInt.asIntN), §20.5.6.3 (NativeError
  prototypes), §21.4.4.45 (Date.prototype[@@toPrimitive]).

### 1.49 Typed array constructors and conversions

```js
new Int8Array(true).length;            // before: Error "invalid argument"   now: 1 (a length of -1: RangeError in both)
new BigInt64Array([1]);                // before: BigInt64Array [1n]   now: TypeError (1 is a Number)
Float64Array.from([, 1])[0];           // before: 0   now: NaN
```

- The typed array constructors use ToIndex for a primitive length; BigInt typed arrays and DataView's
  BigInt setters reject Numbers; `%TypedArray%.from` uses the iterator of arrays too; `set` accepts a primitive
  source (ToObject); `toReversed`/`toSorted`/`with` throw for a detached array; `with(i)` without a value stores
  `undefined` converted (NaN in a float array; before, 0).
- **Why:** ECMA-262 2026, §23.2.5.1 (TypedArray), §23.2.2.1 (%TypedArray%.from), §7.1.13 (ToBigInt), §23.2.3
  (%TypedArray%.prototype).

### 1.50 RegExp.prototype, constructor and patterns

```js
Object.prototype.toString.call(RegExp.prototype);   // before: "[object RegExp]"   now: "[object Object]"
RegExp.prototype.global;                            // before: false   now: undefined
new RegExp("x{1}{1,}");                             // before: a regexp   now: SyntaxError
new RegExp("").source;                              // before: ""   now: "(?:)"
```

- `RegExp.prototype` is a plain object, its flag getters give `undefined` and `exec` throws
  on it; `flags` lists `dgimsuvy` in this order; the constructor uses `Symbol.match` and the `source`/`flags` of
  regexp-like objects; `toString` is generic; a braced quantifier after a quantifier is a SyntaxError; quantifier
  bounds above 65535 are accepted; a negative `lastIndex` is 0; `source` escapes line terminators and gives
  `"(?:)"` for an empty pattern.
- Format-control characters stay in regexp literals.
- **Why:** ECMA-262 2026, §22.2.6 (RegExp.prototype), §22.2.4.1 (RegExp), §22.2.6.13.1 (EscapeRegExpPattern),
  Annex B.1.2 (InvalidBracedQuantifier), §12.1 (format-control characters).

### 1.51 Logical and compound assignment, setter-less accessors, `with`

```js
var o = {}; Object.defineProperty(o, "p", { value: 0, writable: false });
o.p &&= 1;                                  // before: TypeError (strict) or a write   now: 0, no write
"use strict"; Object.defineProperty(o, "q", { get() {}, set: undefined }); o.q = 1;   // before: ignored   now: TypeError
with ({ v: 1, [Symbol.unscopables]: { v: true } }) v;   // before: 1   now: the outer v
null[{ toString() { return "k"; } }];       // before: message with "k"   now: message with "[object Object]"
```

- Logical assignment does not write when it short-circuits; an accessor with `set: undefined` has no setter
  (TypeError in strict mode); compound and logical assignments and `++`/`--` convert an object key once; strict assignments to a
  deleted global binding throw a ReferenceError; `with` honors `Symbol.unscopables` and checks the binding again;
  the TypeError for a null or undefined base does not call the key's `toString`.
- **Why:** ECMA-262 2026, §13.15.2 (assignment operators), §10.1.9.2 (OrdinarySetWithOwnDescriptor), §9.1.1.2
  (Object Environment Records), §13.3.2.1 (property accessors).

### 1.52 `instanceof`, arrow covers, `eval(...)`, object rest

```js
1 instanceof Math;                          // before: false   now: TypeError (not callable, no @@hasInstance)
0 instanceof { [Symbol.hasInstance]: v => v === 0 };   // before: false   now: true
var f = ({ x = 1 }) => x;                   // before: SyntaxError   now: an arrow function
var { 1.5: a } = { 1: "one", "1.5": "onefive" };       // before: "one"   now: "onefive"
```

- `instanceof` calls `Symbol.hasInstance` for primitives too and rejects a right operand that is not callable and
  has no `Symbol.hasInstance`; arrow parameters may use CoverInitializedName; `eval(...args)` is a direct eval; a
  multi-line comment with a line terminator ends a statement for ASI; object rest and spread of a Proxy use
  CopyDataProperties; numeric and BigInt keys of an object pattern are converted to strings and excluded from the
  rest; a symbol computed key of a rest pattern is excluded (interpreted mode threw); `in` is allowed inside
  brackets and braces in a `for` head; in strict code, `eval` and `arguments` as destructuring targets are an early
  SyntaxError.
- **Why:** ECMA-262 2026, §13.10.2 (InstanceofOperator), §15.3 (ArrowParameters cover grammar), §19.2.1.1
  (direct eval), §12.4 (comments), §8.6.3 (rest bindings), §7.3.25 (CopyDataProperties).

### 1.53 Generator methods, `>>>` with BigInt, `finally` in compiled code

```js
({ *g() {} }).g.hasOwnProperty('prototype'); // before: false (inherited)   now: true, inheriting %GeneratorPrototype%
0n >>> { [Symbol.toPrimitive]() { throw 'mine'; } };   // before: TypeError   now: throws 'mine'
function f() { try { return 1; } catch (e) {} finally { n++; throw 'f'; } }   // compiled: before n += 2, now n += 1
```

- A generator method has an own `prototype` property; both operands of `>>>` are converted (ToNumeric) before a BigInt
  operand throws; in compiled mode, an exception thrown by a `finally` block inlined for a `return` (or
  `break`/`continue`) in a `try` with a `catch` no longer runs the `finally` block again, and a `try` whose block
  ends with an unreachable `return` keeps covering its `catch` block with the `finally`. Under `VERSION_ES6`, the
  compiled mode keeps these two bugs of stock Rhino.
- In all versions, compiled code reads the `prototype` of a generator method as interpreted code does:
  `typeof ({ *g() {} }).g.prototype` was `"undefined"` in compiled mode and `"object"` in interpreted mode, and is
  `"object"` in both. Under `VERSION_ES6` the property stays inherited, as in stock Rhino.
- **Why:** ECMA-262 2026, §15.5.4 (generator method definitions), §13.9.3 (unsigned right shift), §14.15.3
  (try statement).

### 1.54 `for-in` shadowing, Use Strict Directives, nested cover initializers

```js
var o = Object.create({ p: 1 }, { p: { value: 0, enumerable: false } });
for (var k in o) print(k);                  // before: p   now: (nothing)
function f() { 'use str\
ict'; return this; }                        // before: strict   now: sloppy (the directive is not exact)
[{ x = 1 }] = [{}];                         // before: SyntaxError   now: x is 1
```

- A non-enumerable property hides the enumerable property of the same name of a prototype from `for-in`; only the
  exact source text `'use strict'` or `"use strict"` is a Use Strict Directive; a CoverInitializedName nested in a
  literal that becomes a pattern is accepted.
- **Why:** ECMA-262 2026, §14.7.5.9 (EnumerateObjectProperties), §11.2.1 (directive prologues), §13.15.5
  (destructuring assignment).

### 1.55 Annex B built-ins and HTML-like comments

```js
String.prototype.trimLeft === String.prototype.trimStart;   // before: false   now: true
Object.getOwnPropertyDescriptor(RegExp, '$1').enumerable;   // before: true    now: false
/a/.compile(/b/, 'g');                                      // before: recompiled   now: TypeError
/* comment
*/ --> the rest of this line is a comment                   // before: SyntaxError   now: a comment
```

- The Annex B aliases and lengths of String (`trimLeft`/`trimRight`, `anchor`/`fontcolor`/`fontsize`/`link`); the
  RegExp legacy statics are non-enumerable and configurable and only read through RegExp itself; `setYear` applies
  the two-digit rule to ToIntegerOrInfinity(year); `compile` rejects subclass instances, instances of another realm
  and a RegExp with flags; HTML close comments after block comments.
- **Why:** ECMA-262 2026, B.2.2 (String), B.2.3.4 (setYear), B.2.4 (RegExp), B.1.1 (HTML-like comments).

### 1.56 `await` is an identifier in scripts

```js
var await = 1;                     // before: SyntaxError (reserved word)   now: a variable
```

- `await` is reserved only in async functions, modules and class static blocks. Async functions, arrows and
  methods (which stock Rhino did not have) only exist under `VERSION_ECMASCRIPT`; `async` stays an ordinary
  identifier elsewhere.
- **Why:** ECMA-262 2026, §13.1.1 (Static Semantics: Early Errors, `await`), §15.8 (async function definitions).

### 1.57 Element accesses and calls in an optional chain

```js
var a, o = {};
a?.b[0];          // before: TypeError (cannot read property "0" of undefined)   now: undefined
a?.b[f()];        // before: f is called   now: f is not called
o["k"]?.();       // before: TypeError (cannot find function k)   now: undefined
```

- A `[...]` access after `?.` in the same chain is short-circuited like a `.name` access; an optional call of an
  element (`o[k]?.()`) returns `undefined` when the element is null or undefined.
- An optional call does not cover the base of its member: with `u` undefined, `u[0]?.()` and `u.k?.()` throw a
  TypeError (before: `u.k?.()` gave `undefined`); `u?.k?.()` gives `undefined`, without evaluating a computed key.
- **Why:** ECMA-262 2026, §13.3.9 (Optional Chains).

### 1.58 Strict generators resumed from sloppy code

```js
var g = (function () { 'use strict'; return function* () { eval('var x = 010'); }; })();
g().next();       // before: no error (the eval was sloppy)   now: SyntaxError (the eval is strict)
```

- The body of a strict generator runs in strict mode whoever resumes it; before, it took the strictness of the code
  that called `next()`, which a direct `eval`, a write to a frozen object and `delete` of a non-configurable
  property in it followed (silent failures instead of TypeErrors).
- **Why:** ECMA-262 2026, §11.2.2 (strict mode code), §19.2.1.1 (PerformEval: the strictness of the caller).

### 1.59 Generators: yield in a finally run by return(), catch after a resumed finally

```js
function* g() { try { yield 1; } finally { yield 2; } }
var it = g(); it.next();
it.return(9);   // before (interpreted): TypeError "Yield from closing generator"   now: { value: 2, done: false }
it.next();      // before (compiled): { value: undefined, done: true }   now: { value: 9, done: true }
```

- A `finally` block run by `return()` can yield, and the return completes with its value when the generator is
  resumed. In compiled mode, a `catch` around a `try`/`finally` whose `finally` yielded catches the exception that
  the `finally` rethrows when the generator is resumed (before, it escaped the generator).
- **Why:** ECMA-262 2026, §27.5.3.3 (GeneratorResume), §14.15.3 (try statement evaluation).

### 1.60 RegExp flag getters and another realm's RegExp.prototype

```js
var other = /* the global object of another realm */;
Object.getOwnPropertyDescriptor(RegExp.prototype, 'global').get.call(other.RegExp.prototype);
// before: false   now: TypeError
```

- The getters of the flags and `source` answer `undefined` (`"(?:)"`) only for the RegExp.prototype of their own
  realm; another object that is not a RegExp is a TypeError of the getter's realm (see also 1.50).
- **Why:** ECMA-262 2026, §22.2.6.4.1 (RegExpHasFlag), §22.2.6.13 (get RegExp.prototype.source).

### 1.61 Array-likes longer than 2^31 - 1

```js
new Int8Array({ length: 2 ** 53 });        // before: java.lang.IllegalArgumentException   now: RangeError
f.apply(null, { length: 2 ** 32 });        // same
```

- An array-like whose length exceeds what a Java array holds is a RangeError, not a Java exception (also for
  `Context.getElements`).
- **Why:** ECMA-262 2026, §23.2.5.1.4 (InitializeTypedArrayFromArrayLike), §7.3.18 (CreateListFromArrayLike):
  the specification's limit is memory; a JavaScript error is what a script can handle.

### 1.62 The prototype of objects constructed for a newTarget whose `prototype` is not an object

```js
function nt() {} nt.prototype = null;
Object.getPrototypeOf(Reflect.construct(TypeError, [], nt));   // before: Error.prototype   now: TypeError.prototype
function F() {}
Object.getPrototypeOf(Reflect.construct(F, [], nt));           // before: F.prototype   now: Object.prototype
```

- When the `prototype` of newTarget is not an object, a native error gets the prototype of its own type (before,
  `Error.prototype`), an ordinary object gets `Object.prototype` (before, the constructor's `prototype`), and
  `WeakRef` and `FinalizationRegistry` honor newTarget; each takes the intrinsic of newTarget's realm.
- **Why:** ECMA-262 2026, §10.1.14 (GetPrototypeFromConstructor).

### 1.63 RegExp alternatives in a lookbehind, supplementary characters in an alternative class

```js
/(?<=x\d|y\d)z/.exec("y1z");      // before: null   now: ["z"]
/[\u{1F600}]|a/u.exec("\u{1F600}"); // before: null   now: ["\u{1F600}"]
```

- In a lookbehind, every alternative is matched backwards (before, the alternatives after the first were matched
  forwards, and the alternatives starting with a literal were preselected by their first character instead of
  their last one).
- With the `u` flag, an alternative that is a class matches a supplementary character (before, the alternation
  preselected on the first UTF-16 code unit, which the class does not contain).
- **Why:** ECMA-262 2026, §22.2.2.3 (Disjunction, with direction backward), §22.2.2.7.3 (CharacterSetMatcher,
  on code points with the `u` flag).

### 1.64 `Iterator` is the ES2025 Iterator, built-in iterators inherit `Iterator.prototype`

```js
Iterator(javaList).next();                     // before: the first element   now: TypeError
new Iterator();                                // before: TypeError           now: TypeError (abstract)
var p = Object.getPrototypeOf;
p(p([].values())) === Object.prototype;        // before: true                now: false
p(p([].values())) === Iterator.prototype;      // before: false               now: true
[].values().hasOwnProperty(Symbol.iterator);   // unchanged: false
p([].values()).hasOwnProperty(Symbol.iterator); // before: true               now: false (inherited)
```

- The global `Iterator` is the abstract constructor of ECMA-262 (`Iterator.from`, the iterator helpers on
  `Iterator.prototype`), instead of the `Iterator(obj [, keysOnly])` function of JavaScript 1.7, which iterated over
  the properties of an object or a Java `Iterator`/`Iterable`. `StopIteration` stays. To iterate over a Java
  collection, use `for-of` or `Iterator.from(javaIterable)`, which also gives it the helpers.
- The prototypes of the built-in iterators (Array, String, Map, Set, RegExp String, Java iterable and map
  iterators) and of generators inherit `%Iterator.prototype%` and its `@@iterator`, instead of `Object.prototype`
  (generators: the `Iterator.prototype` of JavaScript 1.7, with `next` and `__iterator__`); they no longer have an
  own `@@iterator`.
- **Why:** ECMA-262 2026, §27.1.3 (the Iterator constructor), §27.1.4 (%Iterator.prototype%), §23.1.5.2,
  §22.1.5.1, §24.1.5.1, §24.2.6.1, §22.2.9.1, §27.5.1 (the iterator prototypes inherit it).

### 1.65 `decodeURI` noncharacters, `Math.log2`, final sigma, `Proxy.revocable`

```js
decodeURI("%EF%BF%BE").charCodeAt(0);              // before: 0xFFFD   now: 0xFFFE
Math.log2(8);                                       // before: 2.9999999999999996   now: 3
"a\u{1D242}\u03A3".toLowerCase().at(-1);              // before: "σ"   now: "ς"
Proxy.revocable({}, {}).revoke.hasOwnProperty("prototype"); // before: true   now: false
```

- `decodeURI` and `decodeURIComponent` decode U+FFFE and U+FFFF to themselves, not to U+FFFD.
- `Math.log2` is exact for the powers of two.
- `toLowerCase` and `toLocaleLowerCase` apply the Final_Sigma condition over code points: a supplementary
  case-ignorable character (such as U+1D242) no longer hides the cased letter before a capital sigma.
- The revoke function of `Proxy.revocable` is not a constructor and has no `prototype`.
- **Why:** ECMA-262 2026, §19.2.6.5 (Decode), §21.3.2.23 (Math.log2, an implementation-approximated value that
  test262 requires exact for powers of two), §22.1.3.30 (toLowerCase, with SpecialCasing.txt), §28.2.2.1
  (Proxy.revocable, a built-in function that is not a constructor).

### 1.66 Functions have no `arity` property

```js
(function (a, b) {}).arity;                 // before: 2   now: undefined
Object.getOwnPropertyNames(function () {});
// before: length,name,arity,prototype   now: length,name,arguments,caller,prototype (see 1.71)
```

- The `arity` property of JavaScript 1.2, which repeated `length`, is not created on functions, built-in, bound and
  arrow functions included (in a strict function it was `null`). Use `length` instead.
- **Why:** ECMA-262 2026, §10.2.9 and §20.2.4 (the own properties of function instances: `length`, `name`,
  `prototype`); test262 compares the own property names of classes. Decision 2026-10-14.

### 1.67 A yield expression in arrow parameters is an early error

```js
function* g() { (x = yield) => x; }   // before: compiles   now: SyntaxError
```

- In a generator, the parameters of an arrow function cannot contain a `yield` expression.
- **Why:** ECMA-262 2026, §15.3.1 (ArrowFunction early errors: ArrowParameters Contains YieldExpression).

### 1.68 Parameter expressions do not see the declarations of the body

```js
var x = "outside";
function f(g = () => x) { var x = "inside"; return g(); }
f();   // before: "inside"   now: "outside"
function h(a = x) { var x = "inside"; return a; }
h();   // before: undefined   now: "outside"
function k(a, g = () => a) { var a; a = 2; return g(); }
k(1);  // before: 2   now: 1
```

- A function with parameter expressions (defaults, destructuring) has a separate environment for the declarations
  of its body: a parameter expression, or a closure created in one, resolves a name that the body declares with
  `var`, `let`, `const` or as a function outside the function. `function g(a = arguments) { let arguments; }`
  gets the arguments object. A `var` of the body with the name of a parameter is a binding of its own, which
  starts with the value of the parameter. Also applied when the body uses a direct `eval` or `with`.
- The declarations that the parameter expressions name live in a scope around the statements of the body. A
  function declaration moved there is created when the body starts, after the parameters.
- The default value of a destructuring parameter is a parameter expression like the others:
  `function f({g} = {g: () => x}) { var x = "inside"; return g(); }` reads the outer `x`.
- Not covered: a `var arguments` of the body of a non-arrow function, a `var` declared by a destructuring pattern,
  and a `var` that a direct `eval` in the body creates, which stay in the environment of the parameters.
- **Why:** ECMA-262 2026, §10.2.11 (FunctionDeclarationInstantiation, step 28: a separate var environment when
  hasParameterExpressions is true).

### 1.69 Strict methods called on a primitive receive the primitive as `this`

```js
"use strict";
Boolean.prototype.f = function () { return typeof this; };
true.f();                                   // before: "object"   now: "boolean"
[1].flatMap(function () { return this; }, "s"); // before: [String object]   now: ["s"]
```

- A strict function called as a method of a primitive (`p.m()`, `p[k]()`) gets the primitive as `this`, as do
  the built-ins that take a primitive this: `Object.prototype.toLocaleString` (which calls `toString` on the
  primitive), the String methods that hand the string to a custom matcher (`match`, `matchAll`, `search`,
  `replace`, `replaceAll`, `split`), `isWellFormed`, `toWellFormed`, the RegExp `@@matchAll` and `@@split` methods
  and `Date.prototype[@@toPrimitive]` (also through `call`/`apply`, which now reject a non-object `this` where the
  spec requires one). `flatMap` passes its `thisArg` unchanged; `JSON.stringify` calls the `toJSON` of a BigInt with
  the bigint as `this`, and `Iterator.from` reads `@@iterator` of a string with the string as the receiver.
- A sloppy function still gets a wrapper object. A strict getter or setter of a primitive gets the primitive too
  (1.81).
- **Why:** ECMA-262 2026, §10.2.1.2 (OrdinaryCallBindThis: the this of a strict function is not converted),
  §7.3.3 (GetV), §7.3.22 (Invoke).

### 1.70 A data property of an object literal replaces an accessor of the same name

```js
"use strict";
({ get foo() { return 0; }, foo: 1 }).foo;   // before: TypeError (no setter)   now: 1
```

- In an object literal, a data property defines the property (CreateDataPropertyOrThrow) instead of assigning it,
  so it replaces a getter or setter defined before it in the same literal.
- **Why:** ECMA-262 2026, §13.2.5.5 (PropertyDefinitionEvaluation: CreateDataPropertyOrThrow).

### 1.71 `caller` and `arguments`: %ThrowTypeError% on `Function.prototype`, own properties of sloppy functions

```js
function f() { return f.arguments.length; }
f(1, 2);                                    // unchanged: 2
Object.getOwnPropertyNames(f);              // before: length,name,prototype   now: length,name,arguments,caller,prototype
Object.getOwnPropertyDescriptor(Function.prototype, "caller").get; // now %ThrowTypeError%
```

- `Function.prototype.caller` and `Function.prototype.arguments` are accessors whose getter and setter are the realm's
  %ThrowTypeError% (the same function as the `callee` accessor of a strict `arguments` object).
- A sloppy function (not a method, arrow, generator, async function or class) has own non-writable `arguments` (the
  arguments of the running call, as before) and `caller` (undefined: the caller is not tracked) properties; the
  others have neither, and reading
  them throws a TypeError.
- During a call of `f` that made no arguments object (the body does not name `arguments` or `f.arguments`),
  `Reflect.getOwnPropertyDescriptor(f, "arguments").value` is `null`, as outside of a call (before: `null` or
  `undefined`, depending on whether the compiler gave the function an activation).
- **Why:** ECMA-262 2026, §10.2.4 (AddRestrictedFunctionProperties), §17.1 (the own `caller` and `arguments` of a
  sloppy function are an allowed extension). Decision 2026-10-14.

### 1.72 `new ArrayBuffer` reads the prototype of newTarget before allocating

```js
Reflect.construct(ArrayBuffer, [7 * 2 ** 50], newTargetWithThrowingPrototypeGetter);
// before: RangeError   now: the error of the prototype getter
```

- **Why:** ECMA-262 2026, §25.1.3.1 (AllocateArrayBuffer: OrdinaryCreateFromConstructor before CreateByteDataBlock).

### 1.73 A generator's `return()` inside a destructuring pattern closes its iterator as a return

```js
function* g() { var a; [a = yield] = iterableWhoseReturnGivesNull; }
var it = g(); it.next();
it.return();   // before: { value: undefined, done: true }   now: TypeError (return() gave no object)
```

- When `return()` resumes a generator suspended inside an array destructuring pattern, the pattern's iterator is
  closed with a return completion: an error of its `return` method, or a result that is not an object, is thrown
  (before, `VERSION_ES6` does not close it at all).
- **Why:** ECMA-262 2026, §7.4.11 (IteratorClose), §14.3.3.6 and §13.15.5.5 (the iterator is closed with the
  completion of the pattern).

### 1.74 The discriminant of a `switch` and the parameter of a `catch` do not see the block's `let`/`const`

```js
let x = "outside";
switch (x) { case "outside": let x = 1; }        // before: no case matches (reads the inner x, undefined)   now: matches
try { throw []; } catch ([a = () => x]) { let x = "inside"; }  // a() before: "inside"   now: "outside"
```

- The discriminant of a `switch` is evaluated before the block of its cases, and the parameter of a `catch` (with
  its defaults) outside the block: neither sees the `let`/`const` declarations of the block, also when the block
  uses a direct `eval` or `with`. The discriminant is evaluated into a temporary of a block around the switch,
  and the pattern of a catch parameter is bound in a scope around the block.
- **Why:** ECMA-262 2026, §14.12.4 (SwitchStatement evaluation), §14.15.2 (CatchClauseEvaluation).

### 1.75 Closures in the head of `for (let/const ... in/of ...)` see the loop bindings in their TDZ

```js
let x = "outside", f;
for (let x of (f = () => x, [1])) ;
f();   // before: 1 (the x of the loop)   now: ReferenceError (x is in its temporal dead zone)
```

- The expression after `in`/`of` is evaluated where the loop's `let`/`const` bindings exist but are not
  initialized: a closure created there that reads them throws a ReferenceError, also through a direct `eval`. The
  closure keeps the scope it was created in, which no iteration initializes: each iteration has its own copy.
- **Why:** ECMA-262 2026, §14.7.5.6 (ForIn/OfHeadEvaluation, TDZnames).

### 1.76 `push` and `unshift` go through index properties of the prototypes

```js
Object.defineProperty(Array.prototype, "0", { set(v) { seen = v; } });
[].push(1);   // before: the element is stored in the array   now: the setter is called, nothing is stored
```

- The fast path of `push` and `unshift` on a dense array writes the elements directly only when no prototype has a
  property at the indexes written; otherwise each element is set as the spec says (a setter of a prototype is
  called, a read-only one fails), and a length that cannot be set then is a TypeError.
- **Why:** ECMA-262 2026, §23.1.3.23 and §23.1.3.37 (Set(O, Pk, E, true)).

### 1.77 An object pattern evaluates a property target before reading the source property

```js
({ [key()]: target()[targetKey()] } = source());
// before: source, key, get, target, targetKey, set   now: source, key, target, targetKey, get, set
```

- In a destructuring assignment, the object and the key expression of a property or element target (`o.p`,
  `o[k]`, `this.#f`) are evaluated before the property of the source is read; a computed key of the pattern is
  converted to a property key right after it is evaluated.
- **Why:** ECMA-262 2026, §13.15.5.6 (KeyedDestructuringAssignmentEvaluation).

### 1.78 Proxy and String object internal methods in `toString`, `defineProperties`, `ownKeys` and index definition

```js
var h = Proxy.revocable([], { get() { h.revoke(); } });
Object.prototype.toString.call(h.proxy);    // before: TypeError (revoked)   now: "[object Array]"
Object.defineProperty(new String("str"), "0", { value: "x" });
                                            // before: no error              now: TypeError
Reflect.ownKeys(new Proxy({}, { ownKeys: () => ["b", sym, "a"] }));
                                            // before: b, a, sym (strings first)   now: b, sym, a (the trap's order)
```

- `Object.prototype.toString` checks IsArray before reading `@@toStringTag`.
- `Object.defineProperties` lists the keys of the properties object through [[OwnPropertyKeys]] (symbols
  included) and keeps the enumerable ones through [[GetOwnProperty]], so the proxy traps are called in order.
- `Reflect.ownKeys` of a proxy returns the keys in the order of its [[OwnPropertyKeys]].
- Defining an index of a String object (below its length) with an incompatible descriptor fails: a TypeError for
  `Object.defineProperty`, `false` for `Reflect.defineProperty`.
- **Why:** ECMA-262 2026, §20.1.3.6, §20.1.2.3.1, §28.1.11, §10.4.3.2.

### 1.79 Generator declarations in blocks are not hoisted to the function (sloppy mode)

```js
{ function* g() {} }
typeof g;   // before: "function"   now: "undefined"
```

- The web-compatibility hoisting of a function declared in a block (or a `switch` case) to the enclosing function
  applies to plain functions only; a generator declaration stays scoped to its block, like an async function.
- **Why:** ECMA-262 2026, §B.3.2.1 (only a FunctionDeclaration is a candidate).

### 1.80 `"NaN"` is a numeric key of a TypedArray

```js
var ta = new Int32Array(2);
ta.NaN = 3;
ta.NaN;     // before: 3   now: undefined
```

- `"NaN"` is a canonical numeric string, as `"Infinity"` or `"1.5"` already were: a TypedArray has no such
  property, setting it does nothing and defining it fails.
- **Why:** ECMA-262 2026, §7.1.21 (CanonicalNumericIndexString), §10.4.5.

### 1.81 Accessors read or written on a primitive receive the primitive

```js
Object.defineProperty(Number.prototype, "x", {
  get() { "use strict"; return typeof this; },
  set(v) { "use strict"; log.push(typeof this); }
});
(5).x;                                // before: "object"      now: "number"
(function () { "use strict"; (5).x = 1; })();
                                      // before: TypeError     now: the setter runs, logs "number"
(function () { "use strict"; (5).y = 1; })();
                                      // TypeError, as before (no setter)
```

- Reading a property of a primitive passes the primitive as `this` to a strict getter (a sloppy one still gets
  the wrapper object). Assigning to a property of a primitive goes through the prototypes' [[Set]] with the
  primitive as receiver: a setter or a proxy `set` trap is called, and strict code gets a TypeError only when the
  assignment fails.
- **Why:** ECMA-262 2026, §6.2.5.5 (GetValue), §6.2.5.6 (PutValue), §10.1.9.2 (OrdinarySet).

### 1.82 `super[key]++` evaluates the key once and converts the value with ToNumeric

```js
var proto = { p: 1, q: "5" };
var obj = { __proto__: proto, m() { return [super[k()]++, ++super.q]; } };
obj.m();    // before: k() called twice   now: k() once (++super.q is 6 in both)
var big = { __proto__: { p: 1n }, m() { return super.p++; } };
big.m();    // before: TypeError "Cannot convert BigInt to a number"   now: 1n
```

- The key of `super[key]++` (and `--`, prefix or postfix) is evaluated and converted once; the old value is
  converted with ToNumeric, so a string is a number and a BigInt stays a BigInt, in both modes.
- **Why:** ECMA-262 2026, §13.4.2.1 (Postfix Increment), §13.4.4.1 (Prefix Increment).

### 1.83 With parameter expressions, function declarations are instantiated after the parameters

```js
function f(x = arguments) { function arguments() {} return typeof x; }
f();        // before: "function"   now: "object"
var g = (a = () => h()) => { function h() { return "inner"; } return a(); };
g();        // before: "inner"      now: the h of the enclosing scope (a ReferenceError if none)
```

- In a function with default values or destructuring patterns in its parameters, the function declarations of the
  body are created once the parameters are initialized, so the parameters see the `arguments` object rather than
  a `function arguments` of the body. In an arrow function, a function declaration of the body that a parameter
  names is bound in the body only, like its `var` declarations.
- **Why:** ECMA-262 2026, §10.2.11 (FunctionDeclarationInstantiation, steps 27-36).

### 1.84 A compound assignment in `with` resolves the name once

```js
with (proxy) { p += 1; }
// before: has, get p, has, set p (`VERSION_ES6` does not read @@unscopables, see 1.51)
// now:    has, get @@unscopables, has, get p, has, set p
```

- `x op= v` inside `with` reads the value from the object the reference resolved to, without checking
  `Symbol.unscopables` again; visible through the traps of a proxy.
- **Why:** ECMA-262 2026, §13.15.2 (AssignmentExpression evaluation), §9.1.1.2.6 (GetBindingValue).

### 1.85 The `flags` getter of `RegExp.prototype` rejects a primitive `this`

```js
Object.getOwnPropertyDescriptor(RegExp.prototype, "flags").get.call(4);
// before: "gimsyu"   now: TypeError
```

- **Why:** ECMA-262 2026, §22.2.6.4 (get RegExp.prototype.flags, step 2).

### 1.86 Typed arrays use the intrinsic constructors, not the global properties

```js
var I = Int16Array, a = new I([3, 1, 2]);
ArrayBuffer = null; Int16Array = null;
new I(2);        // before: InternalError ("ArrayBuffer" is not a constructor)   now: Int16Array [0, 0]
a.toReversed();  // before: InternalError ("Int16Array" is not a constructor)    now: Int16Array [2, 1, 3]
```

- The buffer of a new typed array, and the result of `toReversed`, `toSorted` and `with`, were created through the
  global property of that name.
- **Why:** ECMA-262 2026, §23.2.5.1.6 (AllocateTypedArrayBuffer: %ArrayBuffer%), §23.2.4.3
  (TypedArrayCreateSameType: the intrinsic constructor of the same type).

### 1.87 Iterator results define own data properties

```js
Object.defineProperty(Object.prototype, "value", { set(v) {}, get() { return "g"; } });
[...[1, 2]];   // before: ["g", "g"] (the setter received 1 and 2)   now: [1, 2]
```

- The `{ value, done }` objects of the built-in iterators, generators and iterator helpers were filled with
  `putProperty`, which calls setters inherited from `Object.prototype`, and were created from the global `Object`.
- **Why:** ECMA-262 2026, §7.4.14 (CreateIteratorResultObject: CreateDataPropertyOrThrow on
  OrdinaryObjectCreate(%Object.prototype%)).

### 1.88 Code evaluated at runtime no longer sees the locals of functions with closures

```js
function f() {
  var c = 1, w = 1;
  var g = function () { return c; };   // a closure: f has an activation object
  Script("c = 5; w = 2")();            // runs in the scope of its caller
  return [g(), w];
}
f();   // before: [5, 2]   now: [5, 1]
```

- A function that contains a closure or a `catch` clause has an activation object (`NativeCall`); its variables
  were all properties of it, so code run in its scope at runtime could read and write them: a legacy `Script`
  object called as a function, or a host function that evaluates code in the scope it is called with. Now only the
  variables that a nested function refers to are in the activation object; the others live in registers, as do all
  the variables of a function without closures (which such code never saw). The same holds for the let and const
  bindings of the function and of its blocks. A direct `eval` or a `with` statement
  anywhere in the function, generators, and `arguments` in a non-strict function with parameters (whose
  arguments object aliases them) keep every variable in the activation object. A strict function that uses
  `arguments` and has no other reason for an activation object no longer has one: its arguments object, which
  holds the values passed and nothing else, is a variable of the function.
- In all versions, a function too large for a class file, which compiled mode splits into chunks, gives a `Script`
  object the scope that it would give unsplit: a function with no other reason for an activation object does not
  show its variables to the script. Two cases still differ in a split function that has an activation object of
  its own: under `VERSION_ECMASCRIPT` the script sees the variables that the chunks share, and under
  `VERSION_ES6` it does not see a `let` of a block inside a chunk.
- **Why:** ECMA-262 2026, §10.2.11 (FunctionDeclarationInstantiation): only a direct eval (§19.2.1.1) can reach the
  variables of a function from code evaluated at runtime.

### 1.89 Methods called on a primitive string receive the string as `this`

```js
String.prototype.toString = function () { return "X"; };
"abc".toLowerCase();   // before: "x"   now: "abc"
"abc".indexOf("b");    // before: -1    now: 1
```

- A call `s.m()` on a primitive string passed a String object as `this`; the built-ins of `String.prototype`
  converted it to a string with ToString, which calls `toString` (or `valueOf`) and so saw an override. Now the
  call passes the string itself, as the spec does for every built-in and strict function; a non-strict function
  still receives a String object (OrdinaryCallBindThis). `String.prototype.toString` and `valueOf` accept a
  primitive string (thisStringValue).
- **Why:** ECMA-262 2026, §7.3.14 (Call with the primitive as thisArgument), §10.2.1.2 (OrdinaryCallBindThis) and
  §22.1.3 (the String methods apply ToString to `this`, a string already).

### 1.90 Arithmetic on BigInt parameters in compiled top-level functions

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
function mul(x, y) { return x * y; }
mul(2n, 3n);   // compiled, before: TypeError "Cannot convert BigInt to a number"   now: 6n
```

- In compiled mode, a top-level function that the script calls directly took its parameters as numbers in
  `-`, `*`, `/`, `%`, `**` and the bitwise operators, converting them with ToNumber, which throws for a BigInt.
  Now an operation whose two operands can both be BigInts (two parameters, or a parameter and an operand of
  unknown type) is the generic one. A parameter and a number still use double arithmetic: a BigInt there throws
  a TypeError either way. The interpreter was not affected.
- **Why:** ECMA-262 2026, §13.15.3 (ApplyStringOrNumericBinaryOperator: two BigInts use the BigInt operation).

### 1.91 A `let`/`const` of a `switch` clause is uninitialized in the clauses entered past it

```js
function f(k) {
  switch (k) {
    case 0: let s = 5;
    case 1: return s;   // f(1): before: undefined (interpreted) or 0 (compiled)   now: ReferenceError
  }
}
```

- The let/const bindings of the clauses of a `switch` belong to its whole case block, and stay uninitialized
  until their declaration runs: a clause entered past the declaration of an earlier one (by the switch, or
  `default`) is in their temporal dead zone. A read, `typeof`, an assignment or an increment there threw only
  from a closure or at the top level; in a function, it read `undefined` (or, in compiled mode, `0` for a binding
  holding numbers, and the value of a previous execution of the `switch` in a loop) or wrote the binding. It now
  throws a ReferenceError in both modes. References in the clause of the declaration, after it, are not checked.
- **Why:** ECMA-262 2026, §14.12.4 (the case block is one declarative environment, its bindings instantiated
  uninitialized by BlockDeclarationInstantiation) and §9.1.1.1.6 (GetBindingValue of an uninitialized binding
  throws a ReferenceError).

### 1.92 A rest parameter of a function called directly in compiled code

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
function rest(...a) { return a; }
function f() { return rest('xy'); }
f();   // compiled, before: 'xy'   now: ['xy']
```

- In compiled mode, a call of a function declaration by its name from another function is a direct call of its
  method, which passed the arguments as they are: a rest parameter got the first argument instead of an array of
  the remaining ones. A function with a rest parameter is no longer called directly. Rhino 1.8.0 has the same bug;
  the interpreter was not affected.
- **Why:** ECMA-262 2026, §10.2.11 (FunctionDeclarationInstantiation: a rest parameter is bound to an array of
  the remaining arguments).

### 1.93 A BigInt compared with a number in a compiled function

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
function f(x) { return x < 2; }
f(1n);   // compiled, before: TypeError "Cannot convert BigInt to a number"   now: true
```

- In compiled mode, a relational comparison (`<`, `<=`, `>`, `>=`) of an operand typed as a number with another
  one converted the other with ToNumber, which throws for a BigInt, and before evaluating the right operand when
  it was the left one. It now compares as the generic comparison does, after evaluating both operands, through
  `OptRuntime.compareNumberWith`, with the double comparison kept for a number. The interpreter was not
  affected.
- **Why:** ECMA-262 2026, §13.10.1 (RelationalExpression evaluation: both operands evaluated, then
  IsLessThan), §7.2.13 (IsLessThan compares a BigInt with a number by their mathematical values).

### 1.94 `===` of a parameter of a direct call with a number in compiled code

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
function f(n) { if (n === 0) return 0; return 1 + f(n - 1); }
f(10);   // compiled, before: 1   now: 10
```

- In compiled mode, when a function declaration is called directly (by its name from another function, or
  from itself) with a number, a strict comparison of that parameter with a number literal (`n === 0`,
  `n !== 0` is not affected) jumped when the two differed: `===` gave the result of `!==`. Rhino 1.7.14 and
  1.8.0 have the same bug; the interpreter, and `==`, were not affected.
- **Why:** ECMA-262 2026, §13.11.1 (EqualityExpression `===` evaluates IsStrictlyEqual, which compares two
  numbers with Number::equal).

### 1.95 `console.log` of `Infinity` and `NaN`

```js
console.log(Infinity, NaN, -Infinity);   // before: null null null   now: Infinity NaN -Infinity
console.log('%o', NaN);                  // before: null             now: NaN
```

- `console.log` and its family formatted a value other than a string as JSON, which writes the numbers that are
  not finite as `null`. A number is now formatted as `String(number)`. Inside an object or an array the format
  is still JSON (`console.log([Infinity])` prints `[null]`). Rhino 1.8.0 has the same behavior.
- **Why:** WHATWG Console Standard (Logger and Formatter: an argument without a format specifier is printed
  in a generic form), which for a number every console implementation prints as its string value.


### 1.96 Format characters outside literals and comments

```js
eval("var\u180Ex = 1");   // VERSION_ES6: declares varx   VERSION_ECMASCRIPT: SyntaxError
eval("1\u200B2");         // VERSION_ES6: 12              VERSION_ECMASCRIPT: SyntaxError
```

- The lexer no longer strips the format-control characters (general category Cf) from the source, an ES3 rule:
  the MONGOLIAN VOWEL SEPARATOR (U+180E), ZERO WIDTH SPACE (U+200B), WORD JOINER (U+2060), SOFT HYPHEN (U+00AD) and
  the others are not white space, so one between two tokens or inside an identifier or a number is a SyntaxError.
  They stay part of string, template and regexp literals and of comments, ZWNJ and ZWJ are identifier parts (1.16),
  and the BYTE ORDER MARK (U+FEFF) is still white space. A script pasted from a web page or a word processor can
  carry such characters: remove them.
- **Why:** ECMA-262 2026, §12.1 (Unicode Format-Control Characters) and §12.2 (White Space: U+180E is Cf, not Zs).

### 1.97 `let` in a function of a single-statement body

```js
if (ok) run(function () { let x = 1; return x; });
// VERSION_ES6: SyntaxError: let declaration not directly within block   VERSION_ECMASCRIPT: runs
```

- A lexical declaration is not allowed as the body of an `if` or a loop without braces, but the parser applied the
  rule to the whole statement, including the bodies of the functions, arrows and class elements inside it. Only the
  statement itself is checked now. Code that was rejected now runs; nothing that ran changes.
- **Why:** ECMA-262 2026, §14.6 (The `if` Statement) and §14.7 (Iteration Statements): the body is a *Statement*, and
  a *FunctionBody* (§15.2) is a list of *StatementListItem*s, which may be declarations.

### 1.98 Destructuring declarations in a `switch` clause

```js
switch (kind) {
  default:
    let { a, b } = f();
    return a + b;   // VERSION_ES6: ReferenceError: "a" is not defined   VERSION_ECMASCRIPT: a + b
}
```

- The names of a destructuring `let` or `const` in a clause were bound in a scope that the clauses are not in, so
  reading them failed. They are bound in the scope of the `switch` block, like those of a plain declaration.
- **Why:** ECMA-262 2026, §14.12.4 (`switch` Statement: Runtime Semantics: Evaluation): the declarations of the
  *CaseBlock* are instantiated in one block environment (BlockDeclarationInstantiation).

### 1.99 The temporal dead zone of a destructuring declaration

```js
function f() {
  var r = a;        // VERSION_ES6: undefined   VERSION_ECMASCRIPT: ReferenceError: "a" is not initialized
  let { a } = o;
}
let [x = x] = [];   // VERSION_ES6: x is undefined   VERSION_ECMASCRIPT: ReferenceError
```

- The names of a destructuring `let` or `const` (`let [a, {b}] = ...`, also in a `for` head and a `switch` clause)
  were `undefined` until the declaration, read from the same function, a closure or the pattern's own defaults,
  and could be assigned. They are uninitialized until the declaration runs, like the names of a plain
  declaration: reading or assigning them throws a ReferenceError. `for (let [x] of x)` throws it while evaluating
  `x`.
- Each name is initialized when its own element of the pattern has been processed, so a default value reads the
  names bound before it: `const {a, b = a} = {a: 1}` gives 1 and 1, as under `VERSION_ES6`. A default that reads
  its own name or a later one (`let [x = y, y] = []`), and the initializer (`let [a, b] = [1, a]`), throw.
- In the head of a `for` loop, an initializer reads the names declared before it, patterns included:
  `for (let i = 0, n = i; ...)` and `for (let [i, n] = [0, 5], m = n; ...)` (before, in a function: a
  ReferenceError, `"i" is not defined`, or `m` undefined when the loop holds a closure).
- **Why:** ECMA-262 2026, §14.3.1 (Let and Const Declarations: the bindings are created uninitialized and "may
  not be accessed in any way until the variable's LexicalBinding is evaluated"), §14.7.5.6 (ForIn/OfHeadEvaluation:
  the bindings are uninitialized while the expression is evaluated).

### 1.100 `let` and `const` in a `catch` block or a `switch` that is the body of an `if` or a loop

```js
if (ok) try { run(); } catch (e) { const message = e.message; log(message); }
// VERSION_ES6: SyntaxError "const declarations may only appear at the top level or within a block"
// VERSION_ECMASCRIPT: runs
```

- The parser rejects a `let` or `const` directly in the body of an `if`, `else` or loop without braces. The block
  of a `catch` and the clauses of a `switch` in that position were taken for that body, unlike the block of a
  `try` or a plain block. Babylon.js, Vue and TypeScript (JetStream 3) have such code.
- **Why:** ECMA-262 2026, §14.15 (the *Block* of a *Catch*) and §14.12 (*CaseBlock*): they are blocks, whose
  *StatementList* may hold declarations.

### 1.101 A `-` after a class escape at the end of a character class with the `u` flag

```js
/[\p{L}-]/u    // VERSION_ES6: SyntaxError "Invalid character class"   VERSION_ECMASCRIPT: the letters and '-'
```

- With the `u` flag, a class escape (`\d`, `\w`, `\p{...}`) followed by `-` was an error, as a range of it would
  be (`[\w-z]`); a `-` that ends the class is a character. js-tokens (JetStream 3) has `[$_\p{ID_Continue}-]`.
- **Why:** ECMA-262 2026, §22.2.1 (*NonemptyClassRangesNoDash*: a *ClassAtom* may be `-`; the early error is for a
  range one of whose ends is a class escape).

### 1.102 A case-insensitive class range whose characters have case variants past its end

```js
/[\u0391-\u03c9]/i.test('\u03b1')   // VERSION_ES6: SyntaxError "invalid range in character class"   VERSION_ECMASCRIPT: true
```

- The bitmap of a class with the `i` flag was sized from the ends of its ranges and their case variants, but a
  character inside a range can have a variant past both: U+03AA, in the Greek range above, has the lower case
  U+03CA. Matching then threw a SyntaxError. validator.js (JetStream 3) has this range.
- **Why:** ECMA-262 2026, §22.2.2.9 (*CharacterRange* is the set of all the characters of the range;
  Canonicalize applies to each).

### 1.103 BigInt arithmetic stored in a variable of a compiled function

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
function mod(a, b) { const r = a % b; return r >= 0n ? r : b + r; }
mod(-9n, 7n);   // compiled, before: TypeError "Cannot convert BigInt to a number"   now: 5n
```

- In compiled mode, the optimizer typed the result of `-`, `*`, `/`, `%`, `**`, the bitwise operators, `-x`, `~x`
  and `++`/`--` as a number, and kept a variable assigned only such results in a double register: a BigInt result
  threw when it was stored. The result is now a number only when an operand is one (two BigInts give a BigInt;
  a BigInt with a number throws either way), `-x`, `~x` and `++`/`--` take the type of their operand, and `++`
  and `--` of a variable in a register that is not a number keep a BigInt. `+x` and `>>>` are still numbers
  (they throw for a BigInt). The interpreter was not affected. noble-ed25519 (JetStream 3)
  failed on it.
- **Why:** ECMA-262 2026, §13.15.3 (ApplyStringOrNumericBinaryOperator), §13.5.5 and §13.5.6 (unary `-` and `~`
  of a BigInt), §13.4.2 (postfix increment: BigInt::add).

### 1.104 The value of a `return` of a generator that leaves a scope, a loop or a `try`

```js
function* g() { try { return log('value'); } finally { log('finally'); } }   // before: finally, value   now: value, finally
async function first(items) {
  for (const item of items) { return item; }   // the item (`VERSION_ES6` has no async functions; `VERSION_ECMASCRIPT`
}                                              // threw ReferenceError: "item" is not defined before this fix)
```

- In a generator or an async function, a `return` that leaves a block with a scope object, a `for-of` loop or a
  `try` with a `finally` block evaluated its value after leaving them: after the scope of the loop's or the
  block's bindings (a ReferenceError for them) and after the `finally` block. It is now evaluated first and kept
  in a variable of the generator (`%generatorReturn`, in its activation, which survives a `yield` in the
  `finally` block or the close of a `for await` loop), as a function keeps it.
- **Why:** ECMA-262 2026, §14.10.1 (ReturnStatement evaluation: the expression is evaluated, then the return
  completion leaves the enclosing statements, running their finally blocks and closing their iterators).

### 1.105 A `yield*` in the `catch` or `finally` block that a `throw()` or a `return()` runs

```js
function* g() { try { yield 1; } catch (e) { yield* [e + '!']; } }
const it = g(); it.next();
it.throw('x');   // before: { value: <a Java YieldStarResult>, done: false }   now: { value: 'x!', done: false }
function* h() { try { yield 1; } finally { yield* [7, 8]; } }
const it2 = h(); it2.next();
it2.return(5);   // before: { done: false } (compiled), a TypeError (interpreted)   now: { value: 7, done: false }, then 8, then { value: 5, done: true }
```

- When `throw()` or `return()` resumed a generator whose `catch` or `finally` block then reached a `yield*`, the
  delegation did not start: the generator returned the internal object that asks for it. It now starts as when
  `next()` resumes the generator.
- An exception thrown by the delegee of a `yield*`, which the generator does not catch, is rethrown as it is: its
  `getScriptStackTrace()` shows where it was thrown, instead of starting at the call that resumed the generator
  (Java embeddings only; the `stack` of an `Error` is set when it is created and does not change).
- **Why:** ECMA-262 2026, §27.5.3.4 GeneratorResumeAbrupt and §15.5.5 (`yield*` evaluation, whichever completion
  resumed the generator).

### 1.106 A call stack that runs out is a `RangeError`

```js
function f() { return f() + 1; }
try { f(); } catch (e) { print(e); }   // before: a Java StackOverflowError (compiled), which the catch did not
                                       // see, or a heap exhausted (interpreted)   now: RangeError: Maximum call
                                       // stack size exceeded
```

- Compiled mode: a `catch` also catches the JVM's `StackOverflowError`, as a `RangeError`; one that no script
  catches reaches the embedder as an `EcmaError` (`RangeError`), and a compiled function that runs out of stack
  returns that error to its caller, so that a native caller that handles JavaScript errors (the `Promise`
  constructor and its executor) handles it.
- Interpreter: its frames are on the heap, so a runaway recursion exhausted it and could take the JVM down. Without
  a limit of the embedder's (`Context.setMaximumInterpreterStackDepth`), it now stops at 100,000 frames (V8 stops
  near 10,000) with the same `RangeError`.
- Where an overflow is caught deep in the stack, which `catch` receives it depends on how much stack is left:
  as in other engines, code that recurses until it overflows, catches the error and recurses again sees it at a
  depth that varies.
- **Why:** other engines throw a catchable `RangeError`; a Java error that a script cannot catch, or that takes the
  host down, is not something an embedding can let a script cause.

### 1.107 The `next` method of a built-in iterator called on another kind of iterator

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
const next = Object.getPrototypeOf([][Symbol.iterator]()).next;
next.call("ab"[Symbol.iterator]());   // before: { value: 'a', done: false }   now: TypeError
```

- Each kind of built-in iterator (array, string, map, set, regexp string) has a `next` of its own, which throws a
  TypeError for an object that is not an iterator of its kind, the prototype object included (whose
  `RegExp String Iterator` next threw a `NullPointerException` in every version).
- **Why:** ECMA-262 2026, the `[[Iterated…]]` slot checks of %ArrayIteratorPrototype%.next and its kin
  (§23.1.5.2.1, §22.1.5.1.1, §24.1.5.2.1, §24.2.6.2.1, §22.2.9.2.1).

### 1.108 A Symbol on the left of `instanceof`

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```js
const C = () => {}; Object.defineProperty(C, "prototype", { get() { throw new Error("read"); } });
Symbol() instanceof C.bind();   // before: Error: read (or a ClassCastException)   now: false
```

- A Symbol is a primitive: OrdinaryHasInstance returns false for it before reading the `prototype` of the
  constructor. `Function.prototype[Symbol.hasInstance]` on a bound function now applies `instanceof` to its target,
  which may itself be bound or have its own `@@hasInstance` (it cast the target, and threw a
  `ClassCastException` for a bound target).
- **Why:** ECMA-262 2026, §7.3.21 OrdinaryHasInstance, steps 2 and 3.

### 1.109 Unicode property escapes follow ECMA-262

```js
/\p{Any}/u.test("a")                  // VERSION_ES6: SyntaxError   VERSION_ECMASCRIPT: true
/\p{General_Category=Other}/u.test("\u00AD")   // VERSION_ES6: false   VERSION_ECMASCRIPT: true (Cf is in C)
/\p{gc=digit}/u.test("\u00B2")         // VERSION_ES6: true (N)   VERSION_ECMASCRIPT: false (digit is Nd)
/\p{ID_Start}/u.test("\u2E2F")         // VERSION_ES6: true   VERSION_ECMASCRIPT: false (Pattern_Syntax)
/\p{White_Space}/u.test("\u0085")      // VERSION_ES6: false   VERSION_ECMASCRIPT: true
/\p{Script=latin}/u                   // VERSION_ES6: matches Latin   VERSION_ECMASCRIPT: SyntaxError
```

- The binary properties of ECMA-262 that can be derived from the JDK are supported, with their aliases: `Any`,
  `Assigned`, `Bidi_Control`, `Bidi_Mirrored`, `Cased`, the six `Changes_When_*`, `Default_Ignorable_Code_Point`,
  `Deprecated`, the Emoji properties and `Extended_Pictographic`, `Ideographic`, `Join_Control`,
  `Logical_Order_Exception`, `Noncharacter_Code_Point`, `Pattern_Syntax`, `Pattern_White_Space`, `Radical`,
  `Regional_Indicator`, `Unified_Ideograph`, `Variation_Selector`, `XID_Start` and `XID_Continue`. They were a
  SyntaxError.
- The properties that were approximated follow their Unicode definition: `Case_Ignorable`, `Hex_Digit` (not every
  decimal digit), `ID_Start` and `ID_Continue` (without `Pattern_Syntax`, `Pattern_White_Space` and the ignorable
  controls) and `White_Space`. General_Category `Other` (`C`) is Cc, Cf, Cn, Co and Cs (it was the `Other_*`
  categories), `digit` is `Nd`, and `Cased_Letter` (`LC`) is supported.
- Script values are matched exactly, as names or ISO 15924 codes (`Latin`, `Latn`), and `Qaac` and `Qaai` are
  accepted; `forName` accepted any case.
- Still a SyntaxError (no data in the JDK, decision 4.3): `Dash`, `Diacritic`, `Extender`, `Grapheme_Base`,
  `Grapheme_Extend`, `IDS_Binary_Operator`, `IDS_Trinary_Operator`, `Math`, `Quotation_Mark`, `Sentence_Terminal`,
  `Soft_Dotted`, `Terminal_Punctuation`, `Script_Extensions` and the properties of strings.
- **Why:** ECMA-262 2026, §22.2.2.9.1 UnicodeMatchProperty, UnicodeMatchPropertyValue,
  table-binary-unicode-properties.

### 1.110 Identifier characters are ID_Start and ID_Continue

```js
var ⸯ = 1;             // (U+2E2F VERTICAL TILDE) VERSION_ES6: declares ⸯ   VERSION_ECMASCRIPT: SyntaxError
eval("var a\u0001b");  // (a raw U+0001)          VERSION_ES6: declares it  VERSION_ECMASCRIPT: SyntaxError
/(?<ⸯ>a)/;             //                         VERSION_ES6: a group      VERSION_ECMASCRIPT: SyntaxError
```

- Identifiers, private names and RegExp group names, written directly or with `\u` escapes, use the Unicode
  properties ID_Start and ID_Continue. The JDK's identifier characters, used before, also include the
  `Pattern_Syntax` characters that are letters (U+2E2F, a modifier letter) and the ignorable control characters
  (U+0000–U+0008, U+000E–U+001B, U+007F–U+009F) as identifier parts.
- **Why:** ECMA-262 2026, §12.7 (Names and Keywords: `ID_Start`, `ID_Continue`); UAX #31.

### 1.111 A sort comparator that returns -0 or NaN

*Fixed in all language versions since 2026-11-23: the former order depended on a defect.*

```js
[3, 1, 2].sort(() => -0).join()   // before: 2,1,3 (-0 counted as negative)   now: 3,1,2
[3, 1, 2].sort(() => NaN).join()  // before: 1,2,3 (NaN counted as positive)   now: 3,1,2
```

- **Why:** ECMA-262 2026, §23.1.3.30.2 SortCompare, step 4: a NaN result is +0, and only `v < 0` and `v > 0` order.

### 1.112 A Symbol returned by a Java method

*Fixed in all language versions since 2026-11-23: the former result was a defect that no script can rely on.*

```js
var s = Symbol("x"); list.add(s); list.get(0) === s   // before: false (wrapped as a Java object)   now: true
```

- `WrapFactory.wrap` returns a Symbol as it is, like a `Scriptable`; `typeof` of it was `object`.

### 1.113 A hole of a JavaScript array converted to a Java array

*Fixed in all language versions since 2026-11-23: the former result was a defect that no script can rely on.*

```js
host.holder(['a', , 'c'])   // Object[] parameter; before: the internal NOT_FOUND marker   now: "undefined"
```

- A hole converts like `undefined`.

### 1.114 `Symbol.prototype` and `%TypedArray%` sealed in a sealed scope

*Fixed in all language versions since 2026-11-24: the former result was a defect that no script can rely on.*

```js
// a scope made with initSafeStandardObjects(cx, null, true)
Symbol.prototype.x = 1                  // before: accepted   now: the scope is sealed, the write throws
Object.getPrototypeOf(Int8Array).y = 1  // before: accepted   now: throws
```

- A host that seals its standard objects to share them between scripts could still have state written into `Symbol.prototype`,
  `%TypedArray%` and `%TypedArray%.prototype`. The scope is unchanged when it is not sealed.

### 1.115 Parameters with both default values and patterns are initialized in order

*Since 2026-11-25.*

```js
function f(a = 1, {b = a}) { return b; }
f(undefined, {});                          // VERSION_ES6: undefined   VERSION_ECMASCRIPT: 1
function g(a = log("a"), [b] = log("b")) {}
g();                                       // VERSION_ES6: logs b, a   VERSION_ECMASCRIPT: logs a, b
```

- The patterns of a parameter list were all destructured before the default values of its other parameters were
  evaluated, so a pattern did not see a default value before it, and side effects ran in another order. A list with
  default values only, or patterns only, is unchanged.
- **Why:** ECMA-262 2026, §10.2.11 FunctionDeclarationInstantiation step 26 (IteratorBindingInitialization of the
  formals, in order).

---
### 1.116 Interpreted frames with no line are left out of an error's position and stack

*Fixed in all language versions since 2026-11-30: interpreted mode now does what compiled mode did.*

```js
// a.js: import './b.js'; export let x = 1;
// b.js: import { x } from './a.js'; var y = x;   (line 4 of b.js)
// the ReferenceError of reading x before its initialization:
// interpreted, before: at a.js:1, stack "at a.js:1 / at b.js:4"
// now, both modes:     at b.js:4, stack "at b.js:4"
```

- An interpreted frame that ran no line of the source is not shown in `getScriptStackTrace()`, `e.stack` or the error's
  `lineNumber()`, and the error is placed at the line of its caller, as a compiled frame with no line number already
  was. Such frames were shown without a line ("at a.js"), or at line 0.
- The code a module is instantiated with, and the getters of its exports, no longer have line 1 of the module: they
  were the frames placed there. Modules are a feature of `VERSION_ECMASCRIPT`, so only the first point concerns the
  older versions.


## 2. Platform and embedding

### 2.1 Packages and Maven coordinates renamed

- Java packages `org.mozilla.*` became `org.monflabs.mozilla.*`; Java module names `org.mozilla.rhino*` became
  `org.monflabs.mozilla.rhino*`, and the OSGi bundle symbolic names likewise; the Maven group id `org.mozilla`
  became `org.monflabs.mozilla`. This lets the fork and stock Rhino coexist on a class path or module path.
- **Migration:** replace `org.mozilla.` with `org.monflabs.mozilla.` in imports, `Packages.org.mozilla…` script
  references, `META-INF/services` files and dependency declarations.

### 2.2 Java 21 minimum; Android not supported

- The engine is compiled for Java 21 (stock Rhino 1.9.0: Java 17); the OSGi bundles require JavaSE 21. The minimum
  will move to Java 25 when it becomes available to us (expected early 2027).
- This fork targets Java server applications: Android and micro JVMs are not supported (the Android integration
  tests were removed).

### 2.3 `VERSION_ECMASCRIPT` is the default language version

- A new `Context` (and a new `CompilerEnvirons`) uses `VERSION_ECMASCRIPT` (stock Rhino 1.9.0: `VERSION_ES6`), and so do
  the shell, the debugger and the `javax.script` engine (whose `LANGUAGE_VERSION` parameter is now `"250"`). Every
  change of section 1 therefore applies to an embedding that does not set a version.
- In the `javax.script` engine, a script's global `let`, `const` and `class` declarations are visible to the scripts
  evaluated after it with the same bindings (as in one global environment), and are not stored in the bindings; a
  global function declaration is stored in the bindings, as before. Evaluating the same top-level `let` twice with
  the same bindings throws a SyntaxError (redeclaration).
- **Migration:** call `cx.setLanguageVersion(Context.VERSION_ES6)` (for example in `ContextFactory.onContextCreated`),
  run the shell with `-version 200`, or put `ScriptEngine.LANGUAGE_VERSION` = `200` in the engine scope of
  the `javax.script` engine.

### 2.4 A script that compiled mode falls back to interpreting is logged

- When the class compiler fails on a script with generators, or generates a class the JVM rejects
  (`VerifyError`), the script still runs, in the interpreter (much slower). The compilation now reports it: a warning to its error reporter (`msg.compile.fallback`), and a
  `WARNING` of the JDK platform logger `org.monflabs.mozilla.javascript` (`System.Logger`), with the exception,
  since the default error reporter ignores warnings. Such a failure is a compiler bug worth reporting. A script
  beyond a class file limit falls back to the interpreter for any script, as before, and is now reported too,
  with its own message (`msg.compile.too.large`): a class that still exceeds its constant pool or its
  `invokedynamic` sites with the functions of the script spread over 256 classes (a single method beyond them),
  or a method over 64 KB of
  bytecode or with a jump over 32 KB that cannot be split into smaller methods (a generator, an async function, a
  derived constructor, a function with a direct `eval` or a `with`; the others are split, see `OPTIMIZATION.md`).
- **Migration:** none; to silence the log, set the level of the `org.monflabs.mozilla.javascript` logger (for
  example with `java.util.logging` or the bridge of the application's logging framework).


### 2.5 Implementation limits and engine exceptions (string length, capture groups, and others)

- A string operation that would make a string of more than 2^29 - 24 characters (V8's limit) throws
  `RangeError: Invalid string length`: concatenation, `padStart`/`padEnd`, `repeat`, `concat`, `join`, `replace`
  and `replaceAll`. Past it the JVM ran out of heap, or past 2^31 an int length overflowed (`join` threw a
  `NegativeArraySizeException`).
- A regular expression of more than 65,536 capture groups (V8's limit) is a `SyntaxError`, instead of exhausting
  the heap while it is parsed. A pattern nested deeply enough to exhaust the stack while `new RegExp` compiles it
  is a `RangeError` (before, under `VERSION_ES6`: a `java.lang.StackOverflowError`).
- `replace` and `replaceAll` with a regular expression enforce the string limit like the other operations (before:
  a result of any length).
- An array-like whose length the JVM cannot allocate, passed to `apply`, `Reflect.apply` or `Reflect.construct`
  (2^31 - 1 for instance), is a `RangeError` (before: a `java.lang.OutOfMemoryError`).
- Under `VERSION_ES6`, `for (const i = 0; ...; ...)` threw `RuntimeException: Unexpected node type 147`, and a
  `yield` in the default value of an arrow function's parameter, in a generator, failed to compile
  (`ClassFileFormatException`) or threw a `NullPointerException` when the default ran: the loop runs, and the
  default throws a SyntaxError when it runs outside of the generator.
- Under `VERSION_ES6`, a `set` trap of a proxy that forwards a new property to `Reflect.set(t, k, v, receiver)`
  (as `Array.prototype.push.call(proxy, x)` makes it do) recursed until a `java.lang.StackOverflowError`: the
  property is created on the receiver.
- **Why:** the first four are implementation limits, which ECMA-262 leaves to the host; reaching them must not take
  the host down. The last two were exceptions of the engine itself, which no script can rely on.

### 2.6 Sixteen bug fixes taken from upstream Rhino

```js
(-0.5).toString(2);          // before: "0.1"   now: "-0.1"
"abc".indexOf("", -1);       // before: -1      now: 0
(255n).toLocaleString(16);   // before: "ff"    now: "255" (the argument is a locale, not a radix)
```

- Bug fixes of upstream Rhino that this fork lacked, applied in all language versions as upstream does: three
  compiled-mode fixes (a call on a variable typed as a number, a bare parameter statement in a function called
  directly, the lookup of `f.prototype`), `super[k]++` in the interpreter, `Number.prototype.toString(radix)` and
  `toPrecision` (padding zeros of some values below 0.1, as `(0.0625).toPrecision(10)`), `String.prototype.indexOf`, `BigInt.prototype.toLocaleString`, the `ArrayBuffer` transfer methods
  (no species constructor), `TypedArray.prototype.with`, the `this` of a `FinalizationRegistry` callback, the
  `stack` of an error with a null prototype, three source map fixes and the E4X constructor properties.
- The list, with the upstream commit of each, is in [CHANGELOG_MONFLABS.md](CHANGELOG_MONFLABS.md).
- **Why:** each corrects a result that the specification or the source map format defines otherwise; none is a
  behavior a script is expected to rely on.

### 2.7 `jsc` compiles a script with a `for-in` loop

*Fixed in all language versions since 2026-11-21: the former result was a defect that no script can rely on.*

```
$ echo 'for (var k in {a: 1}) print(k);' > t.js && jsc t.js
before: java.lang.NullPointerException (Context.getCurrentContext() is null)   now: t.class
```

- The class compiler read the language version from the current `Context`, and `jsc` compiles without one.

### 2.8 A compile spec numbers the first line 1 by default

```java
Script s = cx.compileScript(ScriptCompileSpec.fromSource("throw new Error('x')").build());
// line of the error   before: 0   now: 1
```

- `ScriptCompileSpec` and `FunctionCompileSpec` (an API of upstream Rhino added after 1.9.1) numbered the first
  line 0 unless `lineno(1)` was called, while every other entry point is given 1 by its callers. A source mapper
  is asked for 1-indexed lines, so a spec with a mapper and no `lineno` looked every position up one line too
  early. The default is 1; `lineno(0)` restores the former numbering.
- **Why:** line numbers are 1-based in error messages, stack traces and the source map format.

### 2.9 A `ClassShutter` no longer blocks Java arrays of visible classes

*Fixed in all language versions since 2026-11-23: the former result was a defect that no script can rely on.*

```java
cx.getClassShutterSetter().setClassShutter(n -> n.equals("Host") || n.equals("java.lang.String"));
// host.names() returns String[]; before: Access to Java class "[Ljava.lang.String;" is prohibited   now: allowed
```

- The shutter is asked about the innermost component type of an array (never about a primitive), as the array
  class name `[L...;` is not a class that a shutter can list. An array of a hidden class stays hidden.

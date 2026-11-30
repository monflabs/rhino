/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.javascript.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.monflabs.mozilla.javascript.Context;
import org.monflabs.mozilla.javascript.EcmaError;
import org.monflabs.mozilla.javascript.EvaluatorException;
import org.monflabs.mozilla.javascript.ModuleRecord;
import org.monflabs.mozilla.javascript.Scriptable;
import org.monflabs.mozilla.javascript.ScriptableObject;
import org.monflabs.mozilla.javascript.TopLevel;
import org.monflabs.mozilla.javascript.modules.JavaModuleLoader;
import org.monflabs.mozilla.javascript.modules.Module;
import org.monflabs.mozilla.javascript.modules.ModuleLoader;
import org.monflabs.mozilla.javascript.modules.PathModuleLoader;
import org.monflabs.mozilla.javascript.testutils.Utils;

/** ES modules and the module-loader API (plan 1.12). */
class ModuleTest {

    @TempDir Path dir;

    private void write(String name, String text) throws IOException {
        Files.writeString(dir.resolve(name), text);
    }

    private static Object get(Scriptable ns, String name) {
        return ScriptableObject.getProperty(ns, name);
    }

    private static void inAllModes(ModuleLoader loader, ContextAction action) {
        Utils.runWithAllModes(
                cx -> {
                    cx.setLanguageVersion(Context.VERSION_ECMASCRIPT);
                    if (loader != null) {
                        cx.setModuleLoaders(loader);
                    }
                    try {
                        action.run(cx, cx.initStandardObjects());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    return null;
                });
    }

    private interface ContextAction {
        void run(Context cx, TopLevel scope) throws IOException;
    }

    @Test
    void liveBindingsDefaultAndNamespace() throws IOException {
        write(
                "counter.js",
                "export let count = 0;\n"
                        + "export function increment() { count++; }\n"
                        + "export default 'the default';\n");
        write(
                "main.js",
                "import theDefault, { count, increment } from './counter.js';\n"
                        + "import * as counter from './counter.js';\n"
                        + "increment();\n"
                        + "export const r = [count, theDefault, counter.count,"
                        + " Object.keys(counter).join('|'), typeof this,"
                        + " Object.prototype.toString.call(counter)].join();\n");
        inAllModes(
                new PathModuleLoader(dir),
                (cx, scope) -> {
                    Path main = dir.resolve("main.js");
                    Scriptable ns =
                            cx.evaluateModule(
                                    scope,
                                    Module.source(main.toString(), Files.readString(main), main));
                    assertEquals(
                            "1,the default,1,count|default|increment,undefined,[object Module]",
                            get(ns, "r"));
                });
    }

    @Test
    void javaValuesModulesAndModuleScope() {
        JavaModuleLoader loader =
                new JavaModuleLoader().add("config", Map.of("default", "prod", "port", 8080));
        inAllModes(
                loader,
                (cx, scope) -> {
                    Scriptable ns =
                            cx.evaluateModule(
                                    scope,
                                    "import env, { port } from 'config';\n"
                                            + "var local = 1;\n"
                                            + "export const r = env + ':' + port;\n",
                                    "main");
                    assertEquals("prod:8080", get(ns, "r"));
                    // module declarations are not globals
                    assertEquals(
                            "undefined",
                            cx.evaluateString(scope, "typeof local", "check", 1, null));
                });
    }

    @Test
    void cyclesAndHoistedFunctions() {
        JavaModuleLoader none = new JavaModuleLoader();
        ModuleLoader loader =
                (specifier, referrer) ->
                        switch (specifier) {
                            case "a" ->
                                    Module.source(
                                            "a",
                                            "import { b } from 'b';\n"
                                                    + "export function a() { return 'a'; }\n"
                                                    + "export const r = b();\n");
                            case "b" ->
                                    Module.source(
                                            "b",
                                            "import { a } from 'a';\n"
                                                    + "export function b() { return a() + 'b'; }\n");
                            default -> none.load(specifier, referrer);
                        };
        inAllModes(
                loader,
                (cx, scope) -> {
                    Scriptable ns =
                            cx.evaluateModule(scope, Module.source("main", "export * from 'a';"));
                    assertEquals("ab", get(ns, "r"));
                });
    }

    @Test
    void anErrorReadingAnImportPointsAtTheRead() {
        Map<String, String> files =
                Map.of(
                        "a", "import 'b';\n\nexport let x = 1;\n",
                        "b", "import { x } from 'a';\n\nvar y = 0;\ny = x;\n");
        inAllModes(
                (specifier, referrer) -> Module.source(specifier, files.get(specifier)),
                (cx, scope) -> {
                    EcmaError e =
                            assertThrows(
                                    EcmaError.class,
                                    () ->
                                            cx.evaluateModule(
                                                    scope, Module.source("a", files.get("a"))));
                    assertEquals("ReferenceError", e.getName());
                    // not line 1 of a, where the getter of x was generated
                    assertEquals("b", e.sourceName());
                    assertEquals(4, e.lineNumber());
                    assertEquals(
                            "b:4",
                            e.getScriptStack()[0].fileName
                                    + ":"
                                    + e.getScriptStack()[0].lineNumber);
                    assertEquals(1, e.getScriptStack().length);
                });
    }

    @Test
    void linkErrorsAndImmutableImports() {
        ModuleLoader loader =
                (specifier, referrer) ->
                        "m".equals(specifier) ? Module.source("m", "export let x = 1;") : null;
        inAllModes(
                loader,
                (cx, scope) -> {
                    EcmaError missing =
                            assertThrows(
                                    EcmaError.class,
                                    () -> cx.evaluateModule(scope, "import { y } from 'm';", "e1"));
                    assertEquals("SyntaxError", missing.getName());
                    EcmaError assign =
                            assertThrows(
                                    EcmaError.class,
                                    () ->
                                            cx.evaluateModule(
                                                    scope, "import { x } from 'm'; x = 2;", "e2"));
                    assertEquals("TypeError", assign.getName());
                    assertThrows(
                            EvaluatorException.class,
                            () -> cx.evaluateModule(scope, "export { undeclared };", "e3"));
                    EcmaError notFound =
                            assertThrows(
                                    EcmaError.class,
                                    () -> cx.evaluateModule(scope, "import 'nowhere';", "e4"));
                    assertTrue(notFound.getErrorMessage().contains("nowhere"));
                });
    }

    @Test
    void moduleEarlyErrors() {
        inAllModes(
                null,
                (cx, scope) -> {
                    for (String source :
                            new String[] {
                                "function f() {} function f() {}",
                                "var f; function f() {}",
                                "x\n-->;",
                                "export d\\u0065fault 0;",
                                "export var a; export { a };",
                                "import { x } from 'm'; let x;",
                                "{ export var b; }",
                                "new.target;"
                            }) {
                        assertThrows(
                                EvaluatorException.class,
                                () -> cx.evaluateModule(scope, source, "early"),
                                source);
                    }
                });
    }

    @Test
    void superSetWithNamespaceReceiver() {
        ModuleLoader loader =
                (specifier, referrer) ->
                        "self".equals(specifier)
                                ? Module.source(
                                        "self",
                                        "import * as ns from 'self';\n"
                                                + "class A { constructor() { return ns; } }\n"
                                                + "class B extends A {"
                                                + " constructor() { super(); super.x = 1; } }\n"
                                                + "export let r = [];\n"
                                                + "try { new B(); } catch (e) { r.push(e.name); }\n"
                                                + "export let x = 0;\n"
                                                + "try { new B(); } catch (e) { r.push(e.name); }\n"
                                                + "r = r.join();\n")
                                : null;
        inAllModes(
                loader,
                (cx, scope) -> {
                    Scriptable ns = cx.evaluateModule(scope, "export * from 'self';", "main");
                    assertEquals("ReferenceError,TypeError", get(ns, "r"));
                });
    }

    @Test
    void dynamicImportAndImportMeta() throws IOException {
        write("dep.js", "export const value = 42; export const url = import.meta.url;");
        write(
                "main.js",
                "export let r;\n"
                        + "import('./dep.js').then(ns => { r = ns.value + ',' + "
                        + "(ns.url === import.meta.url.replace('main.js', 'dep.js')); });\n");
        inAllModes(
                new PathModuleLoader(dir),
                (cx, scope) -> {
                    Path main = dir.resolve("main.js");
                    Scriptable ns =
                            cx.evaluateModule(
                                    scope,
                                    Module.source(main.toString(), Files.readString(main), main));
                    cx.processMicrotasks();
                    assertEquals("42,true", get(ns, "r"));
                    // from a script, and a load error rejects
                    Object result =
                            cx.evaluateString(
                                    scope,
                                    "var out = [];\n"
                                            + "import('./dep.js').then(ns => out.push(ns.value));\n"
                                            + "import('./missing.js').catch(e => out.push(e.name));\n"
                                            + "out",
                                    "script",
                                    1,
                                    null);
                    // the failed load rejects first: the other settles through the evaluation
                    assertEquals(
                            "TypeError,42",
                            cx.evaluateString(scope, "out.join()", "check", 1, null));
                    assertThrows(
                            EvaluatorException.class,
                            () -> cx.evaluateString(scope, "import.meta", "s", 1, null));
                });
    }

    @Test
    void evaluatedOnceAndFactoryLoaders() {
        ModuleLoader loader =
                (specifier, referrer) -> {
                    if (!"once".equals(specifier)) return null;
                    return Module.source(
                            "once", "globalThis.runs = (globalThis.runs || 0) + 1; export {};");
                };
        inAllModes(
                loader,
                (cx, scope) -> {
                    cx.evaluateModule(scope, "import 'once'; import 'once';", "x1");
                    cx.evaluateModule(scope, "import 'once';", "x2");
                    ModuleRecord record =
                            cx.loadModule(scope, Module.source("x3", "import 'once';"));
                    record.link(cx);
                    record.evaluate(cx);
                    assertEquals(
                            1,
                            ((Number) ScriptableObject.getProperty(scope.getGlobalThis(), "runs"))
                                    .intValue());
                });
    }

    @Test
    void topLevelAwait() throws IOException {
        write("slow.js", "export let v = 'early'; await null; v = await Promise.resolve('late');");
        write("sync.js", "globalThis.order.push('sync'); export {};");
        write(
                "main.js",
                "import { v } from './slow.js';\n"
                        + "import './sync.js';\n"
                        + "order.push('main:' + v);\n"
                        + "export var { x = await 7 } = {};\n"
                        + "for await (const n of [1, 2]) order.push(n);\n");
        write("bad.js", "await null; throw new RangeError('tla');");
        inAllModes(
                new PathModuleLoader(dir),
                (cx, scope) -> {
                    Path main = dir.resolve("main.js");
                    cx.evaluateString(scope, "globalThis.order = []", "setup", 1, null);
                    // evaluate() runs the promise jobs of an asynchronous module graph
                    Scriptable ns =
                            cx.evaluateModule(
                                    scope,
                                    Module.source(main.toString(), Files.readString(main), main));
                    assertEquals(7, ((Number) get(ns, "x")).intValue());
                    assertEquals(
                            "sync,main:late,1,2",
                            cx.evaluateString(scope, "order.join()", "check", 1, null));
                    // a rejected evaluation is thrown, and rejects import()
                    Path bad = dir.resolve("bad.js");
                    assertThrows(
                            org.monflabs.mozilla.javascript.JavaScriptException.class,
                            () ->
                                    cx.evaluateModule(
                                            scope,
                                            Module.source(
                                                    bad.toString(), Files.readString(bad), bad)));
                    cx.evaluateString(
                            scope,
                            "var r; import('./slow.js').then(ns => r = ns.v);"
                                    + " import('./bad.js').catch(e => r += ',' + e.message);",
                            main.toString(),
                            1,
                            null);
                    cx.processMicrotasks();
                    assertEquals("late,tla", cx.evaluateString(scope, "r", "check", 1, null));
                    // await is still an error in a script and in a function of a module
                    assertThrows(
                            EvaluatorException.class,
                            () -> cx.evaluateModule(scope, "function f() { await 1; }", "m1"));
                });
    }

    @Test
    void jsonModules() throws IOException {
        write("data.json", "{\"list\": [1, 2], \"none\": null}");
        write("bad.json", "{oops}");
        write(
                "main.js",
                "import data from './data.json' with { type: 'json' };\n"
                        + "import { default as again } from './data.json' with { type: \"json\", };\n"
                        + "export const r = [JSON.stringify(data), data === again,"
                        + " Object.isExtensible(data)].join('|');\n"
                        + "export { data };\n");
        inAllModes(
                new PathModuleLoader(dir),
                (cx, scope) -> {
                    Path main = dir.resolve("main.js");
                    Scriptable ns =
                            cx.evaluateModule(
                                    scope,
                                    Module.source(main.toString(), Files.readString(main), main));
                    assertEquals("{\"list\":[1,2],\"none\":null}|true|true", get(ns, "r"));
                    // the same module from import(), and the errors of the attributes
                    ScriptableObject.putProperty(scope, "data", get(ns, "data"));
                    cx.evaluateString(
                            scope,
                            "var r = [];\n"
                                    + "import('./data.json', { with: { type: 'json' } })"
                                    + ".then(m => r.push(m.default === data));\n"
                                    + "import('./data.json', { with: { kind: 'json' } })"
                                    + ".catch(e => r.push(e.name));\n"
                                    + "import('./data.json', { with: { type: 'css' } })"
                                    + ".catch(e => r.push(e.name));\n"
                                    + "import('./bad.json', { with: { type: 'json' } })"
                                    + ".catch(e => r.push(e.name));\n",
                            main.toString(),
                            1,
                            null);
                    cx.processMicrotasks();
                    assertEquals(
                            "SyntaxError,TypeError,TypeError,true",
                            cx.evaluateString(scope, "r.sort().join()", "check", 1, null));
                    // a key repeated in a with clause is an early error
                    assertThrows(
                            EvaluatorException.class,
                            () ->
                                    cx.evaluateModule(
                                            scope,
                                            "import d from './data.json' with { type: 'json',"
                                                    + " type: 'json' };",
                                            "m2"));
                });
    }

    @Test
    void topLevelAwaitInStatements() throws IOException {
        write(
                "tla.js",
                "var r = [];\n"
                        + "try { r.push(await 1); } catch (e) { await null; } finally { r.push(await 2); }\n"
                        + "for (var i = await 0; i < 1; i++) { r.push(await 3); }\n"
                        + "for (var k in await { a: 1 }) { r.push(k); }\n"
                        + "for (var v of await [4]) { r.push(v); }\n"
                        + "{ r.push(await 5); }\n"
                        + "export const result = r.join();\n");
        inAllModes(
                new PathModuleLoader(dir),
                (cx, scope) -> {
                    Path main = dir.resolve("tla.js");
                    Scriptable ns =
                            cx.evaluateModule(
                                    scope,
                                    Module.source(main.toString(), Files.readString(main), main));
                    assertEquals("1,2,3,a,4,5", get(ns, "result"));
                });
    }
}

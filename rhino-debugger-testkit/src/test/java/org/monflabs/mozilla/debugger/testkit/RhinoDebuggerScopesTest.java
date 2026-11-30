/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.testkit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.monflabs.mozilla.api.debugger.DebugListener;
import org.monflabs.mozilla.api.debugger.DebugProperty;
import org.monflabs.mozilla.api.debugger.DebugScope;
import org.monflabs.mozilla.api.debugger.Debugger;
import org.monflabs.mozilla.api.debugger.PausedEvent;
import org.monflabs.mozilla.javascript.Context;
import org.monflabs.mozilla.javascript.ContextFactory;
import org.monflabs.mozilla.javascript.modules.Module;

/** The scopes of a paused frame, as a debugger lists them: every variable, and only those. */
class RhinoDebuggerScopesTest {
    private final ContextFactory factory = new ContextFactory();
    private final Debugger debugger = Debugger.of(factory);
    private final List<String> scopes = new ArrayList<>();

    @AfterEach
    void tearDown() {
        debugger.close();
    }

    /** At the first {@code debugger;}, each scope but the global one with its variables. */
    private void recordScopes() {
        debugger.addListener(
                new DebugListener() {
                    @Override
                    public void paused(PausedEvent event) {
                        if (scopes.isEmpty()) {
                            for (DebugScope scope : event.frames().get(0).scopes()) {
                                StringBuilder sb = new StringBuilder(scope.type().name());
                                if (scope.name() != null && !scope.name().isEmpty()) {
                                    sb.append(' ').append(scope.name());
                                }
                                if (scope.type() != DebugScope.ScopeType.GLOBAL) {
                                    List<String> names = new ArrayList<>();
                                    for (DebugProperty p :
                                            debugger.values()
                                                    .ownProperties(scope.object(), true, false)) {
                                        names.add(
                                                p.name()
                                                        + "="
                                                        + debugger.values().description(p.value()));
                                    }
                                    sb.append(' ').append(names);
                                }
                                scopes.add(sb.toString());
                            }
                        }
                        event.resume();
                    }
                });
    }

    private void runScript(String source) {
        recordScopes();
        factory.call(
                cx -> {
                    cx.setLanguageVersion(Context.VERSION_ECMASCRIPT);
                    return cx.evaluateString(cx.initStandardObjects(), source, "s.js", 1, null);
                });
    }

    @Test
    void theTopLevelLetAndConstOfAScriptAreInItsScriptScope() {
        runScript("var g = 1;\nlet top = 2;\nconst c = 3;\nlet later;\ndebugger;\n");
        // g is a property of the global object, in the global scope
        assertEquals(List.of("SCRIPT [top=2, c=3, later=undefined]", "GLOBAL global"), scopes);
    }

    @Test
    void aClosureShowsAllTheVariablesOfItsFunction() {
        runScript(
                "let top = 1;\n"
                        + "function outer(a) {\n"
                        + "  var o = a;\n"
                        + "  return function inner(b) {\n"
                        + "    var i = b + o;\n"
                        + "    debugger;\n"
                        + "  };\n"
                        + "}\n"
                        + "outer(1)(2);\n");
        // the closure is the scope of outer, not one named after the paused function, with the
        // parameter that inner does not use: a debugger keeps every variable in the activation
        assertEquals(4, scopes.size());
        assertEquals(true, scopes.get(0).startsWith("LOCAL inner [b=2, i=3"));
        assertEquals("CLOSURE [a=1, o=1]", scopes.get(1));
        assertEquals("SCRIPT [top=1]", scopes.get(2));
    }

    @Test
    void aModuleShowsItsVariablesAndItsImports() {
        Map<String, String> files =
                Map.of("lib.js", "export const n = 1;\nexport default 'lib';\nconst hidden = 2;");
        Object origin = new Object();
        recordScopes();
        factory.call(
                cx -> {
                    cx.setLanguageVersion(Context.VERSION_ECMASCRIPT);
                    cx.setModuleLoaders(
                            (specifier, referrer) ->
                                    Module.source(
                                            specifier.substring(2),
                                            files.get(specifier.substring(2)),
                                            origin));
                    return cx.evaluateModule(
                            cx.initStandardObjects(),
                            Module.source(
                                    "main.js",
                                    "import lib, { n } from './lib.js';\n"
                                            + "const own = n + 1;\n"
                                            + "function f(p) {\n"
                                            + "  debugger;\n"
                                            + "}\n"
                                            + "f(own);\n",
                                    origin));
                });
        // no internal binding of the module, and the imports read through their live bindings
        assertEquals(
                List.of(
                        "LOCAL f [p=2]",
                        "CLOSURE module [own=2, f=function f(p) {\n  debugger;\n}]",
                        "CLOSURE imports [lib=lib, n=1]",
                        "GLOBAL global"),
                scopes);
    }
}

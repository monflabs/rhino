/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.panel;

import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.monflabs.mozilla.debugger.ui.model.CallFrame;
import org.monflabs.mozilla.debugger.ui.model.PropertyEntry;
import org.monflabs.mozilla.debugger.ui.model.RemoteValue;
import org.monflabs.mozilla.debugger.ui.model.Scope;

/** The innermost scope of a paused frame is shown opened, as in Chrome; the global one is not. */
public class ScopesPanelTest {

    private static RemoteValue object(final String id) {
        return new RemoteValue("object", null, "Object", "Object", null, null, id);
    }

    private static PropertyEntry number(final String name, final int value) {
        return new PropertyEntry(
                name,
                new RemoteValue("number", null, null, String.valueOf(value), value, null, null),
                true,
                true,
                false);
    }

    private final List<String> fetched = new ArrayList<>();
    private final ScopesPanel panel =
            new ScopesPanel(
                    (objectId, whenReady) -> {
                        fetched.add(objectId);
                        if (objectId.startsWith("local-")) {
                            // a step: local-N holds o, an object o-N holding v = N
                            final String n = objectId.substring(6);
                            whenReady.accept(
                                    List.of(
                                            new PropertyEntry(
                                                    "o", object("o-" + n), true, true, false)));
                        } else if (objectId.startsWith("o-")) {
                            whenReady.accept(
                                    List.of(number("v", Integer.parseInt(objectId.substring(2)))));
                        } else {
                            whenReady.accept(
                                    "script".equals(objectId)
                                            ? List.of(number("top", 2), number("c", 3))
                                            : List.of(number("x", 1)));
                        }
                    });

    private static CallFrame frame(final Scope... scopes) {
        return new CallFrame("0", "", "file:///a.js", "1", 0, 0, List.of(scopes), null);
    }

    @Test
    public void theInnermostScopeIsOpened() {
        panel.setFrame(
                frame(
                        new Scope("script", null, object("script")),
                        new Scope("global", "global", object("global"))));
        assertEquals(fetched, List.of("script"));
        assertEquals(panel.rows(), List.of("Script", "top: 2", "c: 3", "Global: global"));
    }

    @Test
    public void aFrameWithOnlyTheGlobalScopeOpensNothing() {
        panel.setFrame(frame(new Scope("global", "global", object("global"))));
        assertEquals(fetched, List.of());
        assertEquals(panel.rows(), List.of("Global: global"));
    }

    @Test
    public void aStepKeepsWhatWasOpen() {
        panel.setFrame(frame(new Scope("local", "f", object("local-1"))));
        assertEquals(panel.rows(), List.of("Local: f", "o: Object"));
        panel.expandRow(1);
        assertEquals(panel.rows(), List.of("Local: f", "o: Object", "v: 1"));
        // resume: kept, greyed; the next pause is merged in
        panel.clear();
        assertEquals(panel.isCurrent(), false);
        assertEquals(panel.rows(), List.of("Local: f", "o: Object", "v: 1"));
        panel.setFrame(frame(new Scope("local", "f", object("local-2"))));
        assertEquals(panel.isCurrent(), true);
        assertEquals(panel.rows(), List.of("Local: f", "o: Object", "v: 2"));
    }

    @Test
    public void detachingEmptiesThePane() {
        panel.setFrame(frame(new Scope("local", "f", object("local-1"))));
        panel.clear();
        panel.reset();
        assertEquals(panel.rows(), List.of());
        assertEquals(panel.isCurrent(), true);
    }
}

/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.panel;

import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertEquals;
import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.monflabs.mozilla.debugger.ui.model.PropertyEntry;
import org.monflabs.mozilla.debugger.ui.model.RemoteValue;

/** A refresh is merged into the tree: what was open stays open, and the rows keep their node. */
public class PropertyTreeTest {

    private static RemoteValue object(final String id) {
        return new RemoteValue("object", null, "Object", "Object", null, null, id);
    }

    private static RemoteValue number(final int n) {
        return new RemoteValue("number", null, null, String.valueOf(n), n, null, null);
    }

    private static PropertyEntry entry(final String name, final RemoteValue value) {
        return new PropertyEntry(name, value, true, true, false);
    }

    // "obj-N" holds a = N and inner, "inner-N" holds x = N: a new pause, a new N
    private final PropertyTree tree =
            new PropertyTree(
                    (objectId, whenReady) -> {
                        final String n = objectId.substring(objectId.indexOf('-') + 1);
                        whenReady.accept(
                                objectId.startsWith("obj-")
                                        ? List.of(
                                                entry("a", number(Integer.parseInt(n))),
                                                entry("inner", object("inner-" + n)))
                                        : List.of(entry("x", number(Integer.parseInt(n)))));
                    });

    private void pause(final int n) {
        tree.setRows(List.of(new PropertyTree.Row("obj", "obj: Object", object("obj-" + n))));
    }

    @Test
    public void anOpenedObjectStaysOpenedWithItsNewValues() {
        pause(1);
        tree.tree.expandRow(0);
        tree.tree.expandRow(2); // inner
        assertEquals(tree.rows(), List.of("obj: Object", "a: 1", "inner: Object", "x: 1"));
        final Object node = tree.tree.getPathForRow(0).getLastPathComponent();

        pause(2);
        assertEquals(tree.rows(), List.of("obj: Object", "a: 2", "inner: Object", "x: 2"));
        // the same node, updated in place: nothing was rebuilt
        assertTrue(tree.tree.getPathForRow(0).getLastPathComponent() == node);
    }

    @Test
    public void aClosedObjectStaysClosed() {
        pause(1);
        tree.tree.expandRow(0);
        tree.tree.collapseRow(0);
        pause(2);
        assertEquals(tree.rows(), List.of("obj: Object"));
        // opened, it shows the values of the latest pause
        tree.tree.expandRow(0);
        assertEquals(tree.rows(), List.of("obj: Object", "a: 2", "inner: Object"));
    }

    @Test
    public void aRowThatComesBackOpensAsItWas() {
        pause(1);
        tree.tree.expandRow(0);
        tree.setRows(List.of());
        assertEquals(tree.rows(), List.of());
        pause(3);
        assertEquals(tree.rows(), List.of("obj: Object", "a: 3", "inner: Object"));
    }

    @Test
    public void aStaleTreeKeepsItsRows() {
        pause(1);
        tree.tree.expandRow(0);
        tree.setStale(true);
        assertEquals(tree.tree.isEnabled(), false);
        assertEquals(tree.rows(), List.of("obj: Object", "a: 1", "inner: Object"));
        tree.setStale(false);
        pause(2);
        assertEquals(tree.rows(), List.of("obj: Object", "a: 2", "inner: Object"));
    }

    @Test
    public void aRowOpenedTheFirstTimeStaysClosedOnceTheUserClosedIt() {
        pause(1);
        tree.openFirstTime("obj");
        assertEquals(tree.rows(), List.of("obj: Object", "a: 1", "inner: Object"));
        tree.tree.collapseRow(0);
        pause(2);
        tree.openFirstTime("obj");
        assertEquals(tree.rows(), List.of("obj: Object"));
    }

    @Test
    public void rowsAreAddedRemovedAndReorderedByKey() {
        tree.setRows(
                List.of(
                        new PropertyTree.Row("a", "a: 1", number(1)),
                        new PropertyTree.Row("b", "b: 2", number(2))));
        final Object b = tree.tree.getPathForRow(1).getLastPathComponent();
        tree.setRows(
                List.of(
                        new PropertyTree.Row("c", "c: 3", number(3)),
                        new PropertyTree.Row("b", "b: 2", number(2))));
        assertEquals(tree.rows(), List.of("c: 3", "b: 2"));
        assertTrue(tree.tree.getPathForRow(1).getLastPathComponent() == b);
    }
}

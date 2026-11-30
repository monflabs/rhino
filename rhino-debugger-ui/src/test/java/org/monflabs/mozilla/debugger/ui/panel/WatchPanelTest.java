/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.panel;

import static org.monflabs.mozilla.debugger.ui.test.TestNgAsserts.assertEquals;

import java.awt.Component;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import org.junit.jupiter.api.Test;
import org.monflabs.mozilla.debugger.ui.model.PropertyEntry;
import org.monflabs.mozilla.debugger.ui.model.RemoteValue;

/** A right-click opens a menu; it never removes a watch by itself. */
public class WatchPanelTest {

    private final List<String> removed = new ArrayList<>();
    private final WatchPanel panel =
            new WatchPanel(
                    e -> {},
                    removed::add,
                    (objectId, whenReady) ->
                            whenReady.accept(
                                    List.of(
                                            new PropertyEntry(
                                                    "0",
                                                    new RemoteValue(
                                                            "number", null, null, "1", 1, null,
                                                            null),
                                                    true,
                                                    true,
                                                    false))));

    private Point firstRow() {
        final JTree tree = (JTree) ((JScrollPane) panel.getComponent(0)).getViewport().getView();
        tree.setSize(200, 400);
        return panel.rowBounds(0).getLocation();
    }

    private static List<String> labels(final JPopupMenu menu) {
        final List<String> labels = new ArrayList<>();
        for (final Component c : menu.getComponents()) {
            if (c instanceof JMenuItem item) {
                labels.add(item.getText());
            }
        }
        return labels;
    }

    private static void click(final JPopupMenu menu, final String label) {
        for (final Component c : menu.getComponents()) {
            if (c instanceof JMenuItem item && item.getText().equals(label)) {
                item.doClick();
            }
        }
    }

    @Test
    public void rightClickingARowOffersToEditOrRemoveIt() {
        panel.add("a");
        panel.add("b");
        final JPopupMenu menu = panel.menuAt(firstRow());
        assertEquals(labels(menu), List.of("Edit…", "Remove", "Add…", "Remove all"));
        assertEquals(removed, List.of());
        click(menu, "Remove");
        assertEquals(removed, List.of("a"));
        assertEquals(panel.expressions(), List.of("b"));
    }

    @Test
    public void rightClickingBelowTheRowsTargetsNoRow() {
        panel.add("a");
        final JPopupMenu menu = panel.menuAt(new Point(10, 300));
        assertEquals(labels(menu), List.of("Add…", "Remove all"));
        assertEquals(panel.expressions(), List.of("a"));
    }

    @Test
    public void removeAllRemovesEveryWatch() {
        panel.add("a");
        panel.add("b");
        click(panel.menuAt(new Point(10, 300)), "Remove all");
        assertEquals(removed, List.of("a", "b"));
        assertEquals(panel.expressions(), List.of());
    }

    @Test
    public void anObjectValueOpensToShowItsProperties() {
        panel.add("items");
        panel.setValue(
                "items",
                new RemoteValue("object", "array", "Array", "Array(1)", null, null, "obj-1"));
        assertEquals(panel.rows(), List.of("items: Array(1)"));
        final JTree tree = (JTree) ((JScrollPane) panel.getComponent(0)).getViewport().getView();
        tree.expandRow(0);
        assertEquals(panel.rows(), List.of("items: Array(1)", "0: 1"));
    }

    @Test
    public void aValueThatCannotBeEvaluatedIsSaid() {
        panel.add("nope");
        panel.setError("nope", "(unavailable)");
        assertEquals(panel.rows(), List.of("nope: (unavailable)"));
    }

    @Test
    public void detachingDropsTheValuesButNotTheExpressions() {
        panel.add("items");
        panel.setValue(
                "items",
                new RemoteValue("object", "array", "Array", "Array(1)", null, null, "obj-1"));
        panel.clearValues();
        panel.forgetValues();
        assertEquals(panel.rows(), List.of("items"));
        assertEquals(panel.isCurrent(), true);
        assertEquals(panel.expressions(), List.of("items"));
    }
}

/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.panel;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import org.monflabs.mozilla.debugger.ui.model.CallFrame;
import org.monflabs.mozilla.debugger.ui.model.Scope;

/**
 * The selected frame's scopes as an expandable tree, like Chrome's Scope pane. Each scope and each
 * object is a node whose children are fetched when it is opened. A new pause or frame is merged
 * into the tree, which keeps open what was open; on resume the tree is kept, greyed, until the next
 * pause.
 */
final class ScopesPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient PropertyTree tree;

    ScopesPanel(final PropertyTree.PropertySupplier properties) {
        super(new BorderLayout());
        tree = new PropertyTree(properties);
        add(new JScrollPane(tree.tree), BorderLayout.CENTER);
    }

    /** Shows a frame's scope chain. */
    void setFrame(final CallFrame frame) {
        final List<PropertyTree.Row> rows = new ArrayList<>();
        String innermost = null;
        if (frame != null) {
            // several scopes can have the same label (closures): the nth of a label is its key
            final Map<String, Integer> seen = new HashMap<>();
            for (final Scope scope : frame.scopeChain()) {
                final String label = scope.label();
                final int nth = seen.merge(label, 1, Integer::sum);
                final String key = nth == 1 ? label : label + "#" + nth;
                rows.add(new PropertyTree.Row(key, label, scope.object()));
                if (innermost == null
                        && !"global".equals(scope.type())
                        && scope.object() != null
                        && scope.object().expandable()) {
                    innermost = key;
                }
            }
        }
        tree.setStale(false);
        tree.setRows(rows);
        if (innermost != null) {
            // the innermost scope opened the first time, as in Chrome: its variables are what one
            // looks for; closed by the user, it stays closed
            tree.openFirstTime(innermost);
        }
    }

    /** Shows the scopes as stale (resume): the next pause merges its own into them. */
    void clear() {
        tree.setStale(true);
    }

    /**
     * Empties the pane (detach). What was open is still remembered, for the next connection's
     * scopes.
     */
    void reset() {
        tree.setStale(false);
        tree.setRows(List.of());
    }

    /** The labels of the shown rows, scopes and their opened properties, for the tests. */
    List<String> rows() {
        return tree.rows();
    }

    /** Opens a shown row, as a click does, for the tests. */
    void expandRow(final int row) {
        tree.tree.expandRow(row);
    }

    /** Whether the rows are shown as current, for the tests. */
    boolean isCurrent() {
        return tree.tree.isEnabled();
    }
}

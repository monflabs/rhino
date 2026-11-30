/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.panel;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.tree.DefaultMutableTreeNode;
import org.monflabs.mozilla.debugger.ui.model.CallFrame;
import org.monflabs.mozilla.debugger.ui.model.Scope;

/**
 * The selected frame's scopes as an expandable tree, like Chrome's Scope pane. Each scope and each
 * object is a node whose children are fetched lazily when it is first expanded; the whole tree is
 * cleared on resume, when the object ids it holds go stale.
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
        tree.root.removeAllChildren();
        DefaultMutableTreeNode open = null;
        if (frame != null) {
            for (final Scope scope : frame.scopeChain()) {
                final DefaultMutableTreeNode node =
                        PropertyTree.node(scope.label(), scope.object());
                if (open == null && node.getChildCount() > 0 && !"global".equals(scope.type())) {
                    open = node;
                }
                tree.root.add(node);
            }
        }
        tree.model.reload();
        if (open != null) {
            // the innermost scope opened, as in Chrome: its variables are what one looks for
            tree.open(open);
        }
    }

    /** Empties the tree (resume: the ids are stale). */
    void clear() {
        tree.root.removeAllChildren();
        tree.model.reload();
    }

    /** The labels of the shown rows, scopes and their opened properties, for the tests. */
    List<String> rows() {
        return tree.rows();
    }
}

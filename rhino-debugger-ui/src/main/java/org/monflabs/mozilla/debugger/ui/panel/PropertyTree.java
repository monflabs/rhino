/* -*- Mode: java; tab-width: 8; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.debugger.ui.panel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JTree;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import org.monflabs.mozilla.debugger.ui.model.PropertyEntry;
import org.monflabs.mozilla.debugger.ui.model.RemoteValue;

/**
 * A tree of values whose objects fetch their properties when first opened: the Scope and Watch
 * panes. Its root is hidden; the panes add their own top-level rows.
 */
final class PropertyTree {

    /** Fetches an object's properties, calling back on the ui thread. */
    interface PropertySupplier {
        /**
         * @param objectId the object @param whenReady receives the properties
         */
        void fetch(String objectId, Consumer<List<PropertyEntry>> whenReady);
    }

    /** A tree node's payload: its label and, when expandable, the value behind it. */
    static final class Node {
        static final Object LOADING = "Loading…";
        final String label;
        final RemoteValue value;

        Node(final String label, final RemoteValue value) {
            this.label = label;
            this.value = value;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    final DefaultMutableTreeNode root = new DefaultMutableTreeNode("root");
    final DefaultTreeModel model = new DefaultTreeModel(root);
    final JTree tree = new JTree(model);
    private final PropertySupplier properties;

    PropertyTree(final PropertySupplier properties) {
        this.properties = properties;
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.addTreeWillExpandListener(
                new TreeWillExpandListener() {
                    @Override
                    public void treeWillExpand(final TreeExpansionEvent event) {
                        expand((DefaultMutableTreeNode) event.getPath().getLastPathComponent());
                    }

                    @Override
                    public void treeWillCollapse(final TreeExpansionEvent event) {
                        // nothing
                    }
                });
    }

    /** A node for a value: one that can be opened when the value is an object. */
    static DefaultMutableTreeNode node(final String label, final RemoteValue value) {
        final DefaultMutableTreeNode node = new DefaultMutableTreeNode(new Node(label, value));
        if (value != null && value.expandable()) {
            node.add(new DefaultMutableTreeNode(Node.LOADING));
        }
        return node;
    }

    /** Opens a node, fetching its properties. */
    void open(final DefaultMutableTreeNode node) {
        tree.expandPath(new TreePath(node.getPath()));
    }

    private void expand(final DefaultMutableTreeNode node) {
        if (node.getChildCount() != 1
                || !(node.getFirstChild() instanceof DefaultMutableTreeNode child)
                || child.getUserObject() != Node.LOADING) {
            return;
        }
        if (!(node.getUserObject() instanceof Node info)
                || info.value == null
                || info.value.objectId() == null) {
            return;
        }
        properties.fetch(
                info.value.objectId(),
                entries -> {
                    node.removeAllChildren();
                    for (final PropertyEntry entry : entries) {
                        node.add(node(entry.name() + ": " + display(entry), entry.value()));
                    }
                    if (node.getChildCount() == 0) {
                        node.add(new DefaultMutableTreeNode(new Node("(no properties)", null)));
                    }
                    model.reload(node);
                    tree.expandPath(new TreePath(node.getPath()));
                });
    }

    private static String display(final PropertyEntry entry) {
        if (entry.wasThrown()) {
            return "(throws)";
        }
        return entry.value() == null ? "undefined" : entry.value().display();
    }

    /** The labels of the shown rows, for the tests. */
    List<String> rows() {
        final List<String> rows = new ArrayList<>();
        for (int i = 0; i < tree.getRowCount(); i++) {
            rows.add(String.valueOf(tree.getPathForRow(i).getLastPathComponent()));
        }
        return rows;
    }
}

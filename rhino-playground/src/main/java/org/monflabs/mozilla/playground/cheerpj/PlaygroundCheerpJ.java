/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.monflabs.mozilla.playground.cheerpj;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import org.monflabs.mozilla.playground.Playground;
import org.monflabs.mozilla.playground.ui.PlaygroundFrame;

/**
 * The playground as CheerpJ runs it in a web page: the desktop application, undecorated and
 * maximized so that it fills the page, and interpreted: the call sites of the compiled classes
 * (invokedynamic, linked by Dynalink) fail there with "uninitialized call site". The page passes
 * {@code --dark} or {@code --light}.
 */
public final class PlaygroundCheerpJ {
    private PlaygroundCheerpJ() {}

    /**
     * Opens the playground over the whole page.
     *
     * @param args {@code --dark} or {@code --light} to force the theme; otherwise the system's.
     *     {@code --sample=NAME} opens that sample: the page passes the {@code sample} parameter of
     *     its URL
     */
    public static void main(String[] args) {
        Playground.open(
                args,
                frame -> {
                    // the URL names the sample shown, so that it can be bookmarked
                    frame.onSampleShown(s -> showInUrl(s.urlName(), s.title()));
                    frame.setUndecorated(true);
                    frame.interpretedOnly(
                            "Interpreted only in the browser: CheerpJ cannot link the call sites"
                                    + " (invokedynamic) of the compiled classes");
                    // the page opens the documentation site in a browser tab of its own
                    frame.onDocumentation(
                            () -> {
                                if (openDocumentation() == 0) {
                                    JOptionPane.showMessageDialog(
                                            frame,
                                            "The browser blocked the new tab: the documentation"
                                                    + " is at "
                                                    + PlaygroundFrame.DOCUMENTATION,
                                            "Documentation",
                                            JOptionPane.INFORMATION_MESSAGE);
                                }
                            });
                    frame.noExternalDebugger(
                            "Not in the browser: a web page cannot accept the connection of"
                                    + " Chrome DevTools or an IDE. Run the desktop playground to"
                                    + " debug from them");
                    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                });
    }

    /**
     * Sets the {@code sample} parameter of the page's URL, without a reload or a history entry, and
     * the page's title. Implemented in JavaScript by the page (playground/index.html).
     *
     * @param name the sample's name in the URL
     * @param title the sample's title
     */
    static native void showInUrl(String name, String title);

    /**
     * Opens the documentation site in a new tab. Implemented in JavaScript by the page
     * (playground/index.html).
     *
     * @return 1 when the tab opened, 0 when the browser blocked it
     */
    static native int openDocumentation();
}

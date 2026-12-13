package de.waterdu.aquagyms.editor;

import de.waterdu.atlantis.ui.api.Page;

/**
 * A page whose slots {@link PermGates} can lock. A click on a locked slot does nothing.
 */
public interface GatedPage extends Page {

    /**
     * Gets the page number that the gates of a page of group 0 use. All pages use the gates of page 0, unless the page
     * changes this.
     *
     * @param page the page of group 0
     * @return the page number of the gates
     */
    default int gatePage(int page) {
        return 0;
    }
}

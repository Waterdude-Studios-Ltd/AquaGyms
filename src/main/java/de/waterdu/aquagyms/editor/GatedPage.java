package de.waterdu.aquagyms.editor;

import de.waterdu.atlantis.ui.api.Page;

/**
 * A page whose slots {@link PermGates} can lock. A click on a locked slot does nothing.
 */
public interface GatedPage extends Page {

    /**
     * @return the page number that the gates of this page use
     */
    default int gatePage() {
        return 0;
    }
}

package com._5v14t.protunes;

import com._5v14t.protunes.ui.ProTunesApplication;
import javafx.application.Application;

/**
 * Starts the ProTunes desktop application.
 *
 * <p>This small class gives Java a simple entry point and hands control to the
 * application's main JavaFX class.</p>
 */
public class Launcher {
    /**
     * Opens ProTunes using the normal desktop application startup process.
     *
     * @param args optional startup values supplied when the application is launched
     */
    public static void main(String[] args) {
        Application.launch(ProTunesApplication.class, args);
    }
}

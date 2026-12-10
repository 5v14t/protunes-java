package com._5v14t.protunes.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

/**
 * Creates and shows the main ProTunes application window.
 */
public class ProTunesApplication extends Application {
    /**
     * Loads the main layout and displays it in the supplied application window.
     *
     * @param stage the window in which ProTunes should appear
     * @throws IOException when the main layout cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("ProTunes.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.initStyle(StageStyle.EXTENDED);
        stage.setTitle("ProTunes");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(520);
        stage.show();
    }
}

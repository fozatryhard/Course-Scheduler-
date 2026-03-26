package com.scheduler;

import com.scheduler.service.SchedulerFacade;
import com.scheduler.ui.SchedulerAppView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        SchedulerFacade facade = new SchedulerFacade();
        SchedulerAppView view = new SchedulerAppView(facade);
        Scene scene = new Scene(view.getRoot(), 1380, 860);
        String css = getClass().getResource("/styles/app.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Smart Course Scheduler");
        stage.setScene(scene);
        stage.setMinWidth(1180);
        stage.setMinHeight(760);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

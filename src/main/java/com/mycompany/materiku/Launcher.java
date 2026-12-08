/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.materiku;

/**
 *
 * @author ASUS
 */
import com.mycompany.materiku.controller.MateriController;
import com.mycompany.materiku.model.MateriModel;
import com.mycompany.materiku.view.MateriView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        MateriView view = new MateriView();
        MateriModel model = new MateriModel();

        view.setJendela(stage);

        new MateriController(view, model, getHostServices());

        Scene scene = new Scene(view.getLayoutUtama(), 1200, 750);

        stage.setTitle("MateriKu - Arsip Materi Kuliah");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(600);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
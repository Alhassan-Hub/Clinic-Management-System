/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.util;

/**
 *
 * @author New
 */


import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.imageio.ImageIO;
import java.io.File;

/**
 * A modern square drag-to-crop image cropper for JavaFX.
 */
public class ImageCropper {

    public static File openCropWindow(Image image, File destinationFile) {
        Stage stage = new Stage(StageStyle.DECORATED);
        stage.setTitle("Crop Profile Image");
        stage.initModality(Modality.APPLICATION_MODAL);

        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(500);
        imageView.setFitHeight(400);

        // ======= Cropping Rectangle =======
        Rectangle cropRect = new Rectangle(150, 150, 200, 200);
        cropRect.setStroke(Color.DEEPSKYBLUE);
        cropRect.setStrokeWidth(2);
        cropRect.setFill(Color.color(0, 0, 0, 0.2));

        Pane overlayPane = new Pane(imageView, cropRect);

        // ======= Drag functionality =======
        final double[] offset = new double[2];
        cropRect.setOnMousePressed(e -> {
            offset[0] = e.getX() - cropRect.getX();
            offset[1] = e.getY() - cropRect.getY();
        });

        cropRect.setOnMouseDragged(e -> {
            double newX = e.getX() - offset[0];
            double newY = e.getY() - offset[1];
            newX = Math.max(0, Math.min(newX, imageView.getFitWidth() - cropRect.getWidth()));
            newY = Math.max(0, Math.min(newY, imageView.getFitHeight() - cropRect.getHeight()));
            cropRect.setX(newX);
            cropRect.setY(newY);
        });

        // ======= Buttons =======
        Button btnSave = new Button("Save Cropped Image");
        Button btnCancel = new Button("Cancel");

        HBox controls = new HBox(10, btnSave, btnCancel);
        controls.setStyle("-fx-alignment: center; -fx-padding: 10;");

        BorderPane root = new BorderPane();
        root.setCenter(overlayPane);
        root.setBottom(controls);
        Scene scene = new Scene(root, 550, 480, Color.WHITE);
        stage.setScene(scene);

        final File[] result = {null};

        btnSave.setOnAction(e -> {
            try {
                // Map crop rectangle to actual image coordinates
                double scaleX = image.getWidth() / imageView.getBoundsInParent().getWidth();
                double scaleY = image.getHeight() / imageView.getBoundsInParent().getHeight();

                double x = cropRect.getX() * scaleX;
                double y = cropRect.getY() * scaleY;
                double width = cropRect.getWidth() * scaleX;
                double height = cropRect.getHeight() * scaleY;

                SnapshotParameters params = new SnapshotParameters();
                params.setViewport(new Rectangle2D(x, y, width, height));
                WritableImage cropped = new WritableImage((int) width, (int) height);
                imageView.snapshot(params, cropped);

                ImageIO.write(SwingFXUtils.fromFXImage(cropped, null), "png", destinationFile);
                result[0] = destinationFile;
                stage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnCancel.setOnAction(e -> stage.close());

        stage.showAndWait();
        return result[0];
    }
}

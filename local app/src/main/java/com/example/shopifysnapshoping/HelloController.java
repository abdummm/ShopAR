package com.example.shopifysnapshoping;

import com.jfoenix.controls.JFXButton;
import io.github.palexdev.materialfx.controls.MFXProgressSpinner;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class HelloController {
    @FXML
    public ImageView image_view_showing_shopify_logo;

    @FXML
    public Label text_saying_we_love_shopify_snap;

    @FXML
    public ImageView image_view_showing_the_snap_chat_logo;

    @FXML
    public JFXButton upload_image;

    @FXML
    public VBox vbox_with_everything;

    @FXML
    public MFXProgressSpinner progress_indicator_first_loading_screen;

    @FXML
    public VBox loading_stuff;
}

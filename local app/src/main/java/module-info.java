module com.example.shopifysnapshoping {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.jfoenix;
    requires java.desktop;
    requires javafx.swing;
    requires okhttp3;
    requires org.apache.commons.io;
    requires com.google.gson;
    requires MaterialFX;


    opens com.example.shopifysnapshoping to javafx.fxml;
    exports com.example.shopifysnapshoping;
}
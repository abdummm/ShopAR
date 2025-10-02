package com.example.shopifysnapshoping;

import com.google.gson.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import okhttp3.*;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HelloApplication extends Application {
    private final static double screen_width_multiplier = 0.55D;
    private final static double screen_height_multiplier = 0.55D;
    private final static String api_key = "msy_UQj64ZZZYwHPLDgRrCb6op9AlFkBY7XrgXe1";

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), Screen.getPrimary().getBounds().getWidth() * screen_width_multiplier, Screen.getPrimary().getBounds().getHeight() * screen_height_multiplier);
        stage.setTitle("We love Shopify ❤️");
        stage.setScene(scene);
        stage.show();
        HelloController helloController = fxmlLoader.getController();
        set_the_logo_at_the_start(helloController);
        listen_to_upload_button_clicked(helloController);
        make_temp_dir();
        clear_temp_directory();
        call_the_second_set_of_apis(helloController, "0199466b-eee1-7ca4-af08-0046cad63b4b");
    }

    private void set_the_logo_at_the_start(HelloController helloController) {
        File file = new File("src/main/resources/Shopify_icon.png");
        Image image = new Image(file.toURI().toString());
        image = remove_transparent_pixels(image);
        helloController.image_view_showing_shopify_logo.setImage(image);
        helloController.image_view_showing_shopify_logo.setFitHeight(250);
        helloController.image_view_showing_shopify_logo.setFitWidth(250);
    }

    private Image remove_transparent_pixels(Image image) {
        int min_x = Integer.MAX_VALUE;
        int min_y = Integer.MAX_VALUE;
        int max_x = 0;
        int max_y = 0;
        PixelReader pixelReader = image.getPixelReader();
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                if (!pixelReader.getColor(i, j).equals(Color.TRANSPARENT) && !pixelReader.getColor(i, j).equals(Color.WHITE)) {
                    min_x = Math.min(min_x, i);
                    max_x = Math.max(max_x, i);
                    min_y = Math.min(min_y, j);
                    max_y = Math.max(max_y, j);
                }
            }
        }
        WritableImage writableImage = new WritableImage(max_x - min_x, max_y - min_y);
        PixelWriter pixelWriter = writableImage.getPixelWriter();
        for (int i = 0; i < writableImage.getWidth(); i++) {
            for (int j = 0; j < writableImage.getHeight(); j++) {
                pixelWriter.setColor(i, j, pixelReader.getColor(i + min_x, j + min_y));
            }
        }
        return writableImage;
    }

    private void listen_to_upload_button_clicked(HelloController helloController) {
        helloController.upload_image.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                uplaod_media_has_been_clicked(helloController);
            }
        });
    }

    private void uplaod_media_has_been_clicked(HelloController helloController) {
        FileChooser fileChooser = new FileChooser();
        FileChooser.ExtensionFilter image_filter;
        if (is_this_a_mac_device()) {
            image_filter = new FileChooser.ExtensionFilter("Image Files (*.png, *.jpg, *.jpeg, *.heic)", "*.png", "*.PNG", "*.jpg", "*.JPG", "*.jpeg", "*.JPEG", "*.heic", "*.HEIC");
        } else {
            image_filter = new FileChooser.ExtensionFilter("Image Files (*.png, *.jpg, *.jpeg)", "*.png", "*.PNG", "*.jpg", "*.JPG", "*.jpeg", "*.JPEG");
        }
        fileChooser.getExtensionFilters().addAll(image_filter);
        List<File> files = fileChooser.showOpenMultipleDialog(null);
        process_the_files(files, helloController);
    }

    private boolean is_this_a_mac_device() {
        if (System.getProperty("os.name") == null) {
            return false;
        }
        return System.getProperty("os.name").toLowerCase().contains("mac");
    }

    private void process_the_files(List<File> files, HelloController helloController) {
        if (files != null && !files.isEmpty()) {
            helloController.loading_stuff.setVisible(true);
            helloController.vbox_with_everything.setVisible(false);
            helloController.vbox_with_everything.setManaged(false);
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.submit(() -> {
                try {
                    for (File file : files) {
                        String fileName_lower_case = file.getName().toLowerCase();
                        String extension = return_file_extension(fileName_lower_case);
                        Image image;
                        if (fileName_lower_case.endsWith("heic")) {
                            File new_jpg_file = new File("temp/converted images/".concat(UUID.randomUUID().toString()).concat(".jpg"));
                            new_jpg_file.deleteOnExit();
                            convertHeicToJpg(file, new_jpg_file);
                            image = new Image(new FileInputStream(new_jpg_file));
                            extension = "jpg";
                        } else if (fileName_lower_case.endsWith("png")) {
                            File new_jpg_file = new File("temp/converted images/".concat(UUID.randomUUID().toString()).concat(".jpg"));
                            new_jpg_file.deleteOnExit();
                            convert_png_to_jpg(file, new_jpg_file);
                            image = new Image(new FileInputStream(new_jpg_file));
                            extension = "jpg";
                        } else {
                            image = new Image(new FileInputStream(file));
                        }
                        do_the_api_calls(image, helloController, extension);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            executor.shutdown();
        }
    }

    private void convertHeicToJpg(File old_file, File new_file) {
        try {
            String format = "jpg";
            if (new_file.getName().toLowerCase().endsWith("png")) {
                format = "png";
            } else if (new_file.getName().toLowerCase().endsWith("jpg")) {
                format = "jpeg";
            }
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "sips",
                    "-s", "format", format,
                    old_file.getAbsolutePath(),
                    "--out",
                    new_file.getAbsolutePath()
            );
            processBuilder.redirectErrorStream(true); // Merge error and output
            Process process = processBuilder.start();

            // Optional: Read output if you want to debug
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.err.println("HEIC to JPG image conversion failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void convert_png_to_jpg(File old_file, File new_file) {
        ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg",
                "-i", old_file.getAbsolutePath(),
                "-vf", "format=yuva444p,geq='if(lte(alpha(X,Y),16),255,p(X,Y))':'if(lte(alpha(X,Y),16),128,p(X,Y))':'if(lte(alpha(X,Y),16),128,p(X,Y))'",
                new_file.getAbsolutePath()
        );
        pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        pb.redirectError(ProcessBuilder.Redirect.DISCARD);
        try {
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        System.err.println("A problem happened when converting pngs to jpgs. Please restart the program.");
                    }
                });
                throw new RuntimeException("FFmpeg failed to convert image!");
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private String convert_an_image_to_base64(Image image) {
        BufferedImage buffered_image = image_to_buffered_image(image);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ImageIO.write(buffered_image, "jpg", baos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        byte[] imageBytes = baos.toByteArray();
        save_base64_to_file(Base64.getEncoder().encodeToString(imageBytes), "output.txt");
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    private void do_the_api_calls(Image image, HelloController helloController, String file_extension) {
        OkHttpClient client = new OkHttpClient();
        String base_64_image = convert_an_image_to_base64(image);
        JsonObject payload = new JsonObject();
        payload.addProperty("image_url", "data:image/" + file_extension + ";base64," + base_64_image);
        payload.addProperty("enable_pbr", true);
        payload.addProperty("should_remesh", true);
        payload.addProperty("should_texture", true);
        payload.addProperty("target_polycount", 2500);

        RequestBody body = RequestBody.create(
                payload.toString(), MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url("https://api.meshy.ai/openapi/v1/image-to-3d")
                .post(body)
                .addHeader("Authorization", "Bearer " + api_key)
                .addHeader("Content-Type", "application/json")
                .build();
        try {
            Response response = client.newCall(request).execute();
            if (!response.isSuccessful()) {
                throw new RuntimeException("Unexpected code " + response);
            } else {
                String responseBody = response.body().string();
                System.out.println("Response body: " + responseBody);
                Thread.sleep(60000);
                //call_the_second_set_of_apis(helloController, responseBody);
                call_the_streaming_api(helloController,responseBody);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void webiste_url(Image image, HelloController helloController) {
        OkHttpClient client = new OkHttpClient();
        String base_64_image = convert_an_image_to_base64(image);
        JsonObject payload = new JsonObject();
        payload.addProperty("image_url", "data:image/jpeg;base64," + base_64_image);
        payload.addProperty("enable_pbr", true);
        payload.addProperty("should_remesh", true);
        payload.addProperty("should_texture", true);

        RequestBody body = RequestBody.create(
                payload.toString(), MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url("https://api.meshy.ai/openapi/v1/image-to-3d")
                .post(body)
                .addHeader("Authorization", "Bearer " + api_key)
                .addHeader("Content-Type", "application/json")
                .build();
        try {
            Response response = client.newCall(request).execute();
            if (!response.isSuccessful()) {
                throw new RuntimeException("Unexpected code " + response);
            } else {
                String responseBody = response.body().string();
                System.out.println("Response body: " + responseBody);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void call_the_second_set_of_apis(HelloController helloController, String token) {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url("https://api.meshy.ai/openapi/v1/image-to-3d/" + token)
                .get()
                .addHeader("Authorization", "Bearer " + api_key)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String resp = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                System.err.println("HTTP " + response.code() + " - " + response.message());
                System.err.println("Body: " + resp);
                return;
            }
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonElement jsonElement = JsonParser.parseString(resp);
            String prettyJson = gson.toJson(jsonElement);
            System.out.println("OK: " + prettyJson);
            // resp contains fields like status, model_urls.glb/fbx/obj/usdz, thumbnail_url, etc.
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void call_the_streaming_api(HelloController helloController, String token) {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url("https://api.meshy.ai/openapi/v1/image-to-3d/" + token + "/stream")
                .get()
                .addHeader("Authorization", "Bearer " + api_key)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String resp = response.body() != null ? response.body().string() : "";
                System.err.println("HTTP " + response.code() + " - " + response.message());
                System.err.println("Body: " + resp);
                return;
            }

            if (response.body() != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.body().byteStream()))) {
                    String line;
                    Gson gson = new GsonBuilder().setPrettyPrinting().create();

                    while ((line = reader.readLine()) != null) {
                        if (!line.isBlank()) {
                            try {
                                JsonElement jsonElement = JsonParser.parseString(line);
                                String prettyJson = gson.toJson(jsonElement);
                                System.out.println("Stream: " + prettyJson);
                            } catch (Exception ex) {
                                // If the line isn’t valid JSON (some servers send keep-alive chars)
                                System.out.println("Stream (raw): " + line);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private BufferedImage image_to_buffered_image(Image image) {
        return SwingFXUtils.fromFXImage(image, null);
    }

    private void clear_temp_directory() {
        File converted_images_file = new File("temp/converted images/");
        if (converted_images_file.exists() && converted_images_file.isDirectory()) {
            try {
                FileUtils.cleanDirectory(converted_images_file);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void make_temp_dir() {
        File directory = new File("temp/");
        File converted_images_file = new File("temp/converted images");
        if (!directory.exists()) {
            directory.mkdirs();
        }
        if (!converted_images_file.exists()) {
            converted_images_file.mkdirs();
        }
    }

    private void save_base64_to_file(String base64String, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(base64String);
        } catch (IOException e) {
            throw new RuntimeException("Error saving Base64 string to file", e);
        }
    }

    private String return_file_extension(String filePath) {
        String extension = FilenameUtils.getExtension(filePath);
        return extension;
    }
}

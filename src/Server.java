import java.io.*;
import java.net.*;
import java.util.LinkedList;
import java.util.Queue;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Server extends Application {

    private static final int PORT = 6000;
    private static final int FPS = 25;

    private static Queue<Image> imageQueue = new LinkedList<>();
    private static ImageView imageView = new ImageView();

    public static void main(String[] args) {
        // Start server thread
        new Thread(() -> startServer()).start();

        // Start JavaFX UI
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(800);

        StackPane root = new StackPane(imageView);
        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Video Stream Player");
        stage.setScene(scene);
        stage.show();

        // Timer to show frames at constant FPS
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(
                        javafx.util.Duration.millis(1000.0 / FPS),
                        e -> showNextFrame()
                )
        );
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();
    }

    private void showNextFrame() {
        Image img = imageQueue.poll();
        if (img != null) {
            imageView.setImage(img);
        }
    }

    private static void startServer() {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Server running on port " + PORT);

            Socket socket = server.accept();
            System.out.println("Client connected!");

            DataInputStream dis = new DataInputStream(socket.getInputStream());

            long startTime = System.currentTimeMillis();
            int frameCount = 0;

            while (true) {
                int size;

                try {
                    size = dis.readInt();
                } catch (EOFException e) {
                    break;
                }

                byte[] buffer = new byte[size];
                int received = 0;

                while (received < size) {
                    int r = dis.read(buffer, received, size - received);
                    if (r == -1) throw new IOException("Client disconnected");
                    received += r;
                }

                Image img = new Image(new ByteArrayInputStream(buffer));

                synchronized (imageQueue) {
                    imageQueue.add(img);
                }

                frameCount++;
                System.out.println("Received frame " + frameCount);
            }

            long endTime = System.currentTimeMillis();
            System.out.println("\n==== SERVER Report ====");
            System.out.println("Total frames: " + frameCount);
            System.out.println("Total receive time: " + (endTime - startTime) + " ms");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

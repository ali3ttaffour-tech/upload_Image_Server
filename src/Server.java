import java.io.*;
import java.net.*;
import java.util.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Server extends Application {

    private static final int PORT = 6000;
    private static final int FPS = 25; // معدل الإطارات الطبيعي
    private static ImageView imageView = new ImageView();
    private static Queue<Image> imageQueue = new LinkedList<>();

    public static void main(String[] args) {
        new Thread(Server::startServer).start();
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        StackPane root = new StackPane(imageView);
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Live Video Display");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Timer لعرض الصور بمعدل FPS ثابت
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.millis(1000.0 / FPS), e -> displayNextImage())
        );
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();
    }

    private static void displayNextImage() {
        Image img = imageQueue.poll();
        if (img != null) {
            imageView.setImage(img);
        }
    }

    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            Socket socket = serverSocket.accept();
            System.out.println("Client connected: " + socket.getInetAddress());

            DataInputStream dis = new DataInputStream(socket.getInputStream());
            long totalStartTime = System.currentTimeMillis();
            int count = 0;

            while (true) {
                int size;
                try {
                    size = dis.readInt();
                } catch (EOFException e) {
                    break;
                }

                byte[] data = new byte[size];
                long frameStart = System.currentTimeMillis();
                dis.readFully(data);
                long frameEnd = System.currentTimeMillis();

                Image img = new Image(new ByteArrayInputStream(data));
                imageQueue.add(img);
                count++;
                System.out.println("Received frame " + count + " in " + (frameEnd - frameStart) + " ms");
            }

            long totalEndTime = System.currentTimeMillis();
            System.out.println("All images received in " + (totalEndTime - totalStartTime) + " ms");
            socket.close();
            System.out.println("Client disconnected.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

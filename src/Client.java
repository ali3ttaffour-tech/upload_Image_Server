import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Arrays;

public class Client {
    private static final int PORT = 6000;
    private static final int FPS = 25;

    public static void main(String[] args) throws IOException, InterruptedException {
        Socket socket = new Socket("localhost", PORT);
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        File folder = new File("C:\\client_images");
        File[] images = folder.listFiles((dir, name) -> name.endsWith(".jpg") || name.endsWith(".png"));

        if (images == null || images.length == 0) {
            System.out.println("No images found.");
            socket.close();
            return;
        }

        Arrays.sort(images, (a, b) -> a.getName().compareTo(b.getName()));

        long startTime = System.currentTimeMillis();

        for (File file : images) {
            byte[] data = Files.readAllBytes(file.toPath());
            dos.writeInt(data.length);
            dos.write(data);
            System.out.println("Sent: " + file.getName());

            // تأخير لضبط FPS الطبيعي
            Thread.sleep(1000 / FPS);
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Total transfer time: " + (endTime - startTime) + " ms (" + (endTime - startTime)/1000.0 + " s)");

        dos.close();
        socket.close();
    }
}

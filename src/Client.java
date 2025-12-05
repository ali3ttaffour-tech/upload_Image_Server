import java.io.*;
import java.net.*;
import java.util.Arrays;

public class Client {
    private static final int PORT = 6000;
    private static final int BUFFER_SIZE = 8192; // 8KB

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", PORT);
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        File folder = new File("C:\\client_images");
        File[] images = folder.listFiles((d, n) -> n.endsWith(".png") || n.endsWith(".jpg"));

        if (images == null || images.length == 0) {
            System.out.println("No frames found!");
            return;
        }

        Arrays.sort(images, (a, b) -> a.getName().compareTo(b.getName()));

        long start = System.currentTimeMillis();
        int count = 0;

        byte[] buffer = new byte[BUFFER_SIZE];

        for (File img : images) {

            FileInputStream fis = new FileInputStream(img);
            int fileSize = (int) img.length();

            // أرسل حجم الصورة
            dos.writeInt(fileSize);

            // أرسل الصورة على شكل أجزاء
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
            }

            fis.close();

            count++;
            System.out.println("Sent: " + img.getName());
        }

        long end = System.currentTimeMillis();

        System.out.println("\n==== Client Report ====");
        System.out.println("Frames sent: " + count);
        System.out.println("Total time: " + (end - start) + " ms");

        socket.close();
    }
}

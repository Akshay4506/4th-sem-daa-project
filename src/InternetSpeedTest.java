import java.io.*;
import java.net.URL;
import java.net.URLConnection;

public class InternetSpeedTest {
    public static int getInternetSpeed() {
        String testUrl = "https://proof.ovh.net/files/1Mb.dat"; // Smaller file for faster testing
        byte[] buffer = new byte[4096]; // 4KB buffer
        long startTime = System.nanoTime();
        int bytesRead, totalBytes = 0;

        try {
            URL url = new URL(testUrl);
            URLConnection connection = url.openConnection();
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setConnectTimeout(10000); // 10 sec timeout
            connection.setReadTimeout(15000); // 15 sec timeout

            InputStream inputStream = connection.getInputStream();

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                totalBytes += bytesRead;
            }
            inputStream.close();
        } catch (IOException e) {
            System.out.println("Error checking internet speed: " + e.getMessage());
            return -1; // Error
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000; // Convert to milliseconds

        if (durationMs == 0) durationMs = 1; // Avoid division by zero
        return (int) ((totalBytes / durationMs) * 8 / 1000); // Convert bytes/ms to kbps
    }

    public static void main(String[] args) {
        int speed = getInternetSpeed();
        if (speed == -1) {
            System.out.println("Failed to measure speed. Check your internet connection.");
        } else {
            System.out.println("Measured Internet Speed: " + speed + " kbps");
        }
    }
}

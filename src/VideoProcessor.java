import java.io.*;
import java.util.Scanner;

public class VideoProcessor {

    public static int getNetworkSpeed(File videoFile) {
        if (!videoFile.exists() || videoFile.length() == 0 || !videoFile.canRead()) {
            System.out.println("File is unreadable or empty.");
            return 0;
        }

        long startTime = System.nanoTime();
        long fileSize = videoFile.length();

        try (FileInputStream fis = new FileInputStream(videoFile)) {
            byte[] buffer = new byte[4096];
            while (fis.read(buffer) != -1) {}
        } catch (IOException e) {
            return 1000; // Return minimum if file can't be read
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // ✅ Safe checks
        if (durationMs == 0) durationMs = 1;
        if (fileSize == 0) return 1000;  // Avoid division by zero if file is empty

        return (int) ((fileSize / durationMs) * 8 / 1000); // Speed in kbps
    }

        public static int getNetworkLatency(FileInputStream fis) throws IOException {
        long startTime = System.nanoTime();
        byte[] buffer = new byte[1024];
        fis.read(buffer);

        try {
            Thread.sleep(5);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.nanoTime();
        return (int) ((endTime - startTime) / 1_000_000);
    }

    public static int calculateMotionIntensity(byte[] frame1, byte[] frame2) {
        int motionSum = 0;
        int length = Math.min(frame1.length, frame2.length);

        for (int i = 0; i < length; i++) {
            motionSum += Math.abs((frame1[i] & 0xFF) - (frame2[i] & 0xFF));
        }
        return motionSum / length;
    }

    public static String adjustBitrate(int motionIntensity, int networkSpeed) {
        if (networkSpeed > 5000) {
            return motionIntensity > 50 ? "6000 kbps - 1080p" : "5000 kbps - 1080p";
        } else if (networkSpeed > 2500) {
            return motionIntensity > 30 ? "3500 kbps - 720p" : "2500 kbps - 720p";
        } else {
            return "1500 kbps - 480p";
        }
    }

    public static String addParityBits(String data) {
        int parity = 0;
        for (char bit : data.toCharArray()) {
            parity ^= (bit - '0');
        }
        return data + parity;
    }

    public static boolean checkParity(String data) {
        int parity = 0;
        for (char bit : data.toCharArray()) {
            parity ^= (bit - '0');
        }
        return parity == 0;
    }

    public static int adjustBufferSize(int latency) {
        if (latency < 100) return 3;
        else if (latency < 300) return 5;
        else return 7;
    }

    public static String adjustFrameRate(int motionIntensity) {
        if (motionIntensity > 50) return "60 FPS";
        else if (motionIntensity > 30) return "30 FPS";
        else return "15 FPS";
    }

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the path to the video file: ");
        String filePath = scanner.nextLine();

        File videoFile = new File(filePath);
        if (!videoFile.exists()) {
            System.out.println("File not found. Please check the path and try again.");
            return;
        }

        FileInputStream fis = new FileInputStream(videoFile);

        final int FRAME_SIZE = 1024;
        byte[] prevFrame = new byte[FRAME_SIZE];
        byte[] currentFrame = new byte[FRAME_SIZE];

        int frameIndex = 1;

        while (fis.read(currentFrame) != -1) {
            int networkSpeed = getNetworkSpeed(videoFile);
            int latency = getNetworkLatency(fis);

            System.out.println("Frame " + frameIndex);
            System.out.println("Detected Network Speed: " + networkSpeed + " kbps");
            System.out.println("Detected Network Latency: " + latency + " ms");

            if (frameIndex == 1) {
                System.out.println("First frame detected. No motion estimation.");
            } else {
                int motionIntensity = calculateMotionIntensity(prevFrame, currentFrame);
                System.out.println("Motion Intensity: " + motionIntensity);

                String bitrate = adjustBitrate(motionIntensity, networkSpeed);
                System.out.println("Selected Bitrate: " + bitrate);

                String videoPacket = "1011010";
                String encodedPacket = addParityBits(videoPacket);
                System.out.println("Encoded Packet: " + encodedPacket);

                if (Math.random() < 0.3) {
                    encodedPacket = encodedPacket.substring(0, 3) + "0" + encodedPacket.substring(4);
                    System.out.println("Corrupted Packet: " + encodedPacket);
                }

                if (checkParity(encodedPacket)) {
                    System.out.println("No errors detected.");
                } else {
                    System.out.println("Error detected! Requesting retransmission.");
                }

                int bufferSize = adjustBufferSize(latency);
                System.out.println("Adjusted Buffer Size: " + bufferSize + " MB");

                String frameRate = adjustFrameRate(motionIntensity);
                System.out.println("Selected Frame Rate: " + frameRate);
            }

            System.out.println("--------------------------------------------------");

            System.out.println("Options:");
            System.out.println("1 - View Next Frame");
            System.out.println("2 - Exit Program");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            if (choice == 2) {
                System.out.println("Exiting program...");
                break;
            }

            System.arraycopy(currentFrame, 0, prevFrame, 0, FRAME_SIZE);
            frameIndex++;
        }

        fis.close();
        scanner.close();
    }
}

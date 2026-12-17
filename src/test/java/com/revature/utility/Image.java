package com.revature.utility;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;

public class Image {
    private static final String imageRoot = "src/test/resources/images/";

    /**
     * This static method takes an image stored in src/test/resources/images
     * and returns a byte array of that image
     * @param filename The name of the file
     * @param imageType The image type of the file
     * @return The byte array of the image data
     * @throws IOException In case the image cannot be found or something else goes wrong
     */
    public static byte[] convertImageToByteArray(String filename, String imageType) throws IOException {
        String path = imageRoot + filename;
        BufferedImage bufferedImage = ImageIO.read(new File(path));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        ImageIO.write(bufferedImage, imageType.toLowerCase(Locale.ROOT), baos);

        return baos.toByteArray();
    }

    /**
     * This static method takes an image stored in src/test/resources/images
     * and returns a Base64-encoded String of that image
     * @param filename The name of the file
     * @return The Base64-encoded image string
     * @throws IOException In case the image cannot be found or something else goes wrong
     */
    public static String convertImageToBase64String(String filename) throws IOException {
        String path = imageRoot + filename;
        byte[] imageBytes = Files.readAllBytes(Path.of(path));

        // Encode bytes into Base64
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    public static void main(String[] args) {
        try {
            String image = convertImageToBase64String("JPG-Planet.jpg");
            System.out.println(image);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}

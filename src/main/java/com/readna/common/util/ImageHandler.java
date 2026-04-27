package com.readna.common.util;

import com.readna.common.exception.ApiException;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class ImageHandler {

    public static String saveImageFromUrl(String imageUrl, String outputPath) {
        try {
            Path path = Path.of(outputPath);
            Files.createDirectories(path);

            URL url = URI.create(imageUrl).toURL();
            URLConnection conn = url.openConnection();
            String contentType = conn.getContentType();

            if (contentType != null && contentType.startsWith("image/")) {
                String extension = contentType.substring(6).split(";")[0];
                String filename = UUID.randomUUID() + "." + extension;

                Path targetPath = path.resolve(filename);

                try (InputStream in = conn.getInputStream()) {
                    Files.copy(in, targetPath);
                }
                return filename;
            }
            return null;
        } catch (IOException e) {
            throw new RuntimeException("Unable to save image", e);
        }
    }

    public static String saveImageAsWebp(MultipartFile imageFile, String outputPath) {

        try {
            Path path = Path.of(outputPath);
            Files.createDirectories(path);

            String newFileName = UUID.randomUUID() + ".webp";
            Path targetPath = path.resolve(newFileName);

            byte[] compressedImage = convertToWebp(imageFile);
            Files.write(targetPath, compressedImage);

            return newFileName;
        } catch (IOException e) {
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "IMAGE_SAVE_ERROR",
                    "Не вдалося зберегти зображення");
        }
    }

    private static byte[] convertToWebp(MultipartFile imageFile) throws IOException {
        BufferedImage original = ImageIO.read(imageFile.getInputStream());
        if (original == null) throw new ApiException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
                "UNSUPPORTED_IMAGE_FORMAT",
                "Непідтримуваний формат зображення");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Thumbnails.of(original)
                .size(200, 200)
                .crop(Positions.CENTER)
                .outputFormat("webp")
                .outputQuality(0.8f)
                .toOutputStream(baos);

        return baos.toByteArray();
    }
}

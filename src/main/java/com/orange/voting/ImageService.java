package com.orange.voting;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;

@Service
public class ImageService {

    private static final int PUBLIC_SIZE = 800;
    private static final float JPEG_QUALITY = 0.82f;

    private final Cloudinary cloudinary;

    public ImageService(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    public String processAndUpload(MultipartFile file, String folder) throws Exception {

        BufferedImage original;
        try (InputStream in = file.getInputStream()) {
            original = ImageIO.read(in);
        }
        if (original == null) throw new IllegalArgumentException("Not a valid image");

        BufferedImage resized = downscale(original, PUBLIC_SIZE);
        BufferedImage watermarked = watermark(resized);

        byte[] jpegBytes = toJpegBytes(watermarked);

        Map<?, ?> result = cloudinary.uploader().upload(jpegBytes, ObjectUtils.asMap(
                "folder", folder,
                "resource_type", "image",
                "overwrite", true
        ));

        Object url = result.get("secure_url");
        if (url == null) throw new IllegalStateException("Cloudinary upload failed");
        return url.toString();
    }

    private BufferedImage downscale(BufferedImage src, int maxSide) {
        int w = src.getWidth(), h = src.getHeight();
        double scale = Math.min(1.0, (double) maxSide / Math.max(w, h));
        int nw = (int) Math.round(w * scale);
        int nh = (int) Math.round(h * scale);

        BufferedImage dst = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, nw, nh, null);
        g.dispose();
        return dst;
    }

    private BufferedImage watermark(BufferedImage src) {
        BufferedImage dst = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.drawImage(src, 0, 0, null);

        String text = "MR & MISS NYANZA 2026";
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int fontSize = Math.max(14, src.getWidth() / 26);
        g.setFont(new Font("SansSerif", Font.BOLD, fontSize));

        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(text);
        int pad = fontSize / 2;

        int x = src.getWidth() - textW - pad * 2;
        int y = src.getHeight() - pad * 2;

        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(x - pad, y - fm.getAscent() - pad / 2,
                textW + pad * 2, fm.getHeight() + pad, pad * 2, pad * 2);

        g.setColor(new Color(255, 200, 97, 220));
        g.drawString(text, x, y);

        g.dispose();
        return dst;
    }

    private byte[] toJpegBytes(BufferedImage img) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        var writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) throw new IllegalStateException("No JPEG writer");
        var writer = writers.next();

        try (var ios = ImageIO.createImageOutputStream(out)) {
            writer.setOutput(ios);
            var param = writer.getDefaultWriteParam();
            param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(JPEG_QUALITY);
            writer.write(null, new javax.imageio.IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
        return out.toByteArray();
    }
}

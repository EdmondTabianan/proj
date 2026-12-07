package main;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

public class SpriteManager {

    private static final ConcurrentHashMap<String, BufferedImage> imageCache =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, BufferedImage> scaledCache =
            new ConcurrentHashMap<>();
    private static final Set<String> missingResources =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    public static BufferedImage load(String resourcePath) {
        if (resourcePath == null) {
            return null;
        }
        String normalizedPath = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        BufferedImage cached = imageCache.get(normalizedPath);
        if (cached != null) {
            return cached;
        }

        try (InputStream stream = SpriteManager.class.getResourceAsStream(normalizedPath)) {
            if (stream == null) {
                reportMissing(normalizedPath);
                return null;
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                reportMissing(normalizedPath);
                return null;
            }
            BufferedImage cachedImage = imageCache.putIfAbsent(normalizedPath, image);
            return cachedImage != null ? cachedImage : image;
        } catch (Exception e) {
            reportMissing(normalizedPath);
            return null;
        }
    }

    public static BufferedImage loadScaled(String resourcePath, int width, int height) {
        if (resourcePath == null || width <= 0 || height <= 0) {
            return null;
        }
        String normalizedPath = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        String cacheKey = normalizedPath + "#" + width + "x" + height;
        BufferedImage cached = scaledCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        BufferedImage original = load(normalizedPath);
        if (original == null) {
            return createFallback(width, height);
        }

        double scale = Math.min((double) width / original.getWidth(),
                (double) height / original.getHeight());
        int scaledWidth = Math.max(1, (int) Math.round(original.getWidth() * scale));
        int scaledHeight = Math.max(1, (int) Math.round(original.getHeight() * scale));
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        try {
            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int x = (width - scaledWidth) / 2;
            int y = (height - scaledHeight) / 2;
            g2.drawImage(original, x, y, x + scaledWidth, y + scaledHeight,
                    0, 0, original.getWidth(), original.getHeight(), null);
        } finally {
            g2.dispose();
        }
        BufferedImage previous = scaledCache.putIfAbsent(cacheKey, scaled);
        return previous != null ? previous : scaled;
    }

    public static BufferedImage createFallback(int width, int height) {
        BufferedImage fallback = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = fallback.createGraphics();
        try {
            g2.setColor(new Color(180, 40, 180, 180));
            g2.fillRect(0, 0, width, height);
            g2.setColor(Color.WHITE);
            g2.drawRect(0, 0, width - 1, height - 1);
        } finally {
            g2.dispose();
        }
        return fallback;
    }

    private static void reportMissing(String resourcePath) {
        if (missingResources.add(resourcePath)) {
            System.err.println("Missing or invalid image resource: " + resourcePath);
        }
    }
}

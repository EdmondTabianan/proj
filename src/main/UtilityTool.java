package main;

import java.awt.image.BufferedImage;

public class UtilityTool {

    public BufferedImage scaleImage(BufferedImage original, int width, int height) {
        if (original == null || width <= 0 || height <= 0) {
            return SpriteManager.createFallback(
                    Math.max(width, 1), Math.max(height, 1));
        }
        BufferedImage scaledImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = scaledImage.createGraphics();
        try {
            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(original, 0, 0, width, height, null);
        } finally {
            g2.dispose();
        }

        return scaledImage;
    }
}

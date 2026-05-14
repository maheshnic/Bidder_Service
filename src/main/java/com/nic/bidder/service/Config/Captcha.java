package com.nic.bidder.service.Config;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class Captcha {
    // Canvas
    private static final int HEIGHT = 90;
    private static final int WIDTH  = 260;

    // Text
    private static final int CAPTCHA_LENGTH = 6;
    private static final String CAPTCHA_CHARS = "abcdefghjkmnpqrstuvwxyz123456789";
    private static final int MIN_FONT_SIZE = 32;
    private static final int MAX_FONT_SIZE = 40;
    private static final int PADDING = 24;
    private static final double MAX_ROT_DEG = 14.0;

    // Noise
    private static final int LINES_MIN = 2, LINES_MAX = 4;
    private static final int CONFETTI_MIN = 28, CONFETTI_MAX = 45;
    private static final Duration CAPTCHA_TTL = Duration.ofMinutes(3);

    private final SecureRandom secureRandom;
    private final Random random;
    private final Map<String, CaptchaEntry> store = new ConcurrentHashMap<>();

    private static final List<String> CLEAR_FONTS = List.of(
            "Arial", "Helvetica", "Segoe UI", "Verdana", "Tahoma"
    );

    // Bright letter colors (like sample)
    private static final Color[] LETTER_COLORS = new Color[] {
            new Color(30, 58, 138),   // indigo
            new Color(79, 70, 229),   // violet
            new Color(13, 148, 136),  // teal
            new Color(2, 132, 199),   // cyan
            new Color(124, 58, 237)   // purple
    };

    // Pastel accents for lines & confetti
    private static final Color[] PASTELS = new Color[] {
            new Color(219, 234, 254), // blue-100
            new Color(224, 231, 255), // indigo-100
            new Color(207, 250, 254), // cyan-100
            new Color(209, 250, 229), // emerald-100
            new Color(233, 213, 255), // purple-200
            new Color(254, 240, 138)  // amber-200
    };

    public Captcha() {
        this.secureRandom = new SecureRandom();
        // secureRandom is already seeded; extra seed is optional
        this.random = new Random();
    }

    public record CaptchaData(String text, String imageBase64) {}
    public record CaptchaResponse(String captchaId, String imageDataUri, long expiresInSeconds) {}

    public String generateCaptchaText() {
        return secureRandom.ints(CAPTCHA_LENGTH, 0, CAPTCHA_CHARS.length())
                .mapToObj(CAPTCHA_CHARS::charAt)
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }

    public CaptchaData generateCaptcha() {
        String captchaText = generateCaptchaText();
        String imageBase64 = generateCaptchaImage(captchaText);
        return new CaptchaData(captchaText, imageBase64);
    }

    public CaptchaResponse createModernFriendlyCaptcha() {
        String captchaText = generateCaptchaText();
        String captchaId = UUID.randomUUID().toString();
        String imageBase64 = generateCaptchaImage(captchaText);

        store.put(captchaId, new CaptchaEntry(captchaText, Instant.now().plus(CAPTCHA_TTL)));
        cleanupExpired();

        return new CaptchaResponse(
                captchaId,
                "data:image/png;base64," + imageBase64,
                CAPTCHA_TTL.toSeconds()
        );
    }

    public boolean validate(String captchaId, String userInput) {
        if (captchaId == null || userInput == null) {
            return false;
        }

        CaptchaEntry entry = store.remove(captchaId);
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            return false;
        }

        return entry.answer().equalsIgnoreCase(userInput.trim());
    }

    public String generateCaptchaImage(String text) {
        try {
            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            paintBackground(g2d);
            drawNoiseLines(g2d);
            drawConfetti(g2d);
            drawCharacters(g2d, text);

            g2d.dispose();
            return imageToBase64(image);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate captcha image", e);
        }
    }

    /* --- Drawing --- */

    private void paintBackground(Graphics2D g2d) {
        GradientPaint page = new GradientPaint(0, 0, new Color(15, 23, 42), WIDTH, HEIGHT, new Color(30, 41, 59));
        g2d.setPaint(page);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(new Color(255, 255, 255, 25));
        g2d.fillOval(20, 14, 90, 90);
        g2d.fillOval(WIDTH - 95, -20, 110, 110);

        g2d.setColor(new Color(0, 0, 0, 35));
        g2d.fill(new RoundRectangle2D.Float(10, 10, WIDTH - 18, HEIGHT - 18, 22, 22));

        GradientPaint card = new GradientPaint(0, 8, new Color(255, 255, 255, 245), WIDTH, HEIGHT - 8, new Color(236, 245, 255, 245));
        g2d.setPaint(card);
        g2d.fill(new RoundRectangle2D.Float(8, 8, WIDTH - 18, HEIGHT - 18, 22, 22));

        g2d.setColor(new Color(255, 255, 255, 140));
        g2d.setStroke(new BasicStroke(1.1f));
        g2d.draw(new RoundRectangle2D.Float(8.5f, 8.5f, WIDTH - 19, HEIGHT - 19, 22, 22));
    }

    private void drawNoiseLines(Graphics2D g2d) {
        int lines = LINES_MIN + random.nextInt(LINES_MAX - LINES_MIN + 1);
        g2d.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < lines; i++) {
            g2d.setColor(PASTELS[random.nextInt(PASTELS.length)]);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));

            int x1 = 12 + random.nextInt(40);
            int y1 = 20 + random.nextInt(HEIGHT - 30);
            int cx1 = WIDTH / 3 + random.nextInt(30) - 15;
            int cy1 = 16 + random.nextInt(HEIGHT - 24);
            int cx2 = (WIDTH * 2) / 3 + random.nextInt(30) - 15;
            int cy2 = 16 + random.nextInt(HEIGHT - 24);
            int x2 = WIDTH - 12 - random.nextInt(40);
            int y2 = 20 + random.nextInt(HEIGHT - 30);

            g2d.draw(new CubicCurve2D.Float(x1, y1, cx1, cy1, cx2, cy2, x2, y2));
        }
        g2d.setComposite(AlphaComposite.SrcOver);
    }

    private void drawConfetti(Graphics2D g2d) {
        int dots = CONFETTI_MIN + random.nextInt(CONFETTI_MAX - CONFETTI_MIN + 1);
        for (int i = 0; i < dots; i++) {
            int size = 2 + random.nextInt(4);
            int x = random.nextInt(Math.max(1, WIDTH - size));
            int y = random.nextInt(Math.max(1, HEIGHT - size));
            g2d.setColor(PASTELS[random.nextInt(PASTELS.length)]);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.40f));
            g2d.fillOval(x, y, size, size);
        }
        g2d.setComposite(AlphaComposite.SrcOver);
    }

    private void drawCharacters(Graphics2D g2d, String text) {
        int slots = text.length();
        int charBox = Math.max(24, (WIDTH - (2 * PADDING)) / slots); // per-char cell width
        int x = PADDING;

        for (int i = 0; i < slots; i++) {
            char c = text.charAt(i);

            String fontName = CLEAR_FONTS.get(random.nextInt(CLEAR_FONTS.size()));
            int fontSize = MIN_FONT_SIZE + random.nextInt(MAX_FONT_SIZE - MIN_FONT_SIZE + 1);
            Font font = new Font(fontName, Font.BOLD, fontSize);
            g2d.setFont(font);

            // Compute baseline using FontMetrics for nicer vertical centering
            FontMetrics fm = g2d.getFontMetrics(font);
            int textHeight = fm.getAscent() - fm.getDescent();
            int baselineY = (HEIGHT + textHeight) / 2;

            // Slight vertical jitter
            baselineY += random.nextInt(7) - 3;

            // Random rotation per character
            double theta = Math.toRadians((random.nextDouble() * 2 - 1) * MAX_ROT_DEG);

            // Slight horizontal offset to avoid too-even spacing
            int xOffset = random.nextInt(Math.max(1, charBox / 6)) - (charBox / 12);

            // Shadow for legibility
            g2d.setColor(new Color(15, 23, 42, 50));
            AffineTransform old = g2d.getTransform();
            g2d.rotate(theta, x + charBox / 2.0, baselineY);
            g2d.drawString(String.valueOf(c), x + xOffset + 2, baselineY + 2);

            // Main glyph
            g2d.setColor(LETTER_COLORS[random.nextInt(LETTER_COLORS.length)]);
            g2d.drawString(String.valueOf(c), x + xOffset, baselineY);

            g2d.setTransform(old);

            x += charBox;
        }
    }

    private String imageToBase64(BufferedImage image) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", bos);
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert image to Base64", e);
        }
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        store.entrySet().removeIf(entry -> now.isAfter(entry.getValue().expiresAt()));
    }

    private record CaptchaEntry(String answer, Instant expiresAt) {}
}

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public final class RenderEvidence {
    private static final int WIDTH = 1280;
    private static final int PADDING = 30;
    private static final int LINE_HEIGHT = 23;

    private RenderEvidence() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 4) {
            throw new IllegalArgumentException(
                    "Usage: RenderEvidence <terminal|source> <title> <input-file> <output.jpg> [start-line] [end-line]");
        }
        boolean source = "source".equals(args[0]);
        List<String> input = Files.readAllLines(Paths.get(args[2]), StandardCharsets.UTF_8);
        int start = args.length >= 5 ? Integer.parseInt(args[4]) : 1;
        int end = args.length >= 6 ? Integer.parseInt(args[5]) : input.size();
        if (start < 1 || end < start || start > input.size()) {
            throw new IllegalArgumentException("Invalid screenshot line range.");
        }
        end = Math.min(end, input.size());
        List<String> lines = new ArrayList<>();
        for (int line = start - 1; line < end; line++) {
            String value = input.get(line);
            lines.add(source ? String.format("%4d  %s", line + 1, value) : value);
        }

        Font font = new Font(Font.MONOSPACED, source ? Font.PLAIN : Font.PLAIN, 16);
        BufferedImage measureImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D measure = measureImage.createGraphics();
        measure.setFont(font);
        FontMetrics metrics = measure.getFontMetrics();
        List<String> wrapped = new ArrayList<>();
        for (String line : lines) {
            wrapped.addAll(wrap(line, metrics, WIDTH - PADDING * 2 - 20));
        }
        measure.dispose();

        int height = 72 + Math.max(1, wrapped.size()) * LINE_HEIGHT + PADDING;
        BufferedImage image = new BufferedImage(WIDTH, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(new Color(15, 23, 42));
        graphics.fillRect(0, 0, WIDTH, height);
        graphics.setColor(new Color(30, 41, 59));
        graphics.fillRect(0, 0, WIDTH, 66);
        graphics.setColor(new Color(56, 189, 248));
        graphics.fillRoundRect(22, 23, 12, 12, 6, 6);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        graphics.setColor(Color.WHITE);
        graphics.drawString(args[1], 48, 34);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        graphics.setColor(new Color(148, 163, 184));
        graphics.drawString(source ? "SOURCE CODE EVIDENCE" : "CONSOLE RUN EVIDENCE", 48, 53);

        graphics.setFont(font);
        int y = 93;
        for (String line : wrapped) {
            graphics.setColor(source ? new Color(226, 232, 240) : new Color(203, 213, 225));
            if (!source && line.trim().endsWith(":")) {
                graphics.setColor(new Color(125, 211, 252));
            } else if (line.contains("successfully") || line.contains("BACKGROUND STUDENT SUMMARY")
                    || line.contains("PASS:")) {
                graphics.setColor(new Color(134, 239, 172));
            }
            graphics.drawString(line, PADDING, y);
            y += LINE_HEIGHT;
        }
        graphics.dispose();

        java.nio.file.Path output = Paths.get(args[3]);
        if (output.getParent() != null) {
            Files.createDirectories(output.getParent());
        }
        ImageIO.write(image, "jpg", output.toFile());
        System.out.println("Created " + output.toAbsolutePath());
    }

    private static List<String> wrap(String value, FontMetrics metrics, int maxWidth) {
        List<String> result = new ArrayList<>();
        if (value.isEmpty()) {
            result.add("");
            return result;
        }
        StringBuilder line = new StringBuilder();
        for (String word : value.split(" ", -1)) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && metrics.stringWidth(candidate) > maxWidth) {
                result.add(line.toString());
                line.setLength(0);
                line.append(word);
            } else {
                line.setLength(0);
                line.append(candidate);
            }
        }
        result.add(line.toString());
        return result;
    }
}

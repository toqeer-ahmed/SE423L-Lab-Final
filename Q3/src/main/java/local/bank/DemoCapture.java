package local.bank;

import java.awt.Color;
import java.awt.Font;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public class DemoCapture {
    public static void main(String[] args) throws Exception {
        var output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (var capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }
        String[] lines = output.toString(StandardCharsets.UTF_8).strip().split("\\R");
        var image = new BufferedImage(1100, 120 + lines.length * 34, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setColor(new Color(22, 27, 36));
            graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
            graphics.setColor(new Color(38, 47, 61));
            graphics.fillRect(0, 0, image.getWidth(), 55);
            graphics.setColor(new Color(235, 240, 247));
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            graphics.drawString("Q3 | Banking transaction demonstration", 28, 36);
            graphics.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 21));
            int y = 94;
            for (String line : lines) {
                graphics.setColor(new Color(190, 224, 200));
                graphics.drawString(line, 28, y);
                y += 34;
            }
        } finally {
            graphics.dispose();
        }
        Path destination = Path.of(args[0]);
        ImageIO.write(image, "png", destination.toFile());
        original.println("Saved " + destination);
    }
}

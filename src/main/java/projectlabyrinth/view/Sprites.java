package projectlabyrinth.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class Sprites
{
    public static class ButtonSprites
    {
        public final BufferedImage normal;
        public final BufferedImage hover;
        public final BufferedImage pressed;

        public ButtonSprites(BufferedImage normal, BufferedImage hover, BufferedImage pressed)
        {
            this.normal = normal;
            this.hover = hover;
            this.pressed = pressed;
        }

        public BufferedImage getForState(boolean pressedState, boolean hoverState)
        {
            if (pressedState && pressed != null)
            {
                return pressed;
            }
            if (hoverState && hover != null)
            {
                return hover;
            }
            return normal;
        }
    }

    //játék spriteok
    public final BufferedImage tileFloor;
    public final BufferedImage tileArm;
    private final BufferedImage[] rotatedArms = new BufferedImage[4]; // 0, 90, 180, 270 fok
    public final BufferedImage player;
    public final BufferedImage enemy;
    public final BufferedImage key;
    public final BufferedImage entrance;
    public final BufferedImage exit;

    //gomb spriteok
    public final ButtonSprites startButton;
    public final ButtonSprites saveButton;
    public final ButtonSprites loadButton;
    public final ButtonSprites quitButton;

    public Sprites()
    {
        this.tileFloor = loadOrFallback("/sprites/tile_floor.png", fallbackFloor());
        this.tileArm = loadOrFallback("/sprites/tile_arm.png", fallbackArm());
        this.rotatedArms[0] = this.tileArm;
        this.rotatedArms[1] = rotate90Clockwise(this.rotatedArms[0]);
        this.rotatedArms[2] = rotate90Clockwise(this.rotatedArms[1]);
        this.rotatedArms[3] = rotate90Clockwise(this.rotatedArms[2]);

        this.player = loadOrFallback("/sprites/player.png", fallbackCircle(new Color(52, 152, 219)));
        this.enemy = loadOrFallback("/sprites/enemy.png", fallbackCircle(new Color(231, 76, 60)));
        this.key = loadOrFallback("/sprites/key.png", fallbackKey());
        this.entrance = loadOrFallback("/sprites/entrance.png", fallbackDoor(new Color(46, 204, 113)));
        this.exit = loadOrFallback("/sprites/exit.png", fallbackDoor(new Color(241, 196, 15)));

        this.startButton = loadButton(
            "/sprites/btn_start.png",
            "/sprites/btn_start_hover.png",
            "/sprites/btn_start_pressed.png",
            "Játék indítása",
            new Color(46, 204, 113)
        );
        this.saveButton = loadButton(
            "/sprites/btn_save.png",
            "/sprites/btn_save_hover.png",
            "/sprites/btn_save_pressed.png",
            "Mentés",
            new Color(52, 152, 219)
        );
        this.loadButton = loadButton(
            "/sprites/btn_load.png",
            "/sprites/btn_load_hover.png",
            "/sprites/btn_load_pressed.png",
            "Betöltés",
            new Color(155, 89, 182)
        );
        this.quitButton = loadButton(
            "/sprites/btn_quit.png",
            "/sprites/btn_quit_hover.png",
            "/sprites/btn_quit_pressed.png",
            "Kilépés",
            new Color(127, 140, 141)
        );
    }

    // a megfelelő irányba forgatva, pixelpontosan rajzolja ki a 'kar' spriteot
    public void drawRotatedArm(Graphics2D g2, int x, int y, int size, double angleDegrees)
    {
        int idx = (((int) Math.round(angleDegrees) / 90) % 4 + 4) % 4;
        BufferedImage img = rotatedArms[idx];
        if (img != null)
        {
            g2.drawImage(img, x, y, size, size, null);
        }
    }

    private static BufferedImage rotate90Clockwise(BufferedImage src)
    {
        if (src == null)
        {
            return null;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage dst = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++)
        {
            for (int x = 0; x < w; x++)
            {
                dst.setRGB(h - 1 - y, x, src.getRGB(x, y));
            }
        }
        return dst;
    }

    private ButtonSprites loadButton(String normalPath, String hoverPath, String pressedPath, String label, Color baseColor)
    {
        BufferedImage fallbackNormal = fallbackButton(label, baseColor, false);
        BufferedImage fallbackHover = fallbackButton(label, baseColor.brighter(), false);
        BufferedImage fallbackPressed = fallbackButton(label, baseColor.darker(), true);

        BufferedImage normal = loadOrFallback(normalPath, fallbackNormal);
        BufferedImage hover = loadOrFallback(hoverPath, fallbackHover);
        BufferedImage pressed = loadOrFallback(pressedPath, fallbackPressed);

        return new ButtonSprites(normal, hover, pressed);
    }

    private BufferedImage loadOrFallback(String path, BufferedImage fallback)
    {
        try (InputStream is = getClass().getResourceAsStream(path))
        {
            if (is != null)
            {
                BufferedImage img = ImageIO.read(is);
                if (img != null)
                {
                    return img;
                }
            }
        }
        catch (IOException ignored)
        {
        }
        return fallback;
    }

    private static BufferedImage fallbackFloor()
    {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(38, 42, 52));
        g.fillRect(0, 0, 64, 64);
        g.setColor(new Color(52, 58, 70));
        g.drawRect(0, 0, 63, 63);
        g.dispose();
        return img;
    }

    private static BufferedImage fallbackArm()
    {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(149, 165, 166));
        g.fillRect(26, 26, 38, 12);
        g.dispose();
        return img;
    }

    private static BufferedImage fallbackCircle(Color color)
    {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillOval(10, 10, 44, 44);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawOval(10, 10, 44, 44);
        g.dispose();
        return img;
    }

    private static BufferedImage fallbackKey()
    {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(241, 196, 15));
        g.fillOval(14, 22, 18, 18);
        g.fillRect(30, 28, 22, 6);
        g.fillRect(46, 34, 6, 8);
        g.dispose();
        return img;
    }

    private static BufferedImage fallbackDoor(Color color)
    {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(14, 10, 36, 44);
        g.setColor(Color.BLACK);
        g.drawRect(14, 10, 36, 44);
        g.dispose();
        return img;
    }

    private static BufferedImage fallbackButton(String text, Color color, boolean pressed)
    {
        int w = 200;
        int h = 52;
        int offset = pressed ? 2 : 0;

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRoundRect(2 + offset, 2 + offset, w - 4, h - 4, 14, 14);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(2 + offset, 2 + offset, w - 4, h - 4, 14, 14);

        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(text)) / 2 + offset;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + offset;
        g.drawString(text, tx, ty);
        g.dispose();
        return img;
    }
}
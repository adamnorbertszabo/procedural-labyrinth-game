package projectlabyrinth.view;

import projectlabyrinth.model.Direction;
import projectlabyrinth.model.GraphUtils;
import projectlabyrinth.model.Player;
import projectlabyrinth.model.Maze;
import projectlabyrinth.model.GameModel;
import projectlabyrinth.model.Evade;
import projectlabyrinth.model.Point;
import projectlabyrinth.model.Enemy;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import javax.swing.JPanel;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;




public class GameView extends JPanel
{
    //a felső állapotsor (HUD - Heads-Up Display) magassága pixelben
    private static final int HUD_HEIGHT = 48;
    private final MainFrame mainFrame;
    private final GameModel model;
    private final Sprites sprites;
    
    //a pause menü gombjainak pozíciója és egérállapota
    private final Rectangle saveBtnRect = new Rectangle();
    private final Rectangle quitBtnRect = new Rectangle();
    private boolean hoverSave = false;
    private boolean pressedSave = false;
    private boolean hoverQuit = false;
    private boolean pressedQuit = false;
    public GameView(GameModel model, Sprites sprites, MainFrame mainFrame)
    {
    this.model = model;
    this.sprites = sprites;
    this.mainFrame = mainFrame;
    //fekete háttér, hogy a pálya körüli üres rész beleolvadjon a sötétségbe
    setBackground(Color.BLACK);
    //azért kell, hogy a billentyűzet eseményeket elkapja a panel
    setFocusable(true);

    //egérkezelés a pause menü gombjaihoz (csak akkor aktív, ha szünetel a játék)
    MouseAdapter pauseMouse = new MouseAdapter()
    {
        @Override
        public void mouseMoved(MouseEvent e)
        {
            if (!model.isPaused())
            {
                setCursor(Cursor.getDefaultCursor());
                return;
            }
            hoverSave = saveBtnRect.contains(e.getPoint());
            hoverQuit = quitBtnRect.contains(e.getPoint());
            setCursor(Cursor.getPredefinedCursor(
                (hoverSave || hoverQuit) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR
            ));
            repaint();
        }

        @Override
        public void mousePressed(MouseEvent e)
        {
            if (!model.isPaused() || e.getButton() != MouseEvent.BUTTON1)
            {
                return;
            }
            pressedSave = saveBtnRect.contains(e.getPoint());
            pressedQuit = quitBtnRect.contains(e.getPoint());
            repaint();
        }

        @Override
        public void mouseReleased(MouseEvent e)
        {
            if (!model.isPaused())
            {
                return;
            }
            boolean clickSave = pressedSave && saveBtnRect.contains(e.getPoint());
            boolean clickQuit = pressedQuit && quitBtnRect.contains(e.getPoint());
            pressedSave = false;
            pressedQuit = false;
            repaint();

            if (clickSave)
            {
                mainFrame.saveCurrentGame();
            }
            else if (clickQuit)
            {
                mainFrame.showMainMenu();
            }
        }
    };
    addMouseListener(pauseMouse);
    addMouseMotionListener(pauseMouse);
}

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        //g2d = Graphics2D, ezzel tudunk forgatni, élsimítani meg alakzatokat kivágni
        Graphics2D g2d = (Graphics2D) g;
        //szélek elsimítása, hogy a körök és szövegek ne legyenek recések
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        //pixel art miatt kell, különben elmosódna átméretezéskor
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        Maze maze = model.getMaze();
        //ha még nincs kész a pálya, csak a felső sávot rajzoljuk ki
        if (maze == null || maze.getMazeTiles() == null)
        {
            drawHud(g2d);
            return;
        }

        int[][] tiles = maze.getMazeTiles();
        //cols = oszlopok, rows = sorok száma
        int cols = tiles.length;
        int rows = tiles[0].length;

        //fix kamera: a teljes pálya kifér az ablakba, 20-20px margóval oldalt és alul-felül
        //availW / availH = rendelkezésre álló (available) szélesség és magasság
        int availW = getWidth() - 40;
        int availH = getHeight() - HUD_HEIGHT - 40;

        //ekkora lenne egy tile, ha pontosan kitöltené a helyet
        int rawTileSize = Math.min(availW / cols, availH / rows);

        //a 64x64-es pixel art csak pontos osztóknál (64, 32, 16) lesz teljesen elcsúszásmentes
        int tileSize;
        if (rawTileSize >= 64)
        {
            tileSize = 64;
        }
        else if (rawTileSize >= 32)
        {
            tileSize = 32;
        }
        else
        {
            tileSize = 16;
        }

        //ennyivel toljuk el a pályát, hogy pont középen legyen az ablakban
        int offsetX = (getWidth() - cols * tileSize) / 2;
        int offsetY = HUD_HEIGHT + (getHeight() - HUD_HEIGHT - rows * tileSize) / 2;

        //kirajzolási sorrend: ami később van, az kerül felülre
        drawMaze(g2d, tiles, cols, rows, tileSize, offsetX, offsetY);
        drawEnemyVision(g2d, tiles, tileSize, offsetX, offsetY);
        drawEntranceAndExit(g2d, maze, tileSize, offsetX, offsetY);
        drawKeys(g2d, maze, tileSize, offsetX, offsetY);
        drawEnemies(g2d, tileSize, offsetX, offsetY);
        drawPlayer(g2d, tileSize, offsetX, offsetY);

        //korlátozott látómező: minden más teljesen fekete lesz a pálya felett
        drawFogOfWar(g2d, tiles, tileSize, offsetX, offsetY);

        //a HUD-ot a köd után rajzoljuk, hogy mindig látszódjon
        drawHud(g2d);

        //ha épp evade van, középre rajzoljuk a csúszkát
        if (model.getIsEvading() && model.getPlayer().getActiveEvade() != null)
        {
            drawEvadeBar(g2d, model.getPlayer().getActiveEvade());
        }

        //ha meghalt a player, rátesszük a game over képernyőt
        if (model.getIsGameOver())
        {
            drawGameOverOverlay(g2d);
        }

        //szünetnél sötétítés + PAUSED felirat
        if (model.isPaused())
        {
            drawPauseOverlay(g2d);
        }
    }

    //felső állapotsor a névvel, idővel, kulcsokkal és staminával
    private void drawHud(Graphics2D g2d)
    {
        //sötét kékes-szürke háttér a felső sávnak
        g2d.setColor(new Color(28, 32, 42));
        g2d.fillRect(0, 0, getWidth(), HUD_HEIGHT);

        Player p = model.getPlayer();
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));

        //Diff = Difficulty (nehézség)
        String info = String.format(
            "%s  |  Diff: %s  |  Streak: %d  |  Idő: %s  |  Kulcs: %d/%d  |  Evade: %d",
            model.getPlayerName(),
            model.getCurrentDifficulty(),
            model.getStreak(),
            model.getFormattedPlayTime(),
            model.getCollectedKeys().size(),
            model.getMaze().getKeyPositions().size(),
            p.getEvadeCharges()
        );
        g2d.drawString(info, 16, 29);

        //stamina sáv mérete (barW = width, barH = height) és helye a jobb oldalon
        int barW = 140;
        int barH = 14;
        int barX = getWidth() - barW - 20;
        int barY = (HUD_HEIGHT - barH) / 2;
        double ratio = p.getStamina() / p.getMaxStamina();

        //középszürke háttér (az üres stamina csík színe)
        g2d.setColor(new Color(55, 60, 75));
        g2d.fillRect(barX, barY, barW, barH);
        //ha kifulladt akkor piros, egyébként világoszöld a stamina csík
        g2d.setColor(p.isExhausted() ? new Color(220, 80, 80) : new Color(80, 200, 120));
        g2d.fillRect(barX, barY, (int) (barW * ratio), barH);
        //fehér keret a stamina sáv köré
        g2d.setColor(Color.WHITE);
        g2d.drawRect(barX, barY, barW, barH);
    }

    //padló és a kar spriteok kirajzolása a bitmaszk alapján (ox/oy = offsetX/offsetY)
    private void drawMaze(Graphics2D g2d, int[][] tiles, int cols, int rows, int tileSize, int ox, int oy)
    {
        for (int x = 0; x < cols; x++)
        {
            for (int y = 0; y < rows; y++)
            {
                //val = az adott mező bitmaszk értéke, px/py = pixel koordináták
                int val = tiles[x][y];
                int px = ox + x * tileSize;
                int py = oy + y * tileSize;

                //minden mező alapja a padló sprite
                g2d.drawImage(sprites.tileFloor, px, py, tileSize, tileSize, null);

                //amerre nincs fal (bit == 0), arra forgatva rajzoljuk ki a járatot (kar sprite)
                if ((val & Direction.EAST.getWallBit()) == 0)
                {
                    sprites.drawRotatedArm(g2d, px, py, tileSize, 0);
                }
                if ((val & Direction.SOUTH.getWallBit()) == 0)
                {
                    sprites.drawRotatedArm(g2d, px, py, tileSize, 90);
                }
                if ((val & Direction.WEST.getWallBit()) == 0)
                {
                    sprites.drawRotatedArm(g2d, px, py, tileSize, 180);
                }
                if ((val & Direction.NORTH.getWallBit()) == 0)
                {
                    sprites.drawRotatedArm(g2d, px, py, tileSize, 270);
                }
            }
        }
    }

    //az enemyk látóterét halványan kirajzoljuk minden irányba a falakig
    private void drawEnemyVision(Graphics2D g2d, int[][] tiles, int tileSize, int ox, int oy)
    {
        for (Enemy enemy : model.getEnemies())
        {
            //ha le van bénítva, nem lát, szóval nem rajzolunk látóteret
            if (enemy.isStunned())
            {
                continue;
            }

            //ha üldöz: áttetsző piros (alpha=85), ha csak járőrözik: halvány áttetsző sárga (alpha=50)
            g2d.setColor(enemy.getIsChasing()
                ? new Color(255, 70, 70, 85)
                : new Color(255, 180, 60, 50));

            Point start = enemy.getPosition();

            //mind a 4 irányba végigmegyünk a látótávolságon (los = Line of Sight), amíg falba nem ütközünk
            for (Direction dir : Direction.values())
            {
                //curr = current (az éppen vizsgált mező)
                Point curr = start;
                for (int step = 0; step < enemy.getLos(); step++)
                {
                    //ha fal van ebben az irányban, nem lát tovább
                    if ((tiles[curr.x()][curr.y()] & dir.getWallBit()) != 0)
                    {
                        break;
                    }
                    curr = GraphUtils.getNextPointInDir(curr, dir);
                    //pici (2px) behúzással rajzoljuk a látótér négyzetet, hogy szép legyen
                    g2d.fillRect(
                        ox + curr.x() * tileSize + 2,
                        oy + curr.y() * tileSize + 2,
                        tileSize - 4,
                        tileSize - 4
                    );
                }
            }
        }
    }

    //bejárat és kijárat sprite kirajzolása
    private void drawEntranceAndExit(Graphics2D g2d, Maze maze, int tileSize, int ox, int oy)
    {
        Point spawn = maze.getPlayerSpawn();
        if (spawn != null)
        {
            g2d.drawImage(sprites.entrance, ox + spawn.x() * tileSize, oy + spawn.y() * tileSize, tileSize, tileSize, null);
        }

        Point exit = maze.getExit();
        if (exit != null)
        {
            int px = ox + exit.x() * tileSize;
            int py = oy + exit.y() * tileSize;
            g2d.drawImage(sprites.exit, px, py, tileSize, tileSize, null);

            //ha még nincs meg minden kulcs, áttetsző sötétpiros réteget teszünk a kijáratra (zárva van)
            if (!model.isExitOpen())
            {
                g2d.setColor(new Color(160, 40, 40, 120));
                g2d.fillRect(px, py, tileSize, tileSize);
            }
        }
    }

    //csak azokat a kulcsokat rajzoljuk ki, amiket még nem vett fel a player
    private void drawKeys(Graphics2D g2d, Maze maze, int tileSize, int ox, int oy)
    {
        for (Point key : maze.getKeyPositions())
        {
            if (!model.getCollectedKeys().contains(key))
            {
                g2d.drawImage(sprites.key, ox + key.x() * tileSize, oy + key.y() * tileSize, tileSize, tileSize, null);
            }
        }
    }

    //player kirajzolása a tile 60%-os méretében, középre igazítva
    private void drawPlayer(Graphics2D g2d, int tileSize, int ox, int oy)
    {
        Player p = model.getPlayer();
        int size = (int) (tileSize * 0.6);
        //pad = padding (belső margó a középre igazításhoz)
        int pad = (tileSize - size) / 2;

        //getRenderX/Y miatt folyamatosan csúszik a mezők között
        int px = ox + (int) Math.round(p.getRenderX() * tileSize) + pad;
        int py = oy + (int) Math.round(p.getRenderY() * tileSize) + pad;

        g2d.drawImage(sprites.player, px, py, size, size, null);
    }

    //enemyk kirajzolása szintén 60%-os méretben
    private void drawEnemies(Graphics2D g2d, int tileSize, int ox, int oy)
    {
        int size = (int) (tileSize * 0.6);
        int pad = (tileSize - size) / 2;

        for (Enemy enemy : model.getEnemies())
        {
            int px = ox + (int) Math.round(enemy.getRenderX() * tileSize) + pad;
            int py = oy + (int) Math.round(enemy.getRenderY() * tileSize) + pad;

            g2d.drawImage(sprites.enemy, px, py, size, size, null);

            //ha le van bénítva (sikeres evade után), áttetsző világosszürke kört teszünk rá
            if (enemy.isStunned())
            {
                g2d.setColor(new Color(180, 180, 200, 130));
                g2d.fillOval(px + 2, py + 2, size - 4, size - 4);
            }
        }
    }

    //3-as sugarú látókör; kifulladáskor csak a menetirányban előtte lévő tile-ok látszanak
    private void drawFogOfWar(Graphics2D g2d, int[][] tiles, int tileSize, int ox, int oy)
    {
        Player p = model.getPlayer();
        //először lefedjük az egész játékteret a HUD alatt, aztán ebből "kivágjuk" amit lát a player
        Area fog = new Area(new Rectangle(0, HUD_HEIGHT, getWidth(), getHeight() - HUD_HEIGHT));

        if (!p.isExhausted())
        {
            //normál állapot: sima 3-as sugarú kör (cx/cy = kör középpontja, +0.5 a saját mező közepe miatt)
            double cx = ox + (p.getRenderX() + 0.5) * tileSize;
            double cy = oy + (p.getRenderY() + 0.5) * tileSize;
            double radius = 3.5 * tileSize;

            Ellipse2D circle = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
            fog.subtract(new Area(circle));
        }
        else
        {
            //kifulladt állapot: a player aktuális pozíciója mozgás közben is maradjon látható (rx/ry = render X/Y)
            int rx = ox + (int) Math.round(p.getRenderX() * tileSize);
            int ry = oy + (int) Math.round(p.getRenderY() * tileSize);
            fog.subtract(new Area(new Rectangle(rx, ry, tileSize, tileSize)));

            //a menetirányban előtte lévő max 3 mezőt vágjuk ki a ködből a falig
            Point curr = p.getPosition();
            Direction dir = p.getFacingDir();
            fog.subtract(new Area(new Rectangle(ox + curr.x() * tileSize, oy + curr.y() * tileSize, tileSize, tileSize)));

            for (int step = 0; step < 3; step++)
            {
                if ((tiles[curr.x()][curr.y()] & dir.getWallBit()) != 0)
                {
                    break;
                }
                curr = GraphUtils.getNextPointInDir(curr, dir);
                fog.subtract(new Area(new Rectangle(ox + curr.x() * tileSize, oy + curr.y() * tileSize, tileSize, tileSize)));
            }
        }

        //teljesen fekete színnel kitöltjük a megmaradt (nem látható) részt
        g2d.setColor(Color.BLACK);
        g2d.fill(fog);
    }

    //az evade minijáték sávja középen a zöld zónával és a mozgó kurzorral
    private void drawEvadeBar(Graphics2D g2d, Evade evade)
    {
        int barW = 320;
        int barH = 28;
        //pontosan középre igazítjuk a HUD alatti részre
        int x = (getWidth() - barW) / 2;
        int y = HUD_HEIGHT + (getHeight() - HUD_HEIGHT - barH) / 2;

        //sötét, majdnem átlátszatlan kékes-fekete doboz a szöveg és a sáv mögé
        g2d.setColor(new Color(25, 25, 35, 220));
        g2d.fillRect(x - 10, y - 30, barW + 20, barH + 40);

        //fehér figyelmeztető felirat a sáv fölé
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.drawString("EVADE! Nyomd meg a SPACE-t a zöld zónában!", x, y - 10);

        //sötétszürke alap sáv (ez a "rossz" zóna)
        g2d.setColor(new Color(60, 65, 80));
        g2d.fillRect(x, y, barW, barH);

        //világoszöld zóna (a sáv 20%-a), itt kell elkapni a kurzort
        int safeX = x + (int) (barW * (evade.getSafeZone() / 100.0));
        int safeW = (int) (barW * 0.20);
        g2d.setColor(new Color(70, 200, 110));
        g2d.fillRect(safeX, y, safeW, barH);

        //fehér függőleges csík: a mozgó kurzor
        int cursorX = x + (int) (barW * evade.getCursorProgress());
        g2d.setColor(Color.WHITE);
        g2d.fillRect(cursorX - 2, y - 3, 4, barH + 6);

        //fehér keret az egész sáv köré
        g2d.drawRect(x, y, barW, barH);
    }

    //halál esetén sötétítés + piros GAME OVER felirat középre
    private void drawGameOverOverlay(Graphics2D g2d)
    {
        //félátlátszó fekete réteg az egész ablakra (alpha=160)
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        //világospiros nagy felirat középre igazítva (msg = message, w = width)
        g2d.setColor(new Color(240, 80, 80));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 42));
        String msg = "GAME OVER";
        int w = g2d.getFontMetrics().stringWidth(msg);
        g2d.drawString(msg, (getWidth() - w) / 2, getHeight() / 2);
    }

    //sötétített réteg, PAUSED felirat és kattintható Mentés / Kilépés gombok
    private void drawPauseOverlay(Graphics2D g2d)
    {
    g2d.setColor(new Color(0, 0, 0, 160));
    g2d.fillRect(0, 0, getWidth(), getHeight());

    int centerY = getHeight() / 2;

    //PAUSED főcím
    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("SansSerif", Font.BOLD, 48));
    String title = "PAUSED";
    FontMetrics fmTitle = g2d.getFontMetrics();
    int titleX = (getWidth() - fmTitle.stringWidth(title)) / 2;
    int titleY = centerY - 75;
    g2d.drawString(title, titleX, titleY);

    //alcím alatta (ESC = Escape)
    g2d.setFont(new Font("SansSerif", Font.PLAIN, 16));
    String subtitle = "Nyomd meg a P vagy ESC gombot a folytatáshoz";
    FontMetrics fmSub = g2d.getFontMetrics();
    int subX = (getWidth() - fmSub.stringWidth(subtitle)) / 2;
    int subY = titleY + 32;
    g2d.drawString(subtitle, subX, subY);

    //gombok mérete és középre igazítása (btnW = button width, btnH = button height)
    int btnW = 190;
    int btnH = 54;
    int btnX = (getWidth() - btnW) / 2;

    saveBtnRect.setBounds(btnX, centerY - 15, btnW, btnH);
    quitBtnRect.setBounds(btnX, centerY + 55, btnW, btnH);

    //mentés gomb kirajzolása
    BufferedImage saveImg = sprites.saveButton.getForState(pressedSave, hoverSave);
    if (saveImg != null)
    {
        g2d.drawImage(saveImg, saveBtnRect.x, saveBtnRect.y, saveBtnRect.width, saveBtnRect.height, null);
    }

    //kilépés (főmenü) gomb kirajzolása
    BufferedImage quitImg = sprites.quitButton.getForState(pressedQuit, hoverQuit);
    if (quitImg != null)
    {
        g2d.drawImage(quitImg, quitBtnRect.x, quitBtnRect.y, quitBtnRect.width, quitBtnRect.height, null);
    }
    }
}
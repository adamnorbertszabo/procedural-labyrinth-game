package projectlabyrinth.view;

import projectlabyrinth.model.Difficulty;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class MainMenuPanel extends JPanel
{
    @FunctionalInterface
    public interface StartGameListener
    {
        void onStartGame(String playerName, Difficulty difficulty);
    }

    private final JTextField nameField;
    private final JRadioButton radioEasy;
    private final JRadioButton radioMedium;
    private final JRadioButton radioHard;
    private final JRadioButton radioExtreme;

    private DefaultTableModel leaderboardModel;
    private DefaultTableModel savedModel;
    private JTable savedTable;

    public MainMenuPanel(
        Sprites sprites,
        StartGameListener onStartGame,
        Consumer<String> onLoadSave)
    {
        setLayout(new GridBagLayout());
        setBackground(new Color(22, 25, 33));

        //bal oldal: játékosnév, nehézségi szint rádiógombok, indítás és betöltés gomb
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel nameLabel = new JLabel("Név:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField(14);
        nameField.setMaximumSize(new Dimension(190, 28));
        nameField.setBackground(new Color(32, 36, 46));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        //DIFF = Difficulty (nehézség)
        JLabel diffBadge = new JLabel("DIFF", JLabel.CENTER);
        diffBadge.setForeground(Color.WHITE);
        diffBadge.setFont(new Font("SansSerif", Font.BOLD, 14));
        diffBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(140, 150, 170), 2, true),
            BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
        diffBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        //2x2-es rács a négy nehézségi szint rádiógombjának
        JPanel radiosPanel = new JPanel(new GridLayout(2, 2, 12, 4));
        radiosPanel.setOpaque(false);
        radiosPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        radiosPanel.setMaximumSize(new Dimension(240, 56));

        radioEasy = createDifficultyRadio("easy", true);
        radioMedium = createDifficultyRadio("medium", false);
        radioHard = createDifficultyRadio("hard", false);
        radioExtreme = createDifficultyRadio("extreme", false);

        //egy csoportba rakjuk őket, hogy egyszerre csak egy lehessen kiválasztva
        ButtonGroup diffGroup = new ButtonGroup();
        diffGroup.add(radioEasy);
        diffGroup.add(radioMedium);
        diffGroup.add(radioHard);
        diffGroup.add(radioExtreme);

        radiosPanel.add(radioEasy);
        radiosPanel.add(radioMedium);
        radiosPanel.add(radioHard);
        radiosPanel.add(radioExtreme);

        //startBtn = start button (játék indítása gomb)
        SpriteButton startBtn = new SpriteButton(sprites.startButton, 190, 54);
        startBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        startBtn.addActionListener(() -> {
            if (onStartGame != null)
            {
                onStartGame.onStartGame(getPlayerName(), getSelectedDifficulty());
            }
        });

        //loadBtn = load button (kiválasztott mentés betöltése)
        SpriteButton loadBtn = new SpriteButton(sprites.loadButton, 190, 54);
        loadBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadBtn.addActionListener(() -> {
            int row = this.savedTable.getSelectedRow();
            if (row != -1 && onLoadSave != null)
            {
                String selectedSave = (String) this.savedModel.getValueAt(row, 0);
                onLoadSave.accept(selectedSave);
            }
        });

        leftPanel.add(nameLabel);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(nameField);
        leftPanel.add(Box.createVerticalStrut(14));
        leftPanel.add(diffBadge);
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(radiosPanel);
        leftPanel.add(Box.createVerticalStrut(14));
        leftPanel.add(startBtn);
        leftPanel.add(Box.createVerticalStrut(68));
        leftPanel.add(loadBtn);

        //jobb oszlop: ranglista (leaderboard) és a mentett játékok (saved) táblázata
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);

        //nem szerkeszthető táblázat a top 10 eredménynek
        leaderboardModel = new DefaultTableModel(
            new Object[]{"#", "Név", "Streak", "Idő", "Dátum"}, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };
        JTable leaderboardTable = new JTable(leaderboardModel);
        leaderboardTable.setFillsViewportHeight(true);
        leaderboardTable.setRowHeight(24);
        leaderboardTable.setBackground(new Color(32, 36, 46));
        leaderboardTable.setForeground(Color.WHITE);
        leaderboardTable.getTableHeader().setBackground(new Color(44, 49, 62));
        leaderboardTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane leaderboardScroll = new JScrollPane(leaderboardTable);
        leaderboardScroll.setPreferredSize(new Dimension(440, 175));
        leaderboardScroll.setBorder(createSectionBorder("LEADERBOARD"));
        leaderboardScroll.getViewport().setBackground(new Color(32, 36, 46));

        //nem szerkeszthető táblázat a mentett játékoknak, a ranglistával azonos stílusban
        savedModel = new DefaultTableModel(
            new Object[]{"Mentés", "Név", "Diff", "Streak", "Idő", "Dátum"}, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };
        savedTable = new JTable(savedModel);
        savedTable.setFillsViewportHeight(true);
        savedTable.setRowHeight(24);
        savedTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        savedTable.setBackground(new Color(32, 36, 46));
        savedTable.setForeground(Color.WHITE);
        savedTable.getTableHeader().setBackground(new Color(44, 49, 62));
        savedTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane savedScroll = new JScrollPane(savedTable);
        savedScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        savedScroll.setPreferredSize(new Dimension(440, 195));
        savedScroll.setBorder(createSectionBorder("SAVED"));
        savedScroll.getViewport().setBackground(new Color(32, 36, 46));

        rightPanel.add(leaderboardScroll);
        rightPanel.add(Box.createVerticalStrut(24));
        rightPanel.add(savedScroll);

        //két oszlopba rendezés (gbc = GridBagConstraints, ezzel állítjuk az arányokat és margókat)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;

        gbc.gridx = 0;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(36, 48, 36, 24);
        add(leftPanel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(36, 24, 36, 48);
        add(rightPanel, gbc);
    }

    public String getPlayerName()
    {
        return nameField.getText().trim();
    }

    public Difficulty getSelectedDifficulty()
    {
        if (radioMedium.isSelected()) return Difficulty.MEDIUM;
        if (radioHard.isSelected()) return Difficulty.HARD;
        if (radioExtreme.isSelected()) return Difficulty.IMPOSSIBLE;
        return Difficulty.EASY;
    }

    //frissíti a ranglista táblázat sorait
    public void setLeaderboardEntries(List<Object[]> rows)
    {
        leaderboardModel.setRowCount(0);
        for (Object[] row : rows)
        {
            leaderboardModel.addRow(row);
        }
    }

    //frissíti a mentett játékok táblázatát, és alapból kijelöli a legfrissebbet
    public void setSavedGames(List<Object[]> rows)
    {
        savedModel.setRowCount(0);
        for (Object[] row : rows)
        {
            savedModel.addRow(row);
        }
        if (savedModel.getRowCount() > 0)
        {
            savedTable.setRowSelectionInterval(0, 0);
        }
    }

    //egységes stílusú rádiógomb létrehozása (rb = radio button)
    private static JRadioButton createDifficultyRadio(String label, boolean selected)
    {
        JRadioButton rb = new JRadioButton(label, selected);
        rb.setOpaque(false);
        rb.setForeground(Color.WHITE);
        rb.setFont(new Font("SansSerif", Font.BOLD, 13));
        rb.setFocusPainted(false);
        return rb;
    }

    //keretes szekciócím a LEADERBOARD és SAVED dobozokhoz
    private static TitledBorder createSectionBorder(String title)
    {
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 188, 200), 2),
            title
        );
        border.setTitleColor(new Color(32, 36, 46));
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 14));
        return border;
    }

    //saját kép alapú gomb, ami külön spriteot rajzol sima, ráhúzott (hover) és lenyomott (pressed) állapotban
    private static final class SpriteButton extends JPanel
    {
        private final Sprites.ButtonSprites buttonSprites;
        private boolean hover = false;
        private boolean pressed = false;
        private Runnable action;

        SpriteButton(Sprites.ButtonSprites buttonSprites, int width, int height)
        {
            this.buttonSprites = buttonSprites;
            //dim = dimension (fix gombméret)
            Dimension dim = new Dimension(width, height);
            setPreferredSize(dim);
            setMinimumSize(dim);
            setMaximumSize(dim);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter()
            {
                @Override
                public void mouseEntered(MouseEvent e)
                {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e)
                {
                    hover = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e)
                {
                    if (e.getButton() == MouseEvent.BUTTON1)
                    {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e)
                {
                    boolean wasPressed = pressed;
                    pressed = false;
                    repaint();

                    //csak akkor futtatjuk a kattintást, ha a gombon belül engedte el az egeret
                    if (wasPressed && hover && action != null)
                    {
                        action.run();
                    }
                }
            });
        }

        void addActionListener(Runnable action)
        {
            this.action = action;
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            if (buttonSprites == null)
            {
                return;
            }
            //img = image (az aktuális állapothoz tartozó gombkép)
            BufferedImage img = buttonSprites.getForState(pressed, hover);
            if (img != null)
            {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(img, 0, 0, getWidth(), getHeight(), null);
            }
        }
    }
}
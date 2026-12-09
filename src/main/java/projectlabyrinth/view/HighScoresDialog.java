package projectlabyrinth.view;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import projectlabyrinth.model.HighScoreDto;

public class HighScoresDialog extends JDialog
{
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public HighScoresDialog(Frame owner, List<HighScoreDto> scores)
    {
        super(owner, "High Scores", true);
        setLayout(new BorderLayout(10, 10));

        //nem szerkeszthető táblázat a top 10 eredménynek
        String[] columns = { "#", "Név", "Streak", "Idő", "Dátum" };
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };

        for (HighScoreDto dto : scores)
        {
            int mins = (int) (dto.playTimeSeconds() / 60);
            int secs = (int) (dto.playTimeSeconds() % 60);
            String timeStr = String.format("%d:%02d", mins, secs);

            tableModel.addRow(new Object[]
            {
                dto.rank(),
                dto.name(),
                dto.streak(),
                timeStr,
                dto.createdAt().format(DATE_FORMAT)
            });
        }

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        //OK gomb alulra, Enterre is bezárja az ablakot
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> dispose());
        JPanel bottom = new JPanel();
        bottom.add(okButton);
        add(bottom, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(okButton);
        setSize(480, 320);
        setLocationRelativeTo(owner);
    }
}
package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MyTeamsPanel extends JPanel {
    private static final Logger LOG = Logger.getLogger(MyTeamsPanel.class.getName());

    public MyTeamsPanel(long studentId, Runnable onBack) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Teams I Created", teamList(studentId, true));
        tabs.addTab("Joined Teams", teamList(studentId, false));
        add(tabs, BorderLayout.CENTER);

        JButton back = new JButton("Back");
        back.addActionListener(event -> onBack.run());
        add(back, BorderLayout.SOUTH);
    }

    private JPanel teamList(long studentId, boolean created) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(520, 220));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Project", "Course", "Members", "Capacity"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);

        String sql = """
                SELECT t.project_title, t.course_label,
                       (SELECT COUNT(*) FROM team_members m WHERE m.team_id = t.team_id),
                       t.capacity
                FROM teams t
                WHERE
                """ + (created ? " t.creator_id = ? " : """
                        t.creator_id <> ? AND EXISTS (
                            SELECT 1 FROM team_members m
                            WHERE m.team_id = t.team_id AND m.user_id = ?
                        )
                        """) + " ORDER BY t.project_title COLLATE NOCASE, t.team_id";
        try (var connection = Store.connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            if (!created) {
                statement.setLong(2, studentId);
            }
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    model.addRow(new Object[]{rows.getString(1), rows.getString(2),
                            rows.getInt(3), rows.getInt(4)});
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Could not load teams", ex);
            panel.add(new JLabel("Could not load teams. Reopen My Teams to try again."), BorderLayout.NORTH);
            return panel;
        }

        if (model.getRowCount() == 0) {
            panel.add(new JLabel(created ? "You haven't created any teams yet."
                    : "You haven't joined any teams yet."), BorderLayout.NORTH);
        } else {
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
        }
        return panel;
    }
}

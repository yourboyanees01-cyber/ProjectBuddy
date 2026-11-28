package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.example.ProjectRecords.View;

final class DataPanel extends JPanel {
    private static final Logger LOG = Logger.getLogger(DataPanel.class.getName());

    private final long accountId;
    private final View view;
    private final JTextField search = new JTextField(18);
    private final JLabel status = new JLabel(" ");
    private final JButton change = new JButton();
    private final DefaultTableModel model;
    private final JTable table;
    private List<Object[]> rows = List.of();

    DataPanel(long accountId, Runnable onBack, View view) {
        super(new BorderLayout(8, 8));
        this.accountId = accountId;
        this.view = view;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        model = new DefaultTableModel(view.columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setPreferredScrollableViewportSize(new Dimension(600, 240));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> updateAction());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.add(status, BorderLayout.SOUTH);
        if (view == View.STUDENTS) {
            JPanel filters = new JPanel();
            filters.add(new JLabel("Name or sign-in ID"));
            filters.add(search);
            JButton apply = new JButton("Search");
            apply.addActionListener(event -> refresh());
            filters.add(apply);
            search.addActionListener(event -> refresh());
            header.add(filters, BorderLayout.CENTER);
        }
        add(header, BorderLayout.NORTH);

        JPanel actions = new JPanel();
        if (view != View.HISTORY) {
            change.addActionListener(event -> changeSelected());
            actions.add(change);
        }
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> refresh());
        actions.add(refresh);
        JButton back = new JButton("Back");
        back.addActionListener(event -> onBack.run());
        actions.add(back);
        add(actions, BorderLayout.SOUTH);
        refresh();
    }

    private void refresh() {
        table.clearSelection();
        model.setRowCount(0);
        rows = List.of();
        try {
            rows = ProjectRecords.list(view, accountId, search.getText().strip());
            for (Object[] row : rows) {
                model.addRow(row);
            }
            status.setText(rows.isEmpty() ? "No records to display." : rows.size() + " record(s)");
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Could not load records", ex);
            status.setText("Could not load records. Try Refresh.");
        }
        updateAction();
    }

    private void updateAction() {
        int selected = table.getSelectedRow();
        change.setEnabled(selected >= 0);
        if (view == View.STUDENTS) {
            change.setText(selected >= 0 && "Inactive".equals(model.getValueAt(selected, 2))
                    ? "Reactivate Student" : "Deactivate Student");
        } else if (view == View.LISTINGS) {
            change.setText(selected >= 0 && "Hidden".equals(model.getValueAt(selected, 3))
                    ? "Restore Listing" : "Hide Listing");
        }
    }

    private void changeSelected() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return;
        }
        Object[] row = rows.get(selected);
        long id = ((Number) row[row.length - 1]).longValue();
        boolean enabled = view == View.STUDENTS ? "Inactive".equals(row[2]) : "Visible".equals(row[3]);
        try {
            boolean changed = ProjectRecords.moderate(view, accountId, id, enabled);
            refresh();
            if (!changed) {
                JOptionPane.showMessageDialog(this, "That record could not be changed.");
            }
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Could not update record", ex);
            JOptionPane.showMessageDialog(this, "Could not save the change. Try again.");
        }
    }
}

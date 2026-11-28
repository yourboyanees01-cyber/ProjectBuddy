package org.example;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

final class CreatorPanel extends JPanel {
    private static final Logger LOG = Logger.getLogger(CreatorPanel.class.getName());

    private final long creator;
    private final JComboBox<ProjectRecords.Team> teams = new JComboBox<>();
    private final DefaultListModel<String> members = new DefaultListModel<>();
    private final DefaultListModel<ProjectRecords.Request> requests = new DefaultListModel<>();
    private final JList<ProjectRecords.Request> requestList = new JList<>(requests);
    private final JLabel status = new JLabel(" ");
    private final JButton approve = new JButton("Approve");
    private final JButton decline = new JButton("Decline");

    CreatorPanel(long creator, Runnable onBack) {
        super(new BorderLayout(8, 8));
        this.creator = creator;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.add(new JLabel("Your team"), BorderLayout.WEST);
        header.add(teams, BorderLayout.CENTER);
        header.add(status, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        JPanel lists = new JPanel(new GridLayout(1, 2, 8, 8));
        lists.setPreferredSize(new Dimension(640, 240));
        lists.add(listPane(new JList<>(members), "Current Members"));
        lists.add(listPane(requestList, "Pending Requests"));
        add(lists, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        approve.addActionListener(event -> decide(true));
        decline.addActionListener(event -> decide(false));
        actions.add(approve);
        actions.add(decline);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> refreshTeams());
        actions.add(refresh);
        JButton back = new JButton("Back");
        back.addActionListener(event -> onBack.run());
        actions.add(back);
        add(actions, BorderLayout.SOUTH);
        requestList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestList.addListSelectionListener(event -> updateActions());
        refreshTeams();
        teams.addActionListener(event -> refreshLists());
    }

    private JScrollPane listPane(JList<?> list, String title) {
        JScrollPane pane = new JScrollPane(list);
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    private void refreshTeams() {
        try {
            var previous = teams.getSelectedItem();
            var owned = ProjectRecords.ownedTeams(creator);
            teams.setModel(new DefaultComboBoxModel<>(owned.toArray(ProjectRecords.Team[]::new)));
            if (owned.contains(previous)) {
                teams.setSelectedItem(previous);
            }
            refreshLists();
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Could not load owned teams", ex);
            teams.setModel(new DefaultComboBoxModel<>());
            refreshLists();
            status.setText("Could not load your teams. Try Refresh.");
        }
    }

    private void refreshLists() {
        requestList.clearSelection();
        members.clear();
        requests.clear();
        updateActions();
        var team = (ProjectRecords.Team) teams.getSelectedItem();
        if (team == null) {
            status.setText("You haven't created any teams yet.");
            return;
        }
        try {
            var teamMembers = ProjectRecords.members(team.id(), creator);
            var pending = ProjectRecords.pending(team.id(), creator);
            teamMembers.forEach(members::addElement);
            pending.forEach(requests::addElement);
            status.setText(requests.isEmpty() ? "No pending join requests for this team."
                    : "Select a pending request to approve or decline.");
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Could not load team details", ex);
            status.setText("Could not load team details. Try Refresh.");
        }
    }

    private void updateActions() {
        boolean selected = requestList.getSelectedValue() != null;
        approve.setEnabled(selected);
        decline.setEnabled(selected);
    }

    private void decide(boolean accept) {
        var request = requestList.getSelectedValue();
        if (request == null) {
            return;
        }
        try {
            String message;
            if (accept) {
                message = switch (Store.approveJoinRequest(request.id(), creator)) {
                    case ACCEPTED -> "Join request approved.";
                    case FULL -> "The team is full. The request is still Pending.";
                    case UNAVAILABLE -> "This request is no longer eligible for approval.";
                };
            } else {
                message = ProjectRecords.decline(request.id(), creator) ? "Join request declined."
                        : "This request is no longer pending or is unavailable.";
            }
            refreshLists();
            JOptionPane.showMessageDialog(this, message);
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Could not decide join request", ex);
            JOptionPane.showMessageDialog(this, "Could not save the decision. Try again.");
        }
    }
}

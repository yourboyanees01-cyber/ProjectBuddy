package org.example;

import java.awt.Component;
import java.awt.Container;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import org.example.ProjectRecords.View;
import org.example.Store.Accounts;
import org.example.Store.Approval;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

final class ProjectBuddyTest {
    @TempDir
    static Path tempDirectory;

    private static long administrator;

    @BeforeAll
    static void initialize() throws Exception {
        System.setProperty("projectbuddy.database", tempDirectory.resolve("test.db").toString());
        Store.initializeDatabase();
        administrator = createAccount("setup", true);
    }

    @Test
    void registrationAndAdminModeration() throws Exception {
        long admin = administrator;
        long student = createAccount("moderation-student", false);
        assertFalse(Accounts.register("Other Administrator", "other-admin", password(), true));
        assertFalse(Accounts.register("Duplicate", "moderation-student", password()));
        assertNull(Accounts.signIn("moderation-student", "wrong".toCharArray()));
        assertNull(Accounts.signIn("invalid", password()));
        assertEquals("ADMIN", Accounts.signIn("setup", password()).role());
        assertEquals(1, ProjectRecords.list(View.STUDENTS, admin, "moderation-student").size());
        assertEquals(1, ProjectRecords.list(View.STUDENTS, admin, "Student moderation").size());
        assertTrue(ProjectRecords.list(View.STUDENTS, student, "").isEmpty());
        assertFalse(ProjectRecords.moderate(View.STUDENTS, student, student, false));
        assertTrue(ProjectRecords.moderate(View.STUDENTS, admin, student, false));
        assertNull(Accounts.signIn("moderation-student", password()));

        Store.initializeDatabase();
        assertNull(Accounts.signIn("moderation-student", password()));
        assertTrue(ProjectRecords.moderate(View.STUDENTS, admin, student, true));
        assertEquals(student, Accounts.signIn("moderation-student", password()).userId());

        long team = createTeam(student, "Moderation", "Hide and Restore", 3);
        assertFalse(ProjectRecords.moderate(View.LISTINGS, student, team, true));
        assertTrue(ProjectRecords.moderate(View.LISTINGS, admin, team, true));
        assertEquals(0, Store.findVisibleTeams("Moderation", false, student).length);
        Object[] hidden = ProjectRecords.list(View.LISTINGS, admin, "").stream()
                .filter(row -> row[0].equals("Hide and Restore")).findFirst().orElseThrow();
        assertEquals("Hidden", hidden[3]);
        assertEquals(1, ((Number) hidden[4]).intValue());
        assertEquals(3, ((Number) hidden[5]).intValue());
        assertTrue(ProjectRecords.list(View.LISTINGS, student, "").isEmpty());
        assertTrue(ProjectRecords.moderate(View.LISTINGS, admin, team, false));
        assertEquals(1, Store.findVisibleTeams("Moderation", false, student).length);
    }

    @Test
    void requestHistoryOwnershipAndCapacity() throws Exception {
        long owner = createAccount("flow-owner", false);
        long first = createAccount("flow-first", false);
        long second = createAccount("flow-second", false);
        long team = createTeam(owner, "WEB", "THYNKSHELF", 2);
        assertEquals(1, ProjectRecords.members(team, owner).size());
        assertTrue(ProjectRecords.members(team, first).isEmpty());
        assertFalse(Store.submitJoinRequest(team, owner));
        assertTrue(Store.submitJoinRequest(team, first));
        assertFalse(Store.submitJoinRequest(team, first));
        assertTrue(ProjectRecords.list(View.HISTORY, second, "").isEmpty());
        long initial = ProjectRecords.pending(team, owner).getFirst().id();
        assertFalse(ProjectRecords.decline(initial, second));
        assertEquals(Approval.UNAVAILABLE, Store.approveJoinRequest(initial, second));
        assertTrue(ProjectRecords.pending(team, second).isEmpty());
        var rosterBeforeDecline = ProjectRecords.members(team, owner);
        assertTrue(ProjectRecords.decline(initial, owner));
        assertEquals(rosterBeforeDecline, ProjectRecords.members(team, owner));
        assertFalse(ProjectRecords.decline(initial, owner));
        assertEquals("Declined", ProjectRecords.list(View.HISTORY, first, "").getFirst()[2]);
        assertTrue(Store.submitJoinRequest(team, first));
        var resubmissionHistory = ProjectRecords.list(View.HISTORY, first, "");
        assertEquals(2, resubmissionHistory.size());
        assertEquals(List.of("Declined", "Pending"),
                resubmissionHistory.stream().map(row -> (String) row[2]).sorted().toList());
        assertEquals(rosterBeforeDecline, ProjectRecords.members(team, owner));
        assertTrue(Store.submitJoinRequest(team, second));
        var pending = ProjectRecords.pending(team, owner);
        assertEquals("Pending", ProjectRecords.list(View.HISTORY, second, "").getFirst()[2]);
        assertEquals(Approval.ACCEPTED, Store.approveJoinRequest(pending.getFirst().id(), owner));
        assertEquals(Approval.UNAVAILABLE, Store.approveJoinRequest(pending.getFirst().id(), owner));
        assertEquals(Approval.FULL, Store.approveJoinRequest(pending.getLast().id(), owner));
        assertEquals(2, ProjectRecords.members(team, owner).size());
        Store.initializeDatabase();
        assertEquals("Accepted", ProjectRecords.list(View.HISTORY, first, "").getFirst()[2]);
        assertEquals("Pending", ProjectRecords.list(View.HISTORY, second, "").getFirst()[2]);
        assertEquals(0, Store.findVisibleTeams("web", true, second).length);
        assertEquals("Already joined", Store.findVisibleTeams("WEB", false, first)[0][5]);
        assertFalse(Store.submitJoinRequest(team, first));
    }

    @Test
    void failedMembershipWriteRollsBackApproval() throws Exception {
        long owner = createAccount("rollback-owner", false);
        long applicant = createAccount("rollback-applicant", false);
        long team = createTeam(owner, "DB", "Rollback", 3);
        assertTrue(Store.submitJoinRequest(team, applicant));
        long request = ProjectRecords.pending(team, owner).getFirst().id();
        execute("""
                CREATE TRIGGER reject_membership BEFORE INSERT ON team_members
                BEGIN SELECT RAISE(ABORT, 'test write failure'); END
                """);
        try {
            assertThrows(SQLException.class, () -> Store.approveJoinRequest(request, owner));
            assertThrows(SQLException.class, () -> Store.createTeam(owner, "DB", "Failed team", "Test", "SQL", 3));
            assertEquals(1, ProjectRecords.ownedTeams(owner).size());
            assertEquals("Pending", ProjectRecords.list(View.HISTORY, applicant, "").getFirst()[2]);
            assertEquals(1, ProjectRecords.members(team, owner).size());
        } finally {
            execute("DROP TRIGGER reject_membership");
        }
        assertEquals(Approval.ACCEPTED, Store.approveJoinRequest(request, owner));
    }

    @ParameterizedTest
    @CsvSource({"1, false", "2, true", "3, true"})
    void teamCapacityBoundary(int capacity, boolean valid) throws Exception {
        long owner = createAccount("capacity-owner-" + capacity, false);
        if (!valid) {
            assertThrows(SQLException.class, () ->
                    Store.createTeam(owner, "BVA", "Invalid capacity", "Project", "Java", capacity));
            assertTrue(ProjectRecords.ownedTeams(owner).isEmpty());
            return;
        }

        long team = createTeam(owner, "BVA", "Capacity " + capacity, capacity);
        assertEquals(1, ProjectRecords.members(team, owner).size());
        var listing = java.util.Arrays.stream(Store.findVisibleTeams("BVA", false, owner))
                .filter(row -> ((Number) row[6]).longValue() == team)
                .findFirst().orElseThrow();
        assertEquals(capacity - 1, listing[4]);
    }

    @ParameterizedTest
    @CsvSource({"0, false", "1, true", "2, true"})
    void joinRequestOpenPlacesBoundary(int openPlaces, boolean allowed) throws Exception {
        long owner = createAccount("boundary-owner-" + openPlaces, false);
        long applicant = createAccount("boundary-applicant-" + openPlaces, false);
        long team = createTeam(owner, "BVA", "Open places " + openPlaces, Math.max(2, openPlaces + 1));
        if (openPlaces == 0) {
            long member = createAccount("boundary-member", false);
            assertTrue(Store.submitJoinRequest(team, member));
            long request = ProjectRecords.pending(team, owner).getFirst().id();
            assertEquals(Approval.ACCEPTED, Store.approveJoinRequest(request, owner));
        }

        var listing = java.util.Arrays.stream(Store.findVisibleTeams("BVA", false, applicant))
                .filter(row -> ((Number) row[6]).longValue() == team)
                .findFirst().orElseThrow();
        assertEquals(openPlaces, listing[4]);
        assertEquals(allowed, Store.submitJoinRequest(team, applicant));
        var history = ProjectRecords.list(View.HISTORY, applicant, "");
        assertEquals(allowed ? 1 : 0, history.size());
        if (allowed) {
            assertEquals("Pending", history.getFirst()[2]);
        }
    }

    @Test
    void myTeamsDisplaysOwnedAndJoinedMemberships() throws Exception {
        long owner = createAccount("panel-owner", false);
        long member = createAccount("panel-member", false);
        long owned = createTeam(owner, "UI", "Owned", 2);
        assertEquals(1, ProjectRecords.members(owned, owner).size());
        long joined = createTeam(member, "UI", "Joined", 3);
        assertTrue(Store.submitJoinRequest(joined, owner));
        long request = ProjectRecords.pending(joined, member).getFirst().id();
        assertEquals(Approval.ACCEPTED, Store.approveJoinRequest(request, member));

        SwingUtilities.invokeAndWait(() -> {
            var panel = new MyTeamsPanel(owner, () -> {});
            var tabs = components(panel, JTabbedPane.class).getFirst();
            assertEquals("Teams I Created", tabs.getTitleAt(0));
            assertEquals("Joined Teams", tabs.getTitleAt(1));
            var ownedTable = components(tabs.getComponentAt(0), JTable.class).getFirst();
            var joinedTable = components(tabs.getComponentAt(1), JTable.class).getFirst();
            assertEquals("Owned", ownedTable.getValueAt(0, 0));
            assertEquals("Joined", joinedTable.getValueAt(0, 0));
            assertEquals(2, joinedTable.getValueAt(0, 2));
            assertFalse(joinedTable.isCellEditable(0, 0));
            var memberPanel = new MyTeamsPanel(member, () -> {});
            assertTrue(components(memberPanel, JLabel.class).stream()
                    .anyMatch(label -> label.getText().equals("You haven't joined any teams yet.")));
        });
    }

    @Test
    void administratorListingPanelHidesAndRestoresSelectedListing() throws Exception {
        long admin = administrator;
        long owner = createAccount("listing-panel-owner", false);
        createTeam(owner, "UI", "Moderated via panel", 3);

        SwingUtilities.invokeAndWait(() -> {
            var panel = new DataPanel(admin, () -> {}, View.LISTINGS);
            var table = components(panel, JTable.class).getFirst();
            assertFalse(button(panel, "Hide Listing").isEnabled());
            int row = 0;
            while (row < table.getRowCount() && !"Moderated via panel".equals(table.getValueAt(row, 0))) {
                row++;
            }
            assertTrue(row < table.getRowCount(), "Seeded listing should be visible to the administrator");
            table.setRowSelectionInterval(row, row);
            button(panel, "Hide Listing").doClick(0);
            assertEquals("Hidden", table.getValueAt(row, 3));
            table.setRowSelectionInterval(row, row);
            button(panel, "Restore Listing").doClick(0);
            assertEquals("Visible", table.getValueAt(row, 3));
            assertFalse(table.isCellEditable(row, 3));
        });
        assertTrue(java.util.Arrays.stream(Store.findVisibleTeams("UI", false, owner))
                .anyMatch(row -> "Moderated via panel".equals(row[0])));
    }

    @Test
    void creatorPanelEnablesDecisionsOnlyForSelectedPendingRequest() throws Exception {
        long owner = createAccount("creator-panel-owner", false);
        long applicant = createAccount("creator-panel-applicant", false);
        long team = createTeam(owner, "UI", "Review panel team", 2);
        assertTrue(Store.submitJoinRequest(team, applicant));

        SwingUtilities.invokeAndWait(() -> {
            var panel = new CreatorPanel(owner, () -> {});
            var lists = components(panel, JList.class);
            var pending = lists.stream().filter(list ->
                    list.getModel().getSize() == 1
                    && list.getModel().getElementAt(0) instanceof ProjectRecords.Request).findFirst().orElseThrow();
            assertTrue(pending.getModel().getElementAt(0).toString().contains("creator-panel-applicant"));
            assertFalse(button(panel, "Approve").isEnabled());
            pending.setSelectedIndex(0);
            assertTrue(button(panel, "Approve").isEnabled());
            assertTrue(button(panel, "Decline").isEnabled());
            pending.clearSelection();
            assertFalse(button(panel, "Decline").isEnabled());
            var noTeams = new CreatorPanel(applicant, () -> {});
            assertTrue(components(noTeams, JLabel.class).stream()
                    .anyMatch(label -> label.getText().equals("You haven't created any teams yet.")));
        });
    }

    private static JButton button(Container root, String text) {
        return components(root, JButton.class).stream().filter(b -> b.getText().equals(text))
                .findFirst().orElseThrow();
    }

    private static <T extends Component> List<T> components(Component root, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (type.isInstance(root)) {
            result.add(type.cast(root));
        }
        if (root instanceof Container parent) {
            for (Component child : parent.getComponents()) {
                result.addAll(components(child, type));
            }
        }
        return result;
    }

    private static void execute(String sql) throws SQLException {
        try (var connection = Store.connect(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static long createAccount(String id, boolean admin) throws Exception {
        assertTrue(Accounts.register("Student " + id, id, password(), admin));
        return Accounts.signIn(id, password()).userId();
    }

    private static long createTeam(long owner, String course, String title, int capacity) throws SQLException {
        Store.createTeam(owner, course, title, "Project description", "Java", capacity);
        return ProjectRecords.ownedTeams(owner).getFirst().id();
    }

    private static char[] password() {
        return "test-password".toCharArray();
    }
}

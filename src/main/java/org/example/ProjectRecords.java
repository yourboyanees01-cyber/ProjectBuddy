package org.example;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class ProjectRecords {
    enum View {
        HISTORY(new String[]{"Project", "Course", "Status"}, """
                SELECT t.project_title, t.course_label,
                       CASE r.status WHEN 'PENDING' THEN 'Pending'
                           WHEN 'ACCEPTED' THEN 'Accepted' ELSE 'Declined' END
                FROM join_requests r JOIN teams t ON t.team_id = r.team_id
                WHERE r.applicant_id = ? ORDER BY r.request_id DESC
                """),
        STUDENTS(new String[]{"Student", "Sign-in ID", "Status"}, """
                SELECT u.display_name, u.sign_in_id,
                       CASE u.is_active WHEN 1 THEN 'Active' ELSE 'Inactive' END, u.user_id
                FROM users u
                WHERE u.role = 'STUDENT' AND EXISTS (
                    SELECT 1 FROM users WHERE user_id = ? AND role = 'ADMIN' AND is_active = 1
                ) AND (instr(lower(u.display_name), lower(?)) > 0
                    OR instr(lower(u.sign_in_id), lower(?)) > 0)
                ORDER BY u.display_name COLLATE NOCASE, u.user_id
                """),
        LISTINGS(new String[]{"Project", "Course", "Creator", "Visibility", "Members", "Capacity"}, """
                SELECT t.project_title, t.course_label, u.display_name,
                       CASE t.is_hidden WHEN 1 THEN 'Hidden' ELSE 'Visible' END,
                       (SELECT COUNT(*) FROM team_members m WHERE m.team_id = t.team_id),
                       t.capacity, t.team_id
                FROM teams t JOIN users u ON u.user_id = t.creator_id
                WHERE EXISTS (SELECT 1 FROM users WHERE user_id = ? AND role = 'ADMIN' AND is_active = 1)
                ORDER BY t.project_title COLLATE NOCASE, t.team_id
                """);

        final String[] columns;
        final String sql;

        View(String[] columns, String sql) {
            this.columns = columns;
            this.sql = sql;
        }
    }

    record Team(long id, String title, String course) {
        @Override
        public String toString() {
            return title + " (" + course + ")";
        }
    }

    record Request(long id, String name, String signInId) {
        @Override
        public String toString() {
            return name + " (" + signInId + ")";
        }
    }

    static List<Object[]> list(View view, long accountId, String search) throws SQLException {
        try (var connection = Store.connect();
             var query = connection.prepareStatement(view.sql)) {
            query.setLong(1, accountId);
            if (view == View.STUDENTS) {
                query.setString(2, search);
                query.setString(3, search);
            }
            try (var rows = query.executeQuery()) {
                int count = rows.getMetaData().getColumnCount();
                List<Object[]> data = new ArrayList<>();
                while (rows.next()) {
                    Object[] row = new Object[count];
                    for (int i = 0; i < count; i++) {
                        row[i] = rows.getObject(i + 1);
                    }
                    data.add(row);
                }
                return data;
            }
        }
    }

    static boolean moderate(View view, long admin, long target, boolean enabled) throws SQLException {
        String sql = switch (view) {
            case STUDENTS -> """
                    UPDATE users SET is_active = ? WHERE user_id = ? AND role = 'STUDENT'
                      AND EXISTS (SELECT 1 FROM users WHERE user_id = ? AND role = 'ADMIN' AND is_active = 1)
                    """;
            case LISTINGS -> """
                    UPDATE teams SET is_hidden = ? WHERE team_id = ?
                      AND EXISTS (SELECT 1 FROM users WHERE user_id = ? AND role = 'ADMIN' AND is_active = 1)
                    """;
            case HISTORY -> throw new IllegalArgumentException("Request history is read-only.");
        };
        try (var connection = Store.connect();
             var update = connection.prepareStatement(sql)) {
            update.setInt(1, enabled ? 1 : 0);
            update.setLong(2, target);
            update.setLong(3, admin);
            return update.executeUpdate() == 1;
        }
    }

    static List<Team> ownedTeams(long creator) throws SQLException {
        try (var connection = Store.connect();
             var query = connection.prepareStatement("""
                     SELECT team_id, project_title, course_label FROM teams
                     WHERE creator_id = ? ORDER BY project_title COLLATE NOCASE, team_id
                     """)) {
            query.setLong(1, creator);
            try (var rows = query.executeQuery()) {
                List<Team> teams = new ArrayList<>();
                while (rows.next()) {
                    teams.add(new Team(rows.getLong(1), rows.getString(2), rows.getString(3)));
                }
                return teams;
            }
        }
    }

    static List<String> members(long team, long creator) throws SQLException {
        try (var connection = Store.connect();
             var query = connection.prepareStatement("""
                     SELECT u.display_name, u.sign_in_id
                     FROM team_members m JOIN teams t ON t.team_id = m.team_id
                     JOIN users u ON u.user_id = m.user_id
                     WHERE t.team_id = ? AND t.creator_id = ?
                     ORDER BY u.display_name COLLATE NOCASE, u.user_id
                     """)) {
            bindIds(query, team, creator);
            try (var rows = query.executeQuery()) {
                List<String> members = new ArrayList<>();
                while (rows.next()) {
                    members.add(rows.getString(1) + " (" + rows.getString(2) + ")");
                }
                return members;
            }
        }
    }

    static List<Request> pending(long team, long creator) throws SQLException {
        try (var connection = Store.connect();
             var query = connection.prepareStatement("""
                     SELECT r.request_id, u.display_name, u.sign_in_id
                     FROM join_requests r JOIN teams t ON t.team_id = r.team_id
                     JOIN users u ON u.user_id = r.applicant_id
                     WHERE t.team_id = ? AND t.creator_id = ? AND r.status = 'PENDING'
                     ORDER BY r.request_id
                     """)) {
            bindIds(query, team, creator);
            try (var rows = query.executeQuery()) {
                List<Request> requests = new ArrayList<>();
                while (rows.next()) {
                    requests.add(new Request(rows.getLong(1), rows.getString(2), rows.getString(3)));
                }
                return requests;
            }
        }
    }

    static boolean decline(long request, long creator) throws SQLException {
        try (var connection = Store.connect();
             var update = connection.prepareStatement("""
                     UPDATE join_requests AS r SET status = 'DECLINED'
                     WHERE r.request_id = ? AND r.status = 'PENDING'
                       AND EXISTS (SELECT 1 FROM teams t WHERE t.team_id = r.team_id AND t.creator_id = ?)
                     """)) {
            bindIds(update, request, creator);
            return update.executeUpdate() == 1;
        }
    }

    private static void bindIds(PreparedStatement statement, long first, long second) throws SQLException {
        statement.setLong(1, first);
        statement.setLong(2, second);
    }
}

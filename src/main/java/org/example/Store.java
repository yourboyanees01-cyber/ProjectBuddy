package org.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Store {
    private static final String DATABASE_URL = "jdbc:sqlite:" + System.getProperty("projectbuddy.database", "projectbuddy.db");

    static Connection connect() throws SQLException {
        var connection = DriverManager.getConnection(DATABASE_URL);
        try (var settings = connection.createStatement()) {
            settings.execute("PRAGMA foreign_keys = ON");
            settings.execute("PRAGMA busy_timeout = 5000");
            return connection;
        } catch (SQLException ex) {
            connection.close();
            throw ex;
        }
    }

    static void initializeDatabase() throws IOException, SQLException {
        try (var input = Store.class.getResourceAsStream("/schema.sql")) {
            if (input == null) {
                throw new IOException("Put schema.sql in src/main/resources.");
            }
            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8)
                    .replaceAll("(?m)^\\s*--[^\\r\\n]*", "");
            try (var connection = connect();
                 var statement = connection.createStatement()) {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql.trim());
                    }
                }
            }
        }
    }

    static Object[][] findVisibleTeams(String course, boolean openOnly, long userId) throws SQLException {
        String sql = """
                SELECT project_title, course_label, description, desired_skills,
                       capacity - (SELECT COUNT(*) FROM team_members m WHERE m.team_id = t.team_id) AS open_places,
                       CASE
                           WHEN creator_id = ? THEN 'Your team'
                           WHEN EXISTS (SELECT 1 FROM team_members WHERE team_id = t.team_id AND user_id = ?)
                               THEN 'Already joined'
                           WHEN EXISTS (SELECT 1 FROM join_requests WHERE team_id = t.team_id
                                        AND applicant_id = ? AND status = 'PENDING') THEN 'Pending'
                           WHEN capacity <= (SELECT COUNT(*) FROM team_members WHERE team_id = t.team_id)
                               THEN 'Full'
                           ELSE 'Available'
                       END,
                       team_id
                FROM teams t
                WHERE is_hidden = 0
                  AND (? = '' OR course_label = ? COLLATE NOCASE)
                  AND (? = 0 OR capacity > (SELECT COUNT(*) FROM team_members m WHERE m.team_id = t.team_id))
                ORDER BY course_label COLLATE NOCASE, project_title COLLATE NOCASE, team_id
                """;
        var teams = new java.util.ArrayList<Object[]>();
        try (var connection = connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, userId);
            statement.setLong(3, userId);
            statement.setString(4, course);
            statement.setString(5, course);
            statement.setInt(6, openOnly ? 1 : 0);
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    teams.add(new Object[]{rows.getString(1), rows.getString(2), rows.getString(3),
                            rows.getString(4), rows.getInt(5), rows.getString(6), rows.getLong(7)});
                }
            }
        }
        return teams.toArray(Object[][]::new);
    }

    static boolean submitJoinRequest(long teamId, long applicantId) throws SQLException {
        String sql = """
                INSERT INTO join_requests (team_id, applicant_id)
                SELECT t.team_id, u.user_id
                FROM teams t CROSS JOIN users u
                WHERE t.team_id = ? AND u.user_id = ?
                  AND u.role = 'STUDENT' AND u.is_active = 1
                  AND t.creator_id <> u.user_id AND t.is_hidden = 0
                  AND t.capacity > (SELECT COUNT(*) FROM team_members WHERE team_id = t.team_id)
                  AND NOT EXISTS (SELECT 1 FROM team_members
                                  WHERE team_id = t.team_id AND user_id = u.user_id)
                ON CONFLICT(team_id, applicant_id) WHERE status = 'PENDING' DO NOTHING
                """;
        try (var connection = connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, teamId);
            statement.setLong(2, applicantId);
            return statement.executeUpdate() == 1;
        }
    }

    enum Approval { ACCEPTED, FULL, UNAVAILABLE }

    static Approval approveJoinRequest(long requestId, long creatorId) throws SQLException {
        String accept = """
                UPDATE join_requests AS r SET status = 'ACCEPTED'
                WHERE r.request_id = ? AND r.status = 'PENDING'
                  AND EXISTS (
                      SELECT 1 FROM teams t JOIN users u ON u.user_id = r.applicant_id
                      WHERE t.team_id = r.team_id AND t.creator_id = ? AND t.is_hidden = 0
                        AND t.creator_id <> u.user_id AND u.is_active = 1 AND u.role = 'STUDENT'
                        AND t.capacity > (SELECT COUNT(*) FROM team_members WHERE team_id = t.team_id)
                        AND NOT EXISTS (SELECT 1 FROM team_members
                                        WHERE team_id = t.team_id AND user_id = u.user_id)
                  )
                """;
        try (var connection = connect()) {
            connection.setAutoCommit(false);
            try (var decision = connection.prepareStatement(accept);
                 var membership = connection.prepareStatement("""
                         INSERT INTO team_members (team_id, user_id)
                         SELECT team_id, applicant_id FROM join_requests WHERE request_id = ?
                         """)) {
                decision.setLong(1, requestId);
                decision.setLong(2, creatorId);
                if (decision.executeUpdate() == 0) {
                    Approval result = approvalRejection(connection, requestId, creatorId);
                    connection.rollback();
                    return result;
                }
                membership.setLong(1, requestId);
                membership.executeUpdate();
                connection.commit();
                return Approval.ACCEPTED;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private static Approval approvalRejection(Connection connection, long requestId, long creatorId)
            throws SQLException {
        try (var query = connection.prepareStatement("""
                SELECT 1 FROM join_requests r JOIN teams t ON t.team_id = r.team_id
                WHERE r.request_id = ? AND t.creator_id = ? AND r.status = 'PENDING'
                  AND t.capacity <= (SELECT COUNT(*) FROM team_members WHERE team_id = t.team_id)
                """)) {
            query.setLong(1, requestId);
            query.setLong(2, creatorId);
            try (var rows = query.executeQuery()) {
                return rows.next() ? Approval.FULL : Approval.UNAVAILABLE;
            }
        }
    }

    static void createTeam(long creatorId, String course, String title,
                                   String description, String skills, int capacity) throws SQLException {
        try (var connection = connect()) {
            connection.setAutoCommit(false);
            try (var team = connection.prepareStatement("""
                         INSERT INTO teams (creator_id, course_label, project_title, description, desired_skills, capacity)
                         VALUES (?, ?, ?, ?, ?, ?)
                         RETURNING team_id
                         """);
                 var member = connection.prepareStatement(
                         "INSERT INTO team_members (team_id, user_id) VALUES (?, ?)")) {
                team.setLong(1, creatorId);
                team.setString(2, course);
                team.setString(3, title);
                team.setString(4, description);
                team.setString(5, skills);
                team.setInt(6, capacity);
                long teamId;
                try (var rows = team.executeQuery()) {
                    if (!rows.next()) {
                        throw new SQLException("The new team ID was unavailable.");
                    }
                    teamId = rows.getLong(1);
                }
                member.setLong(1, teamId);
                member.setLong(2, creatorId);
                member.executeUpdate();
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    record Account(long userId, String displayName, String role) {}

    static final class Accounts {
        private static final SecureRandom RANDOM = new SecureRandom();
        private static final int ITERATIONS = 600_000;

        static boolean register(String name, String id, char[] password)
                throws SQLException, GeneralSecurityException {
            return register(name, id, password, false);
        }

        static boolean register(String name, String id, char[] password, boolean admin)
                throws SQLException, GeneralSecurityException {
            if (name.isBlank() || id.isBlank() || isBlank(password)) {
                throw new IllegalArgumentException("Name, sign-in ID, and password are required.");
            }
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            var encoder = Base64.getEncoder();
            String hash = encoder.encodeToString(salt) + ":" + encoder.encodeToString(derive(password, salt));

            try (var connection = connect();
                 var statement = connection.prepareStatement("""
                         INSERT INTO users (display_name, sign_in_id, password_hash, role)
                         SELECT ?, ?, ?, ?
                         WHERE ? = 0 OR NOT EXISTS (SELECT 1 FROM users WHERE role = 'ADMIN')
                         ON CONFLICT(sign_in_id) DO NOTHING
                         """)) {
                statement.setString(1, name);
                statement.setString(2, id);
                statement.setString(3, hash);
                statement.setString(4, admin ? "ADMIN" : "STUDENT");
                statement.setInt(5, admin ? 1 : 0);
                return statement.executeUpdate() == 1;
            }
        }

        static Account signIn(String id, char[] password)
                throws SQLException, GeneralSecurityException {
            if (id.isBlank() || isBlank(password)) {
                return null;
            }
            try (var connection = connect();
                 var statement = connection.prepareStatement("""
                         SELECT user_id, display_name, role, password_hash
                         FROM users WHERE sign_in_id = ? AND is_active = 1
                         """)) {
                statement.setString(1, id);
                try (var rows = statement.executeQuery()) {
                    if (!rows.next()) {
                        return null;
                    }
                    String[] parts = rows.getString("password_hash").split(":", -1);
                    if (parts.length != 2) {
                        return null;
                    }
                    try {
                        var decoder = Base64.getDecoder();
                        byte[] salt = decoder.decode(parts[0]);
                        byte[] expectedHash = decoder.decode(parts[1]);
                        if (MessageDigest.isEqual(expectedHash, derive(password, salt))) {
                            return new Account(rows.getLong("user_id"), rows.getString("display_name"), rows.getString("role"));
                        }
                    } catch (IllegalArgumentException ex) {
                        return null;
                    }
                    return null;
                }
            }
        }

        static boolean isBlank(char[] password) {
            for (char character : password) {
                if (!Character.isWhitespace(character)) {
                    return false;
                }
            }
            return true;
        }

        private static byte[] derive(char[] password, byte[] salt) throws GeneralSecurityException {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
        }
    }
}

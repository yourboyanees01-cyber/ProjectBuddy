package org.example;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.*;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Main {
    private static final String DATABASE_URL = "jdbc:sqlite:projectbuddy.db";
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        try {
            initializeDatabase();
        } catch (IOException | SQLException ex) {
            LOG.log(Level.SEVERE, "Database initialization failed", ex);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null, ex.getMessage(), "ProjectBuddy Startup Error", JOptionPane.ERROR_MESSAGE));
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("ProjectBuddy");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            showSignIn(window);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    private static void initializeDatabase() throws IOException, SQLException {
        try (var input = Main.class.getResourceAsStream("/schema.sql")) {
            if (input == null) {
                throw new IOException("Put schema.sql in src/main/resources.");
            }
            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8)
                    .replaceAll("(?m)^\\s*--[^\\r\\n]*", "");
            try (var connection = DriverManager.getConnection(DATABASE_URL);
                 var statement = connection.createStatement()) {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql.trim());
                    }
                }
            }
        }
    }

    private static JPanel form() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private static void showSignIn(JFrame window) {
        JPanel panel = form();
        JTextField id = new JTextField(24);
        JPasswordField password = new JPasswordField(24);
        JButton signIn = new JButton("Sign In");
        JButton register = new JButton("Create Student Account");

        panel.add(new JLabel("Sign-in ID"));
        panel.add(id);
        panel.add(new JLabel("Password"));
        panel.add(password);
        panel.add(signIn);
        panel.add(register);

        signIn.addActionListener(event -> {
            char[] entered = password.getPassword();
            password.setText("");
            try {
                Account account = Accounts.signIn(id.getText().strip(), entered);
                if (account == null) {
                    JOptionPane.showMessageDialog(window, "Sign-in failed. Check your credentials and account status.");
                } else {
                    showSignedIn(window, account);
                }
            } catch (SQLException | GeneralSecurityException ex) {
                showFailure(window, ex);
            } finally {
                Arrays.fill(entered, '\0');
            }
        });
        register.addActionListener(event -> {
            password.setText("");
            showRegistration(window);
        });
        window.setTitle("ProjectBuddy — Sign In");
        window.setContentPane(panel);
        window.getRootPane().setDefaultButton(signIn);
        window.pack();
        id.requestFocusInWindow();
    }

    private static void showRegistration(JFrame window) {
        JPanel panel = form();
        JTextField name = new JTextField(24);
        JTextField id = new JTextField(24);
        JPasswordField password = new JPasswordField(24);
        JButton create = new JButton("Create Account");
        JButton back = new JButton("Back to Sign In");
        panel.add(new JLabel("Display Name"));
        panel.add(name);
        panel.add(new JLabel("Sign-in ID"));
        panel.add(id);
        panel.add(new JLabel("Password"));
        panel.add(password);
        panel.add(create);
        panel.add(back);

        create.addActionListener(event -> {
            char[] entered = password.getPassword();
            password.setText("");
            try {
                if (name.getText().isBlank() || id.getText().isBlank() || Accounts.isBlank(entered)) {
                    JOptionPane.showMessageDialog(window, "Enter a display name, sign-in ID, and password.");
                } else if (Accounts.register(name.getText().strip(), id.getText().strip(), entered)) {
                    showSignIn(window);
                    JOptionPane.showMessageDialog(window, "Account created. You can now sign in.");
                } else {
                    JOptionPane.showMessageDialog(window, "That sign-in ID is already in use.");
                }
            } catch (SQLException | GeneralSecurityException ex) {
                showFailure(window, ex);
            } finally {
                Arrays.fill(entered, '\0');
            }
        });
        back.addActionListener(event -> {
            password.setText("");
            showSignIn(window);
        });
        window.setTitle("ProjectBuddy — Create Account");
        window.setContentPane(panel);
        window.getRootPane().setDefaultButton(create);
        window.pack();
        name.requestFocusInWindow();
    }

    private static void showSignedIn(JFrame window, Account account) {
        JPanel panel = form();
        String view = account.role().equals("ADMIN") ? "Administrator" : "Student";
        panel.add(new JLabel("Signed in as " + account.displayName() + " (" + view + ")"));
        if (account.role().equals("STUDENT")) {
            JButton createTeam = new JButton("Create Team");
            createTeam.addActionListener(event -> showCreateTeam(window, account));
            panel.add(createTeam);
        }
        JButton signOut = new JButton("Sign Out");
        signOut.addActionListener(event -> showSignIn(window));
        panel.add(signOut);
        window.setTitle("ProjectBuddy — " + view);
        window.setContentPane(panel);
        window.getRootPane().setDefaultButton(null);
        window.pack();
    }

    private static void showCreateTeam(JFrame window, Account account) {
        JPanel panel = form();
        String[] labels = {"Course Label", "Project Title", "Description", "Desired Skills", "Maximum Team Size"};
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            fields[i] = new JTextField(28);
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        panel.add(new JLabel("The creator counts as one member."));
        JButton save = new JButton("Create Team");
        JButton back = new JButton("Back");
        panel.add(save);
        panel.add(back);
        save.addActionListener(event -> {
            String[] values = Arrays.stream(fields).map(field -> field.getText().strip()).toArray(String[]::new);
            if (Arrays.stream(values).anyMatch(String::isEmpty)) {
                JOptionPane.showMessageDialog(window, "Fill in every team field.");
                return;
            }

            int capacity;
            try {
                capacity = Integer.parseInt(values[4]);
                if (capacity < 2) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(window, "Enter a whole-number team size of at least 2.");
                return;
            }

            try {
                createTeam(account.userId(), values[0], values[1], values[2], values[3], capacity);
                showSignedIn(window, account);
                JOptionPane.showMessageDialog(window,
                        "Team created: " + values[1] + ". Open places: " + (capacity - 1) + ".");
            } catch (SQLException ex) {
                LOG.log(Level.WARNING, "Team creation failed", ex);
                JOptionPane.showMessageDialog(window, "The team could not be saved. Try again.",
                        "Team Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        back.addActionListener(event -> showSignedIn(window, account));
        window.setTitle("ProjectBuddy — Create Team");
        window.setContentPane(panel);
        window.getRootPane().setDefaultButton(save);
        window.pack();
    }

    private static void createTeam(long creatorId, String course, String title,
                                   String description, String skills, int capacity) throws SQLException {
        try (var connection = DriverManager.getConnection(DATABASE_URL)) {
            try (var settings = connection.createStatement()) {
                settings.execute("PRAGMA foreign_keys = ON");
            }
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

    private static void showFailure(JFrame window, Exception ex) {
        LOG.log(Level.WARNING, "Account operation failed", ex);
        JOptionPane.showMessageDialog(window, "ProjectBuddy could not complete the operation. Try again.",
                "Account Error", JOptionPane.ERROR_MESSAGE);
    }

    private record Account(long userId, String displayName, String role) {}

    private static final class Accounts {
        private static final SecureRandom RANDOM = new SecureRandom();
        private static final int ITERATIONS = 600_000;

        static boolean register(String name, String id, char[] password)
                throws SQLException, GeneralSecurityException {
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            var encoder = Base64.getEncoder();
            String hash = encoder.encodeToString(salt) + ":" + encoder.encodeToString(derive(password, salt));

            try (var connection = DriverManager.getConnection(DATABASE_URL);
                 var statement = connection.prepareStatement("""
                         INSERT INTO users (display_name, sign_in_id, password_hash)
                         VALUES (?, ?, ?)
                         ON CONFLICT(sign_in_id) DO NOTHING
                         """)) {
                statement.setString(1, name);
                statement.setString(2, id);
                statement.setString(3, hash);
                return statement.executeUpdate() == 1;
            }
        }

        static Account signIn(String id, char[] password)
                throws SQLException, GeneralSecurityException {
            if (id.isBlank() || isBlank(password)) {
                return null;
            }
            try (var connection = DriverManager.getConnection(DATABASE_URL);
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

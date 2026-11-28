package org.example;

import javax.swing.*;
import org.example.Store.Account;
import org.example.Store.Accounts;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        try {
            Store.initializeDatabase();
            if (args.length == 1 && args[0].equals("--setup-admin")) {
                setupAdministrator();
                return;
            }
        } catch (IOException | SQLException | GeneralSecurityException | IllegalArgumentException ex) {
            LOG.log(Level.SEVERE, "ProjectBuddy startup failed", ex);
            if (args.length > 0) {
                System.exit(1);
                return;
            }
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

    private static void setupAdministrator() throws SQLException, GeneralSecurityException {
        var console = System.console();
        if (console == null) {
            throw new IllegalArgumentException("Run administrator setup from an interactive terminal.");
        }
        String id = console.readLine("Administrator sign-in ID: ");
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A sign-in ID is required.");
        }
        char[] password = console.readPassword("Administrator password: ");
        if (password == null) {
            throw new IllegalArgumentException("A password is required.");
        }
        try {
            if (!Accounts.register("System Administrator", id.strip(), password, true)) {
                throw new IllegalArgumentException("An administrator already exists or the sign-in ID is taken.");
            }
            console.printf("Administrator created.%n");
        } finally {
            Arrays.fill(password, '\0');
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
            JButton myTeams = new JButton("My Teams");
            myTeams.addActionListener(event -> {
                window.setTitle("ProjectBuddy — My Teams");
                window.setContentPane(
                        new MyTeamsPanel(account.userId(), () -> showSignedIn(window, account)));
                window.getRootPane().setDefaultButton(null);
                window.pack();
            });
            panel.add(myTeams);
            JButton browse = new JButton("Browse Teams");
            browse.addActionListener(event -> showBrowseTeams(window, account));
            panel.add(browse);
            JButton requests = new JButton("Review Join Requests");
            requests.addActionListener(event -> showJoinRequests(window, account));
            panel.add(requests);
            JButton history = new JButton("My Requests");
            history.addActionListener(event -> showPanel(window, "My Requests",
                    new DataPanel(account.userId(), () -> showSignedIn(window, account), ProjectRecords.View.HISTORY)));
            panel.add(history);
        } else if (account.role().equals("ADMIN")) {
            JButton students = new JButton("Manage Students");
            students.addActionListener(event -> showPanel(window, "Manage Students",
                    new DataPanel(account.userId(), () -> showSignedIn(window, account), ProjectRecords.View.STUDENTS)));
            panel.add(students);
            JButton listings = new JButton("Manage Listings");
            listings.addActionListener(event -> showPanel(window, "Manage Listings",
                    new DataPanel(account.userId(), () -> showSignedIn(window, account), ProjectRecords.View.LISTINGS)));
            panel.add(listings);
        }
        JButton signOut = new JButton("Sign Out");
        signOut.addActionListener(event -> showSignIn(window));
        panel.add(signOut);
        window.setTitle("ProjectBuddy — " + view);
        window.setContentPane(panel);
        window.getRootPane().setDefaultButton(null);
        window.pack();
    }

    private static void showBrowseTeams(JFrame window, Account account) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel filters = new JPanel();
        JTextField course = new JTextField(18);
        JCheckBox openOnly = new JCheckBox("Only teams with open places");
        JButton apply = new JButton("Apply Filters");
        JButton reset = new JButton("Clear Filters");
        filters.add(new JLabel("Course"));
        filters.add(course);
        filters.add(openOnly);
        filters.add(apply);
        filters.add(reset);
        panel.add(filters, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Project", "Course", "Description", "Desired Skills", "Open Places", "Join Status", "Team ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.removeColumn(table.getColumnModel().getColumn(6));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        JLabel status = new JLabel(" ");
        JButton back = new JButton("Back");
        footer.add(status, BorderLayout.CENTER);
        JButton request = new JButton("Request to Join");
        request.setEnabled(false);
        JPanel actions = new JPanel();
        actions.add(request);
        actions.add(back);
        footer.add(actions, BorderLayout.EAST);
        table.getSelectionModel().addListSelectionListener(event -> {
            int row = table.getSelectedRow();
            request.setEnabled(row >= 0 && "Available".equals(
                    model.getValueAt(table.convertRowIndexToModel(row), 5)));
        });
        panel.add(footer, BorderLayout.SOUTH);

        Runnable refresh = () -> {
            try {
                Object[][] teams = Store.findVisibleTeams(course.getText().strip(), openOnly.isSelected(), account.userId());
                model.setRowCount(0);
                for (Object[] team : teams) {
                    model.addRow(team);
                }
                status.setText(teams.length == 0 ? "No teams match these filters." : "Teams found: " + teams.length);
            } catch (SQLException ex) {
                LOG.log(Level.WARNING, "Could not load teams", ex);
                status.setText("Could not refresh teams. Try Apply Filters again.");
            }
        };
        request.addActionListener(event -> {
            int selected = table.getSelectedRow();
            if (selected < 0) {
                return;
            }
            long teamId = (long) model.getValueAt(table.convertRowIndexToModel(selected), 6);
            try {
                boolean submitted = Store.submitJoinRequest(teamId, account.userId());
                refresh.run();
                JOptionPane.showMessageDialog(window, submitted
                        ? "Join request submitted."
                        : "This team is no longer available to request.");
            } catch (SQLException ex) {
                LOG.log(Level.WARNING, "Could not submit join request", ex);
                JOptionPane.showMessageDialog(window, "Could not submit the join request. Try again.");
            }
        });
        apply.addActionListener(event -> refresh.run());
        course.addActionListener(event -> refresh.run());
        openOnly.addActionListener(event -> refresh.run());
        reset.addActionListener(event -> {
            course.setText("");
            openOnly.setSelected(false);
            refresh.run();
        });
        back.addActionListener(event -> showSignedIn(window, account));
        window.setTitle("ProjectBuddy — Browse Teams");
        window.setContentPane(panel);
        window.getRootPane().setDefaultButton(apply);
        window.pack();
        refresh.run();
    }

    private static void showJoinRequests(JFrame window, Account account) {
        showPanel(window, "Review Join Requests",
                new CreatorPanel(account.userId(), () -> showSignedIn(window, account)));
    }

    private static void showPanel(JFrame window, String title, JPanel panel) {
        window.setTitle("ProjectBuddy — " + title);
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
                Store.createTeam(account.userId(), values[0], values[1], values[2], values[3], capacity);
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

    private static void showFailure(JFrame window, Exception ex) {
        LOG.log(Level.WARNING, "Account operation failed", ex);
        JOptionPane.showMessageDialog(window, "ProjectBuddy could not complete the operation. Try again.",
                "Account Error", JOptionPane.ERROR_MESSAGE);
    }

}

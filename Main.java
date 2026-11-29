import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class Main extends JFrame {
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<String> services = new ArrayList<>();
    private final List<String> announcements = new ArrayList<>();
    private int nextId = 1;
    private User currentUser;

    private final Color navy = new Color(25, 48, 82);
    private final Color blue = new Color(45, 105, 170);
    private final Color light = new Color(245, 247, 250);

    public Main() {
        services.add("Certificate Request");
        services.add("Youth Assistance");
        services.add("Community Concern");
        announcements.add("Welcome to the SK Automated Appointment and Management System!");
        setTitle("SK Automated Appointment and Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 560));
        setLocationRelativeTo(null);
        showLogin();
    }

    private void showLogin() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(light);
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(32, 38, 32, 38));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(430, 430));

        JLabel title = new JLabel("SK APPOINTMENT SYSTEM");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(navy);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sangguniang Kabataan Services Portal");
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Resident", "SK Official", "Staff"});
        JTextField extraField = new JTextField();

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        addField(card, "Full name", nameField);
        addField(card, "Email address", emailField);
        addField(card, "Select role", roleBox);
        addField(card, "Address (resident) / Position (official)", extraField);

        JButton login = button("Continue to Dashboard");
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        login.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String role = (String) roleBox.getSelectedItem();
            if (name.isEmpty() || email.isEmpty()) {
                message("Please enter your name and email address.", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (role.equals("Resident")) {
                currentUser = new Resident("R-" + email, name, email, extraField.getText().trim(), "");
            } else if (role.equals("SK Official")) {
                currentUser = new SKOfficial("O-" + email, name, email,
                        extraField.getText().trim().isEmpty() ? "SK Official" : extraField.getText().trim());
            } else {
                currentUser = new SKStaff("S-" + email, name, email);
            }
            showDashboard();
        });
        card.add(Box.createVerticalStrut(15));
        card.add(login);
        JLabel note = new JLabel("Classroom prototype • Demo role selection");
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.setForeground(Color.GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(15));
        card.add(note);

        page.add(card);
        setContentPane(page);
        revalidate();
        repaint();
    }

    private void addField(JPanel panel, String label, JComponent field) {
        JLabel text = new JLabel(label);
        text.setFont(new Font("SansSerif", Font.BOLD, 12));
        text.setForeground(navy);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panel.add(text);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(blue);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void message(String text, int type) {
        JOptionPane.showMessageDialog(this, text, "SK Appointment System", type);
    }

    private void showDashboard() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(light);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));
        JLabel heading = new JLabel("SK AUTOMATED APPOINTMENT SYSTEM");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel welcome = new JLabel(" " + currentUser.getName() + "  |  " + currentUser.getRole() + " ");
        welcome.setForeground(Color.WHITE);
        header.add(heading, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        if (currentUser instanceof Resident) {
            tabs.addTab("Book Appointment", residentBookingPanel());
            tabs.addTab("My Appointments", residentAppointmentsPanel());
            tabs.addTab("Services & Announcements", publicInfoPanel());
        } else if (currentUser instanceof SKOfficial) {
            tabs.addTab("Appointments", managementPanel(true));
            tabs.addTab("Manage Services", servicePanel());
            tabs.addTab("Announcements", announcementPanel());
            tabs.addTab("Residents", residentsPanel());
        } else {
            tabs.addTab("Appointments", managementPanel(false));
            tabs.addTab("Residents", residentsPanel());
        }
        root.add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> {
            currentUser = null;
            showLogin();
        });
        footer.add(logout);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        revalidate();
        repaint();
    }

    private JPanel residentBookingPanel() {
        JPanel panel = formPanel();
        JTextField name = new JTextField(currentUser.getName());
        JTextField email = new JTextField(currentUser.getEmail());
        JComboBox<String> service = new JComboBox<>(services.toArray(new String[0]));
        JTextField date = new JTextField(LocalDate.now().plusDays(1).toString());
        JTextArea purpose = new JTextArea(4, 25);
        purpose.setLineWrap(true);
        purpose.setWrapStyleWord(true);

        addFormRow(panel, "Full name", name);
        addFormRow(panel, "Email", email);
        addFormRow(panel, "Service", service);
        addFormRow(panel, "Appointment date (YYYY-MM-DD)", date);
        addFormRow(panel, "Purpose", new JScrollPane(purpose));

        JButton submit = button("Submit Appointment");
        submit.addActionListener(e -> {
            try {
                LocalDate chosenDate = LocalDate.parse(date.getText().trim());
                if (chosenDate.isBefore(LocalDate.now())) {
                    message("Please choose today or a future date.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (name.getText().trim().isEmpty() || email.getText().trim().isEmpty()
                        || purpose.getText().trim().isEmpty()) {
                    message("Please complete all fields.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                appointments.add(new Appointment(nextId++, name.getText().trim(), email.getText().trim(),
                        (String) service.getSelectedItem(), chosenDate, purpose.getText().trim()));
                message("Your appointment has been submitted. Status: Pending.", JOptionPane.INFORMATION_MESSAGE);
                purpose.setText("");
            } catch (DateTimeParseException ex) {
                message("Enter the date in YYYY-MM-DD format.", JOptionPane.ERROR_MESSAGE);
            }
        });
        panel.add(Box.createVerticalStrut(10));
        panel.add(submit);
        return panel;
    }

    private JPanel residentAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        DefaultTableModel model = tableModel();
        JTable table = new JTable(model);
        refreshResidentTable(model);
        JButton refresh = button("Refresh");
        refresh.addActionListener(e -> refreshResidentTable(model));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshResidentTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : appointments) {
            if (a.getEmail().equalsIgnoreCase(currentUser.getEmail())) addAppointmentRow(model, a);
        }
    }

    private JPanel managementPanel(boolean canManage) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        DefaultTableModel model = tableModel();
        JTable table = new JTable(model);
        refreshAllAppointments(model);
        JButton refresh = button("Refresh");
        refresh.addActionListener(e -> refreshAllAppointments(model));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(refresh);
        if (canManage) {
            JButton update = button("Update Selected Status");
            update.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) {
                    message("Select an appointment first.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int id = Integer.parseInt(model.getValueAt(row, 0).toString());
                Appointment selected = appointments.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
                if (selected != null) {
                    String[] statuses = {"Pending", "Approved", "Rejected"};
                    String choice = (String) JOptionPane.showInputDialog(this, "Choose new status:",
                            "Update Appointment", JOptionPane.PLAIN_MESSAGE, null, statuses, selected.getStatus());
                    if (choice != null) {
                        selected.setStatus(choice);
                        refreshAllAppointments(model);
                    }
                }
            });
            actions.add(update);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel servicePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        DefaultListModel<String> model = new DefaultListModel<>();
        services.forEach(model::addElement);
        JList<String> list = new JList<>(model);
        JButton add = button("Add Service");
        add.addActionListener(e -> {
            String value = JOptionPane.showInputDialog(this, "Enter new service name:");
            if (value != null && !value.trim().isEmpty()) {
                services.add(value.trim());
                model.addElement(value.trim());
            }
        });
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel announcementPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        DefaultListModel<String> model = new DefaultListModel<>();
        announcements.forEach(model::addElement);
        JList<String> list = new JList<>(model);
        JButton add = button("Publish Announcement");
        add.addActionListener(e -> {
            JTextField title = new JTextField();
            JTextArea body = new JTextArea(4, 25);
            JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
            form.add(new JLabel("Title"));
            form.add(title);
            form.add(new JLabel("Message"));
            form.add(new JScrollPane(body));
            int result = JOptionPane.showConfirmDialog(this, form, "New Announcement",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION && !title.getText().trim().isEmpty()
                    && !body.getText().trim().isEmpty()) {
                String announcement = title.getText().trim() + " — " + body.getText().trim();
                announcements.add(announcement);
                model.addElement(announcement);
            }
        });
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel residentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        String[] columns = {"Resident Name", "Email"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Appointment a : appointments) {
            boolean exists = false;
            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 1).toString().equalsIgnoreCase(a.getEmail())) exists = true;
            }
            if (!exists) model.addRow(new Object[]{a.getResidentName(), a.getEmail()});
        }
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel publicInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        DefaultListModel<String> serviceModel = new DefaultListModel<>();
        services.forEach(serviceModel::addElement);
        DefaultListModel<String> announcementModel = new DefaultListModel<>();
        announcements.forEach(announcementModel::addElement);
        panel.add(listCard("Available Services", new JList<>(serviceModel)));
        panel.add(listCard("Announcements", new JList<>(announcementModel)));
        return panel;
    }

    private JPanel listCard(String title, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createTitledBorder(title));
        card.add(new JScrollPane(content), BorderLayout.CENTER);
        return card;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private void addFormRow(JPanel panel, String label, JComponent field) {
        JLabel text = new JLabel(label);
        text.setFont(new Font("SansSerif", Font.BOLD, 13));
        text.setForeground(navy);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(600, 90));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(text);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(14));
    }

    private DefaultTableModel tableModel() {
        return new DefaultTableModel(new String[]{"ID", "Resident", "Email", "Service", "Date", "Purpose", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void addAppointmentRow(DefaultTableModel model, Appointment a) {
        model.addRow(new Object[]{a.getId(), a.getResidentName(), a.getEmail(), a.getService(),
                a.getDate(), a.getPurpose(), a.getStatus()});
    }

    private void refreshAllAppointments(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : appointments) addAppointmentRow(model, a);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

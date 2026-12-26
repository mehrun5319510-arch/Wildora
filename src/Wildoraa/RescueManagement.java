

package Wildoraa;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class RescueManagement extends JFrame {

    // ANIMAL CLASS
    static class Animal {
        String id, name, species, condition, location;
        String priority, status, rescueDate;

        Animal(String id, String name, String species,
               String condition, String location,
               String priority, String status, String rescueDate) {

            this.id = id;
            this.name = name;
            this.species = species;
            this.condition = condition;
            this.location = location;
            this.priority = priority;
            this.status = status;
            this.rescueDate = rescueDate;
        }
    }

    // SINGLY LINKED LIST
    class SNode {
        Animal data;
        SNode next;

        SNode(Animal data) {
            this.data = data;
        }
    }

    SNode head = null;

    void addSingly(Animal a) {
        SNode n = new SNode(a);

        if (head == null) {
            head = n;
            return;
        }

        SNode t = head;

        while (t.next != null)
            t = t.next;

        t.next = n;
    }

    boolean removeSingly(String id) {
        if (head == null) return false;

        if (head.data.id.equalsIgnoreCase(id)) {
            head = head.next;
            return true;
        }

        SNode t = head;

        while (t.next != null) {
            if (t.next.data.id.equalsIgnoreCase(id)) {
                t.next = t.next.next;
                return true;
            }
            t = t.next;
        }

        return false;
    }

    // DOUBLY LINKED LIST
    class DNode {
        Animal data;
        DNode next, prev;

        DNode(Animal data) {
            this.data = data;
        }
    }

    DNode dHead = null, dTail = null, current = null;

    void addDoubly(Animal a) {
        DNode n = new DNode(a);

        if (dHead == null) {
            dHead = dTail = current = n;
        } else {
            dTail.next = n;
            n.prev = dTail;
            dTail = n;
        }
    }

    void removeDoubly(String id) {
        DNode t = dHead;

        while (t != null) {
            if (t.data.id.equalsIgnoreCase(id)) {

                if (t.prev != null)
                    t.prev.next = t.next;
                else
                    dHead = t.next;

                if (t.next != null)
                    t.next.prev = t.prev;
                else
                    dTail = t.prev;

                if (current == t)
                    current = (t.next != null) ? t.next : t.prev;

                return;
            }

            t = t.next;
        }
    }

    // CIRCULAR LINKED LIST - RESCUE TEAMS
    class TeamNode {
        String team;
        TeamNode next;

        TeamNode(String team) {
            this.team = team;
        }
    }

    TeamNode teamHead = null, teamCurrent = null;

    void createTeams() {
        String[] teams = {
            "Forest Rescue Team",
            "Wildlife Medical Team",
            "Emergency Response Team",
            "Rehabilitation Team"
        };

        for (String name : teams) {
            TeamNode n = new TeamNode(name);

            if (teamHead == null) {
                teamHead = teamCurrent = n;
                n.next = teamHead;
            } else {
                TeamNode t = teamHead;

                while (t.next != teamHead)
                    t = t.next;

                t.next = n;
                n.next = teamHead;
            }
        }
    }

    String assignNextTeam() {
        if (teamCurrent == null)
            return "No team available";

        String assigned = teamCurrent.team;
        teamCurrent = teamCurrent.next;

        return assigned;
    }

    // STACK, QUEUE AND PRIORITY QUEUE
    Stack<Animal> undoStack = new Stack<>();

    Queue<String> requestQueue = new LinkedList<>();

    PriorityQueue<Animal> emergencyQueue =
        new PriorityQueue<>(
            Comparator.comparingInt(
                a -> getPriorityValue(a.priority)
            )
        );

    int getPriorityValue(String p) {
        switch (p.toLowerCase()) {
            case "critical": return 1;
            case "high": return 2;
            case "medium": return 3;
            default: return 4;
        }
    }

    void rebuildPriorityQueue() {
        emergencyQueue.clear();

        SNode t = head;

        while (t != null) {
            if (!t.data.status.equalsIgnoreCase("Released")
                    && !t.data.status.equalsIgnoreCase("Recovered")) {
                emergencyQueue.add(t.data);
            }

            t = t.next;
        }
    }

    // GUI COMPONENTS
    JTextField idField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField speciesField = new JTextField();
    JTextField conditionField = new JTextField();
    JTextField locationField = new JTextField();

    JComboBox<String> priorityBox = new JComboBox<>(
        new String[]{"Critical", "High", "Medium", "Low"}
    );

    JComboBox<String> statusBox = new JComboBox<>(
        new String[]{
            "Pending",
            "Under Treatment",
            "Recovering",
            "Recovered",
            "Released"
        }
    );

    JTable table;
    DefaultTableModel model;

    JLabel totalLabel = new JLabel("0");
    JLabel criticalLabel = new JLabel("0");
    JLabel recoveredLabel = new JLabel("0");
    JLabel pendingLabel = new JLabel("0");

    JLabel teamLabel = new JLabel("No team assigned");

    JTextArea activityArea = new JTextArea();

    Color dark = new Color(15, 35, 29);
    Color green = new Color(28, 93, 65);
    Color light = new Color(238, 244, 239);

    // CONSTRUCTOR
    public RescueManagement() {

        setTitle("WILDORA | Wildlife Rescue & Rehabilitation");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createTeams();
        buildInterface();
        loadRescueRecords();
    }

    // DATABASE CONNECTION - LOAD RECORDS
    void loadRescueRecords() {

        String sql =
            "SELECT rescue_id, animal_name, species, condition_status, " +
            "rescue_location, priority, status, rescue_date " +
            "FROM rescue_records";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null)
                throw new SQLException("Database connection failed!");

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                head = null;
                dHead = null;
                dTail = null;
                current = null;

                undoStack.clear();

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("rescue_date");

                    String date = timestamp == null
                        ? ""
                        : timestamp.toString();

                    Animal a = new Animal(
                        rs.getString("rescue_id"),
                        rs.getString("animal_name"),
                        rs.getString("species"),
                        rs.getString("condition_status"),
                        rs.getString("rescue_location"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        date
                    );

                    addSingly(a);
                    addDoubly(a);
                }
            }

            refreshTable();
            log("Rescue records loaded from database.");

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    // REGISTER RESCUE - INSERT INTO DATABASE
    void addAnimal() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String species = speciesField.getText().trim();
        String condition = conditionField.getText().trim();
        String location = locationField.getText().trim();

        String priority = priorityBox.getSelectedItem().toString();
        String status = statusBox.getSelectedItem().toString();

        if (id.isEmpty() || name.isEmpty() || species.isEmpty()
                || condition.isEmpty() || location.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Please fill all animal information!"
            );
            return;
        }

        if (findLinear(id) != null) {
            JOptionPane.showMessageDialog(
                this, "This Rescue ID already exists!"
            );
            return;
        }

        String sql =
            "INSERT INTO rescue_records " +
            "(rescue_id, animal_name, species, condition_status, " +
            "rescue_location, rescue_date, priority, status) " +
            "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null)
                throw new SQLException("Database connection failed!");

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, species);
                ps.setString(4, condition);
                ps.setString(5, location);
                ps.setString(6, priority);
                ps.setString(7, status);

                ps.executeUpdate();
            }

            loadRescueRecords();

            Animal a = findLinear(id);

            if (a != null)
                undoStack.push(a);

            clearFields();

            log("New rescue registered: " + name);

            JOptionPane.showMessageDialog(
                this,
                "Rescue record saved to database successfully!"
            );

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    // DELETE RESCUE
    void deleteAnimal() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select an animal record first!"
            );
            return;
        }

        String id = model.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this rescue record?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
            "DELETE FROM rescue_records WHERE rescue_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null)
                throw new SQLException("Database connection failed!");

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.executeUpdate();
            }

            removeSingly(id);
            removeDoubly(id);

            rebuildPriorityQueue();
            refreshTable();

            log("Rescue record deleted: " + id);

            JOptionPane.showMessageDialog(
                this, "Rescue record deleted successfully!"
            );

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    // UPDATE STATUS AND PRIORITY
    void updateAnimal() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select an animal first!"
            );
            return;
        }

        String id = model.getValueAt(row, 0).toString();

        Animal a = findLinear(id);

        if (a == null) return;

        String newStatus = statusBox.getSelectedItem().toString();
        String newPriority = priorityBox.getSelectedItem().toString();

        String sql =
            "UPDATE rescue_records SET status = ?, priority = ? " +
            "WHERE rescue_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null)
                throw new SQLException("Database connection failed!");

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, newStatus);
                ps.setString(2, newPriority);
                ps.setString(3, id);

                if (ps.executeUpdate() == 0) {
                    JOptionPane.showMessageDialog(
                        this, "Record not found!"
                    );
                    return;
                }
            }

            a.status = newStatus;
            a.priority = newPriority;

            rebuildPriorityQueue();
            refreshTable();

            log("Status and priority updated for " + a.name);

            JOptionPane.showMessageDialog(
                this, "Record updated successfully!"
            );

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    // UNDO LAST ADD
    void undoLastAdd() {

        if (undoStack.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "No recent addition available to undo!"
            );
            return;
        }

        Animal a = undoStack.peek();

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Undo last added record (" + a.id + ")?",
            "Confirm Undo",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
            "DELETE FROM rescue_records WHERE rescue_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null)
                throw new SQLException("Database connection failed!");

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, a.id);
                ps.executeUpdate();
            }

            undoStack.pop();

            removeSingly(a.id);
            removeDoubly(a.id);

            refreshTable();

            log("Undo performed: " + a.name);

            JOptionPane.showMessageDialog(
                this, "Last added record removed!"
            );

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    // DATABASE ERROR
    void showDatabaseError(SQLException ex) {

        ex.printStackTrace();

        JOptionPane.showMessageDialog(
            this,
            "Database Error: " + ex.getMessage()
            + "\nPlease check XAMPP and rescue_records columns.",
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // CLEAR FIELDS
    void clearFields() {

        idField.setText("");
        nameField.setText("");
        speciesField.setText("");
        conditionField.setText("");
        locationField.setText("");

        priorityBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
    }

    // DASHBOARD
    JPanel buildDashboard() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(light);

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setOpaque(false);

        cards.add(createCard("TOTAL RESCUES", totalLabel, green));
        cards.add(createCard(
            "CRITICAL CASES", criticalLabel,
            new Color(157, 65, 49)
        ));
        cards.add(createCard(
            "RECOVERED", recoveredLabel,
            new Color(45, 111, 86)
        ));
        cards.add(createCard(
            "PENDING", pendingLabel,
            new Color(151, 119, 47)
        ));

        JLabel heading = new JLabel("WILDLIFE RESCUE OVERVIEW");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setForeground(dark);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        top.add(heading, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);

        JPanel info = new JPanel(new BorderLayout(10, 10));
        info.setBackground(Color.WHITE);

        info.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel activityTitle = new JLabel("RESCUE ACTIVITY LOG");
        activityTitle.setFont(new Font("Arial", Font.BOLD, 16));

        activityArea.setEditable(false);
        activityArea.setFont(
            new Font("Monospaced", Font.PLAIN, 13)
        );

        activityArea.setBackground(
            new Color(247, 249, 247)
        );

        info.add(activityTitle, BorderLayout.NORTH);
        info.add(new JScrollPane(activityArea), BorderLayout.CENTER);

        panel.add(info, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JLabel teamHeading = new JLabel("CURRENT RESCUE TEAM");
        teamHeading.setFont(new Font("Arial", Font.BOLD, 14));

        teamLabel.setFont(new Font("Arial", Font.BOLD, 15));
        teamLabel.setForeground(green);

        bottom.add(teamHeading, BorderLayout.NORTH);
        bottom.add(teamLabel, BorderLayout.CENTER);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    JPanel createCard(String heading, JLabel value, Color color) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));

        card.setBackground(color);

        card.setBorder(
            BorderFactory.createEmptyBorder(18, 15, 18, 15)
        );

        JLabel label = new JLabel(heading);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        value.setForeground(Color.WHITE);
        value.setFont(new Font("Arial", Font.BOLD, 30));

        card.add(label);
        card.add(value);

        return card;
    }

    // MAIN INTERFACE WITH BACK TO DASHBOARD
    void buildInterface() {

        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(dark);

        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("WILDORA | RESCUE OPERATIONS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Wildlife Rescue • Emergency Response • Rehabilitation"
        );

        subtitle.setForeground(new Color(190, 211, 196));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);

        heading.add(title);
        heading.add(subtitle);

        JButton backButton = new JButton("BACK TO DASHBOARD");

        backButton.setBackground(new Color(224, 195, 125));
        backButton.setForeground(dark);
        backButton.setFont(new Font("Arial", Font.BOLD, 12));
        backButton.setFocusPainted(false);

        backButton.addActionListener(e -> {
            new Dashboard().setVisible(true);
            this.dispose();
        });

        header.add(heading, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(new Font("Arial", Font.BOLD, 14));

        tabs.addTab("Dashboard", buildDashboard());
        tabs.addTab("Rescue Operations", createRescuePanel());
        tabs.addTab("Data Structure Monitor", createMonitorPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // RESCUE PANEL
    JPanel createRescuePanel() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setBackground(light);

        main.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JPanel form = new JPanel(new BorderLayout(10, 12));
        form.setBackground(Color.WHITE);

        form.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(
                        new Color(205, 218, 209)
                    ),
                    "ANIMAL RESCUE INFORMATION"
                ),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
            )
        );

        JPanel fields = new JPanel(new GridLayout(3, 3, 14, 12));
        fields.setOpaque(false);

        fields.add(makeField("Rescue ID", idField));
        fields.add(makeField("Animal Name", nameField));
        fields.add(makeField("Species", speciesField));
        fields.add(makeField("Condition State", conditionField));
        fields.add(makeField("Rescue Location", locationField));
        fields.add(makeField("Priority Level", priorityBox));
        fields.add(makeField("Current Status", statusBox));

        fields.add(new JPanel());
        fields.add(new JPanel());

        for (Component c : fields.getComponents()) {
            if (c instanceof JPanel)
                ((JPanel)c).setOpaque(false);
        }

        form.add(fields, BorderLayout.CENTER);

        JPanel formButtons = new JPanel(new GridLayout(1, 4, 10, 0));
        formButtons.setOpaque(false);

        JButton addBtn = createButton("REGISTER RESCUE");
        JButton deleteBtn = createButton("DELETE RECORD");
        JButton updateBtn = createButton("UPDATE STATUS");
        JButton undoBtn = createButton("UNDO LAST ADD");

        formButtons.add(addBtn);
        formButtons.add(deleteBtn);
        formButtons.add(updateBtn);
        formButtons.add(undoBtn);

        form.add(formButtons, BorderLayout.SOUTH);

        main.add(form, BorderLayout.NORTH);

        String[] columns = {
            "Rescue ID",
            "Animal",
            "Species",
            "Condition",
            "Location",
            "Priority",
            "Status",
            "Rescue Date & Time"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(29);
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setGridColor(new Color(215, 224, 217));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(green);
        table.getTableHeader().setForeground(Color.WHITE);

        table.setFillsViewportHeight(true);

        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(3, 3, 10, 10));
        actions.setBackground(light);

        JButton searchBtn = createButton("LINEAR SEARCH");
        JButton binaryBtn = createButton("BINARY SEARCH");
        JButton sortBtn = createButton("SORT BY PRIORITY");

        JButton previousBtn = createButton("PREVIOUS ANIMAL");
        JButton nextBtn = createButton("NEXT ANIMAL");

        JButton requestBtn = createButton("NEW RESCUE REQUEST");
        JButton processBtn = createButton("PROCESS NEXT REQUEST");
        JButton emergencyBtn = createButton("NEXT EMERGENCY");

        JButton compareBtn = createButton("SEARCH PERFORMANCE LAB");

        JButton[] buttons = {
            searchBtn, binaryBtn, sortBtn,
            previousBtn, nextBtn, requestBtn,
            processBtn, emergencyBtn, compareBtn
        };

        for (JButton b : buttons)
            actions.add(b);

        main.add(actions, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addAnimal());
        deleteBtn.addActionListener(e -> deleteAnimal());
        updateBtn.addActionListener(e -> updateAnimal());
        undoBtn.addActionListener(e -> undoLastAdd());

        searchBtn.addActionListener(e -> linearSearch());
        binaryBtn.addActionListener(e -> binarySearch());
        sortBtn.addActionListener(e -> sortAnimals());

        previousBtn.addActionListener(
            e -> navigateAnimal(false)
        );

        nextBtn.addActionListener(
            e -> navigateAnimal(true)
        );

        requestBtn.addActionListener(e -> addRequest());
        processBtn.addActionListener(e -> processRequest());
        emergencyBtn.addActionListener(e -> processEmergency());

        compareBtn.addActionListener(
            e -> searchPerformanceLab()
        );

        return main;
    }

    // FORM FIELD
    JPanel makeField(String label, JComponent field) {

        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        l.setForeground(dark);

        field.setPreferredSize(new Dimension(150, 32));
        field.setFont(new Font("Arial", Font.PLAIN, 13));

        wrapper.add(l, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);

        return wrapper;
    }

    // BUTTON DESIGN
    JButton createButton(String text) {

        JButton b = new JButton(text);

        b.setBackground(green);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 11));

        return b;
    }

    // LINEAR SEARCH
    Animal findLinear(String id) {

        SNode t = head;

        while (t != null) {

            if (t.data.id.equalsIgnoreCase(id))
                return t.data;

            t = t.next;
        }

        return null;
    }

    // ARRAY
    Animal[] createAnimalArray() {

        ArrayList<Animal> list = new ArrayList<>();

        SNode t = head;

        while (t != null) {
            list.add(t.data);
            t = t.next;
        }

        return list.toArray(new Animal[0]);
    }

    Animal[] getSortedAnimalArray() {

        Animal[] a = createAnimalArray();

        Arrays.sort(
            a,
            Comparator.comparing(
                x -> x.id,
                String.CASE_INSENSITIVE_ORDER
            )
        );

        return a;
    }

    // LINEAR SEARCH INTERFACE
    void linearSearch() {

        String[] choices = {
            "Animal ID",
            "Animal Name",
            "Species",
            "Condition",
            "Rescue Location"
        };

        JComboBox<String> fieldChoice =
            new JComboBox<>(choices);

        JTextField valueField = new JTextField(15);

        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));

        p.add(new JLabel("Search By:"));
        p.add(fieldChoice);

        p.add(new JLabel("Enter Value:"));
        p.add(valueField);

        if (JOptionPane.showConfirmDialog(
            this, p, "SMART ANIMAL FINDER",
            JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION)
            return;

        String value = valueField.getText().trim();

        if (value.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter a search value."
            );
            return;
        }

        String field = fieldChoice.getSelectedItem().toString();

        StringBuilder out = new StringBuilder();

        int visited = 0;
        int matches = 0;

        SNode t = head;

        while (t != null) {

            visited++;

            Animal a = t.data;
            String candidate;

            switch (field) {
                case "Animal ID":
                    candidate = a.id;
                    break;

                case "Animal Name":
                    candidate = a.name;
                    break;

                case "Species":
                    candidate = a.species;
                    break;

                case "Condition":
                    candidate = a.condition;
                    break;

                default:
                    candidate = a.location;
            }

            if (candidate.toLowerCase().contains(
                value.toLowerCase()
            )) {

                out.append("ID: ").append(a.id)
                    .append(" | ").append(a.name)
                    .append(" | ").append(a.species)
                    .append(" | ").append(a.condition)
                    .append(" | ").append(a.location)
                    .append(" | ").append(a.priority)
                    .append(" | ").append(a.status)
                    .append("\n\n");

                matches++;
            }

            t = t.next;
        }

        if (matches == 0)
            out.append("No matching records found.\n");

        out.append("\nNodes visited: ").append(visited);
        out.append("\nMatches: ").append(matches);

        JTextArea area = new JTextArea(out.toString(), 18, 60);
        area.setEditable(false);

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "LINEAR SEARCH RESULTS",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // BINARY SEARCH
    void binarySearch() {

        String id = JOptionPane.showInputDialog(
            this, "Enter Rescue ID for Binary Search:"
        );

        if (id == null || id.trim().isEmpty())
            return;

        Animal[] a = getSortedAnimalArray();

        int low = 0;
        int high = a.length - 1;
        int comparisons = 0;
        int found = -1;

        StringBuilder trace =
            new StringBuilder("BINARY SEARCH (SORTED ARRAY)\n");

        while (low <= high) {

            int mid = low + (high - low) / 2;

            comparisons++;

            int result =
                a[mid].id.compareToIgnoreCase(id.trim());

            trace.append("Check ").append(a[mid].id).append("\n");

            if (result == 0) {
                found = mid;
                break;
            }

            if (result < 0)
                low = mid + 1;
            else
                high = mid - 1;
        }

        trace.append("\nComparisons: ").append(comparisons);

        if (found >= 0) {
            trace.append("\nFound: ")
                .append(a[found].name)
                .append(" (")
                .append(a[found].species)
                .append(")");
        } else {
            trace.append("\nRescue ID not found.");
        }

        JTextArea area = new JTextArea(trace.toString(), 16, 55);
        area.setEditable(false);

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "BINARY SEARCH",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // SEARCH PERFORMANCE LAB
    void searchPerformanceLab() {

        String id = JOptionPane.showInputDialog(
            this, "Enter Rescue ID to compare searches:"
        );

        if (id == null || id.trim().isEmpty())
            return;

        int linear = 0;
        int binary = 0;

        Animal foundLinear = null;
        Animal foundBinary = null;

        SNode t = head;

        while (t != null) {

            linear++;

            if (t.data.id.equalsIgnoreCase(id.trim())) {
                foundLinear = t.data;
                break;
            }

            t = t.next;
        }

        Animal[] a = getSortedAnimalArray();

        int low = 0;
        int high = a.length - 1;

        while (low <= high) {

            int mid = (low + high) / 2;

            binary++;

            int cmp =
                a[mid].id.compareToIgnoreCase(id.trim());

            if (cmp == 0) {
                foundBinary = a[mid];
                break;
            }

            if (cmp < 0)
                low = mid + 1;
            else
                high = mid - 1;
        }

        String report =
            "SEARCH PERFORMANCE LAB\n\n" +
            "Records: " + a.length +
            "\nLinear comparisons: " + linear +
            " (" + (foundLinear == null ? "Not Found" : "Found") + ")" +
            "\nBinary comparisons: " + binary +
            " (" + (foundBinary == null ? "Not Found" : "Found") + ")" +
            "\n\nBinary search uses a sorted array snapshot.";

        JTextArea area = new JTextArea(report, 15, 50);
        area.setEditable(false);

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "SEARCH COMPARISON",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // SORT BY PRIORITY
    void sortAnimals() {

        ArrayList<Animal> list = new ArrayList<>();

        SNode t = head;

        while (t != null) {
            list.add(t.data);
            t = t.next;
        }

        list.sort(
            Comparator.comparingInt(
                a -> getPriorityValue(a.priority)
            )
        );

        head = null;
        dHead = null;
        dTail = null;
        current = null;

        for (Animal a : list) {
            addSingly(a);
            addDoubly(a);
        }

        refreshTable();

        log("Animals sorted by emergency priority.");

        JOptionPane.showMessageDialog(
            this,
            "Critical and high-priority animals are now shown first."
        );
    }

    // DOUBLY LINKED LIST NAVIGATION
    void navigateAnimal(boolean forward) {

        if (current == null) {
            JOptionPane.showMessageDialog(
                this, "No animal record available!"
            );
            return;
        }

        if (forward) {

            if (current.next != null)
                current = current.next;
            else {
                JOptionPane.showMessageDialog(
                    this, "This is the last animal!"
                );
                return;
            }

        } else {

            if (current.prev != null)
                current = current.prev;
            else {
                JOptionPane.showMessageDialog(
                    this, "This is the first animal!"
                );
                return;
            }
        }

        Animal a = current.data;

        JOptionPane.showMessageDialog(
            this,
            "ANIMAL DETAILS\n\n" +
            "ID: " + a.id +
            "\nName: " + a.name +
            "\nSpecies: " + a.species +
            "\nCondition: " + a.condition +
            "\nLocation: " + a.location +
            "\nPriority: " + a.priority +
            "\nStatus: " + a.status +
            "\nRescue Date: " + a.rescueDate
        );
    }

    // NORMAL QUEUE
    void addRequest() {

        String request = JOptionPane.showInputDialog(
            this, "Enter new rescue request / location:"
        );

        if (request == null || request.trim().isEmpty())
            return;

        requestQueue.add(request.trim());

        log("New rescue request added to Queue.");

        JOptionPane.showMessageDialog(
            this,
            "Request added!\nWaiting Requests: " +
            requestQueue.size()
        );
    }

    void processRequest() {

        if (requestQueue.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "No pending rescue requests!"
            );
            return;
        }

        String request = requestQueue.poll();

        String team = assignNextTeam();

        teamLabel.setText(team);

        log("Request processed: " + request);
        log("Assigned team: " + team);

        JOptionPane.showMessageDialog(
            this,
            "REQUEST PROCESSED\n\nRequest: " + request +
            "\nAssigned Team: " + team +
            "\nRemaining: " + requestQueue.size()
        );
    }

    // PRIORITY QUEUE
    void processEmergency() {

        rebuildPriorityQueue();

        if (emergencyQueue.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "No active emergency cases!"
            );
            return;
        }

        Animal a = emergencyQueue.poll();

        String team = assignNextTeam();

        teamLabel.setText(team);

        log("Emergency team assigned to: " + a.name);

        JOptionPane.showMessageDialog(
            this,
            "EMERGENCY RESPONSE\n\n" +
            "Animal: " + a.name +
            "\nSpecies: " + a.species +
            "\nPriority: " + a.priority +
            "\nLocation: " + a.location +
            "\nAssigned Team: " + team
        );
    }

    // DATA STRUCTURE MONITOR
    JPanel createMonitorPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBackground(light);

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("DATA STRUCTURE MONITOR");

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(dark);

        JTextArea monitor = new JTextArea();

        monitor.setEditable(false);

        monitor.setFont(
            new Font("Monospaced", Font.PLAIN, 15)
        );

        JButton refresh = createButton(
            "REFRESH DATA STRUCTURES"
        );

        refresh.addActionListener(
            e -> monitor.setText(getStructureReport())
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(monitor), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        monitor.setText(getStructureReport());

        return panel;
    }

    // STRUCTURE REPORT
    String getStructureReport() {

        StringBuilder r = new StringBuilder(
            "========== WILDORA DATA STRUCTURES ==========\n\n"
        );

        int count = 0;

        SNode t = head;

        r.append("SINGLY LINKED LIST\n");

        while (t != null) {

            r.append(" -> ")
                .append(t.data.id)
                .append(" | ")
                .append(t.data.name)
                .append("\n");

            t = t.next;
            count++;
        }

        r.append("Total nodes: ").append(count);

        r.append("\n\nDOUBLY LINKED LIST\n");

        int dc = 0;

        DNode d = dHead;

        while (d != null) {

            r.append(" <-> ").append(d.data.name);

            d = d.next;
            dc++;
        }

        r.append("\nTotal doubly nodes: ").append(dc);

        r.append("\n\nCIRCULAR LINKED LIST - TEAMS\n");

        if (teamHead != null) {

            TeamNode x = teamHead;

            do {
                r.append(" -> ").append(x.team).append("\n");
                x = x.next;
            } while (x != teamHead);

            r.append(" -> Back to first team");
        }

        r.append("\n\nSTACK - UNDO ITEMS: ")
            .append(undoStack.size());

        r.append("\nQUEUE - WAITING REQUESTS: ")
            .append(requestQueue.size());

        r.append("\nPRIORITY QUEUE - ACTIVE CASES: ")
            .append(emergencyQueue.size());

        Animal[] arr = createAnimalArray();

        r.append("\n\nARRAY SNAPSHOT");

        for (int i = 0; i < arr.length; i++) {

            r.append("\nIndex ")
                .append(i)
                .append(": ")
                .append(arr[i].name)
                .append(" [")
                .append(arr[i].id)
                .append("]");
        }

        r.append("\n\nTRAVERSAL COMPLETED: ")
            .append(arr.length)
            .append(" records visited.");

        return r.toString();
    }

    // REFRESH TABLE
    void refreshTable() {

        if (model == null) return;

        model.setRowCount(0);

        int total = 0;
        int critical = 0;
        int recovered = 0;
        int pending = 0;

        SNode t = head;

        while (t != null) {

            Animal a = t.data;

            model.addRow(new Object[]{
                a.id,
                a.name,
                a.species,
                a.condition,
                a.location,
                a.priority,
                a.status,
                a.rescueDate
            });

            total++;

            if (a.priority.equalsIgnoreCase("Critical"))
                critical++;

            if (a.status.equalsIgnoreCase("Recovered")
                    || a.status.equalsIgnoreCase("Released"))
                recovered++;

            if (a.status.equalsIgnoreCase("Pending"))
                pending++;

            t = t.next;
        }

        totalLabel.setText(String.valueOf(total));
        criticalLabel.setText(String.valueOf(critical));
        recoveredLabel.setText(String.valueOf(recovered));
        pendingLabel.setText(String.valueOf(pending));

        rebuildPriorityQueue();
    }

    // ACTIVITY LOG
    void log(String message) {
        activityArea.append("• " + message + "\n");
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                RescueManagement window = new RescueManagement();
                window.setVisible(true);
            }
        });
    }
}

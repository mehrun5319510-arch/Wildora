
package Wildoraa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.*;

public class WildlifeReleaseMonitoring extends JFrame {

    private final Color DARK = new Color(10, 35, 27);
    private final Color GREEN = new Color(22, 69, 51);
    private final Color CARD = new Color(34, 83, 62);
    private final Color GOLD = new Color(224, 192, 112);
    private final Color CREAM = new Color(247, 246, 235);
    private final Color WHITE = Color.WHITE;
    private final Color MUTED = new Color(103, 116, 105);
    private final Color RED = new Color(153, 63, 53);

    private final String[] habitats = {
        "Forest", "Grassland", "Wetland",
        "Mountain", "Desert", "Riverbank"
    };

    private ArrayList<String[]> missions = new ArrayList<>();
    private LinkedList<String[]> observations = new LinkedList<>();
    private Queue<String[]> followUps = new LinkedList<>();
    private Stack<Snapshot> undoStack = new Stack<>();

    private TeamNode teamHead, currentTeam;
    private int teamCount = 0;

    private ReleaseNode releaseHead;
    private ObservationNode observationHead, observationTail;

    private int releaseTrailCount = 0;
    private int observationChainCount = 0;

    private DefaultTableModel missionModel, observationModel;
    private JTable missionTable, observationTable;

    private JLabel totalValue, scheduledValue, monitoringValue;
    private JLabel completedValue, alertValue, queueValue;
    private JLabel progressValue, teamValue, statusLabel;

    private JProgressBar progressBar;
    private JTextArea alertArea, activityArea;
    private JTextField quickSearchField;
    private JScrollPane mainScroll;

    private StringBuilder eventLog = new StringBuilder(
        "Demo records loaded. Sample data is for testing; you can add and delete records.\n"
    );

    private static class TeamNode {
        String name;
        TeamNode next;

        TeamNode(String name) {
            this.name = name;
        }
    }

    private static class ReleaseNode {
        String animalId, animalName, state;
        ReleaseNode next;

        ReleaseNode(String id, String name, String state) {
            this.animalId = id;
            this.animalName = name;
            this.state = state;
        }
    }

    private static class ObservationNode {
        String animalId, date, activity;
        ObservationNode previous, next;

        ObservationNode(String id, String date, String activity) {
            this.animalId = id;
            this.date = date;
            this.activity = activity;
        }
    }

    private static class Snapshot {
        ArrayList<String[]> missions = new ArrayList<>();
        LinkedList<String[]> observations = new LinkedList<>();
        Queue<String[]> followUps = new LinkedList<>();

        Snapshot(ArrayList<String[]> m,
                 LinkedList<String[]> o,
                 Queue<String[]> q) {

            for (String[] a : m) missions.add(a.clone());
            for (String[] a : o) observations.add(a.clone());
            for (String[] a : q) followUps.add(a.clone());
        }
    }

    public WildlifeReleaseMonitoring() {

        setTitle("WILDORA | Wildlife Release & Monitoring Command Center");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1450, 900);
        setMinimumSize(new Dimension(1050, 720));
        setLocationRelativeTo(null);

        addDefaultTeams();
        addDemoData();
        buildUI();
        refreshAll();

        setVisible(true);
    }

    private void addDefaultTeams() {
        addTeam("Ranger Ayesha");
        addTeam("Ranger Hamza");
        addTeam("Dr. Sara");
        addTeam("Field Unit North");
    }

    private void addTeam(String name) {
        TeamNode n = new TeamNode(name);

        if (teamHead == null) {
            teamHead = n;
            n.next = n;
            currentTeam = n;
        } else {
            TeamNode tail = teamHead;

            while (tail.next != teamHead) {
                tail = tail.next;
            }

            tail.next = n;
            n.next = teamHead;
        }

        teamCount++;
    }

    private String nextTeam() {
        String name = currentTeam.name;
        currentTeam = currentTeam.next;
        return name;
    }

    private void addDemoData() {

        missions.add(new String[]{
            "WR-101", "Luna", "Spotted Deer", "Forest",
            LocalDate.now().minusDays(8).toString(),
            "Monitoring", "Stable", "Margalla Forest Zone",
            "Ready", "Ranger Ayesha"
        });

        missions.add(new String[]{
            "WR-102", "Bara", "Asian Black Bear", "Mountain",
            LocalDate.now().minusDays(5).toString(),
            "Scheduled", "Needs Review", "Northern Mountain Sector",
            "Needs Review", "Ranger Hamza"
        });

        missions.add(new String[]{
            "WR-103", "Zoya", "Golden Jackal", "Grassland",
            LocalDate.now().minusDays(12).toString(),
            "Completed", "Healthy", "Grassland Sector 2",
            "Ready", "Dr. Sara"
        });

        missions.add(new String[]{
            "WR-104", "Noor", "Indian Pangolin", "Forest",
            LocalDate.now().minusDays(2).toString(),
            "Monitoring", "Healthy", "Forest Buffer Zone",
            "Ready", "Field Unit North"
        });

        observations.add(new String[]{
            "WR-101",
            LocalDate.now().minusDays(2).toString(),
            "Margalla Forest Zone",
            "Exploring Habitat",
            "Stable",
            "Moving normally; keeping distance from road."
        });

        observations.add(new String[]{
            "WR-104",
            LocalDate.now().toString(),
            "Forest Buffer Zone",
            "Feeding",
            "Healthy",
            "Observed natural feeding behaviour."
        });

        followUps.add(new String[]{
            "WR-101", "Luna", "Routine health check"
        });
    }

    private void buildUI() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CREAM);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(CREAM);

        main.add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(CREAM);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(18, 22, 28, 22));

        addFullWidth(content, buildWelcome());
        content.add(Box.createVerticalStrut(16));

        addFullWidth(content, buildStats());
        content.add(Box.createVerticalStrut(16));

        addFullWidth(content, buildQuickActions());
        content.add(Box.createVerticalStrut(16));

        addFullWidth(content, buildMissionSection());
        content.add(Box.createVerticalStrut(16));

        addFullWidth(content, buildMonitoringSection());
        content.add(Box.createVerticalStrut(16));

        addFullWidth(content, buildInsightsSection());
        content.add(Box.createVerticalStrut(16));

        addFullWidth(content, buildDataStructureSection());

        mainScroll = new JScrollPane(content);
        mainScroll.setBorder(null);
        mainScroll.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        mainScroll.setVerticalScrollBarPolicy(
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        mainScroll.getVerticalScrollBar().setUnitIncrement(18);

        main.add(mainScroll, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void addFullWidth(JPanel parent, JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        Dimension preferred = component.getPreferredSize();

        component.setMaximumSize(
            new Dimension(Integer.MAX_VALUE,
                Math.max(1, preferred.height))
        );

        parent.add(component);
    }

    private JScrollPane buildSidebar() {

        JPanel side = new JPanel();
        side.setBackground(DARK);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(25, 15, 18, 15));
        side.setPreferredSize(new Dimension(225, 650));

        JLabel logo = new JLabel("W I L D O R A");
        logo.setForeground(GOLD);
        logo.setFont(new Font("Serif", Font.BOLD, 24));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("WILDLIFE REHABILITATION");
        sub.setForeground(WHITE);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        side.add(logo);
        side.add(Box.createVerticalStrut(7));
        side.add(sub);
        side.add(Box.createVerticalStrut(34));

        String[] nav = {
            "Dashboard",
            "Release Missions",
            "Field Monitoring",
            "Analytics & Reports"
        };

        for (String s : nav) {

            JButton b = sideButton(s);

            b.addActionListener(e -> {

                if (s.equals("Release Missions")) {
                    scrollTo(missionTable);
                } else if (s.equals("Field Monitoring")) {
                    scrollTo(observationTable);
                } else if (s.equals("Analytics & Reports")) {
                    scrollTo(activityArea);
                } else {
                    mainScroll.getVerticalScrollBar().setValue(0);
                }
            });

            side.add(b);
            side.add(Box.createVerticalStrut(10));
        }

        JButton undo = sideButton("Undo Last Action");
        undo.addActionListener(e -> undoAction());

        side.add(Box.createVerticalStrut(18));
        side.add(undo);
        side.add(Box.createVerticalStrut(10));

        JButton export = sideButton("Export Full Report");
        export.addActionListener(e -> exportReport());
        side.add(export);
        side.add(Box.createVerticalStrut(10));

        JButton close = sideButton("Close Module");
        close.addActionListener(e -> dispose());
        side.add(close);

        statusLabel = new JLabel("● SYSTEM READY");
        statusLabel.setForeground(GOLD);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        side.add(Box.createVerticalStrut(25));
        side.add(statusLabel);

        JScrollPane sidebarScroll = new JScrollPane(side);
        sidebarScroll.setPreferredSize(new Dimension(245, 0));

        sidebarScroll.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        sidebarScroll.setVerticalScrollBarPolicy(
            ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS
        );

        sidebarScroll.getVerticalScrollBar().setUnitIncrement(18);
        sidebarScroll.setBorder(null);
        sidebarScroll.getViewport().setBackground(DARK);
        sidebarScroll.getVerticalScrollBar().setBackground(DARK);

        return sidebarScroll;
    }

    // UPDATED HEADER: BACK TO DASHBOARD BUTTON ADDED
    private JPanel buildHeader() {

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(WHITE);
        p.setBorder(new EmptyBorder(17, 25, 17, 25));

        JLabel title = new JLabel("Wildlife Release Monitoring");
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setForeground(DARK);

        JLabel caption = new JLabel(
            "POST-RELEASE COMMAND CENTER  /  HABITAT • HEALTH • FIELD INTELLIGENCE"
        );

        caption.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        caption.setForeground(MUTED);

        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 4));
        labels.setOpaque(false);
        labels.add(title);
        labels.add(caption);

        JButton back = new JButton("BACK TO DASHBOARD");
        back.setBackground(GREEN);
        back.setForeground(WHITE);
        back.setFont(new Font("Segoe UI", Font.BOLD, 11));
        back.setFocusPainted(false);
        back.setBorderPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));

        back.addActionListener(e -> {
            new Dashboard().setVisible(true);
            this.dispose();
        });

        JLabel date = new JLabel("TODAY  " + LocalDate.now());
        date.setForeground(GREEN);
        date.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel right = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 5)
        );

        right.setOpaque(false);
        right.add(date);
        right.add(back);

        p.add(labels, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);

        return p;
    }

    private JPanel buildWelcome() {

        JPanel p = new JPanel(new BorderLayout(15, 8));
        p.setBackground(GREEN);
        p.setBorder(new EmptyBorder(20, 23, 20, 23));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel h = new JLabel(
            "Every release is the beginning of a new journey."
        );

        h.setForeground(GOLD);
        h.setFont(new Font("Serif", Font.BOLD, 21));

        JLabel d = new JLabel(
            "Track release missions, field observations, health follow-ups and wildlife adaptation in one workspace."
        );

        d.setForeground(WHITE);
        d.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        text.add(h);
        text.add(Box.createVerticalStrut(8));
        text.add(d);

        p.add(text, BorderLayout.CENTER);

        JLabel tag = new JLabel("WILDORA  |  FIELD OPERATIONS");
        tag.setForeground(GOLD);
        tag.setFont(new Font("Segoe UI", Font.BOLD, 10));

        p.add(tag, BorderLayout.EAST);

        return p;
    }

    private JPanel buildStats() {

        JPanel p = new JPanel(new GridLayout(1, 5, 12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalValue = new JLabel("0");
        scheduledValue = new JLabel("0");
        monitoringValue = new JLabel("0");
        completedValue = new JLabel("0");
        alertValue = new JLabel("0");

        p.add(statCard("TOTAL MISSIONS", totalValue, "All registered release cases"));
        p.add(statCard("SCHEDULED", scheduledValue, "Awaiting release approval"));
        p.add(statCard("IN MONITORING", monitoringValue, "Currently in the field"));
        p.add(statCard("COMPLETED", completedValue, "Monitoring closed"));
        p.add(statCard("HEALTH ALERTS", alertValue, "Require staff attention"));

        return p;
    }

    private JPanel statCard(String heading, JLabel value, String detail) {

        JPanel p = new JPanel();
        p.setBackground(DARK);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(13, 15, 12, 12));

        JLabel h = new JLabel(heading);
        h.setForeground(WHITE);
        h.setFont(new Font("Segoe UI", Font.BOLD, 10));

        value.setForeground(GOLD);
        value.setFont(new Font("Serif", Font.BOLD, 30));

        JLabel d = new JLabel(detail);
        d.setForeground(new Color(220, 225, 215));
        d.setFont(new Font("Segoe UI", Font.PLAIN, 9));

        p.add(h);
        p.add(Box.createVerticalStrut(7));
        p.add(value);
        p.add(d);

        return p;
    }

    private JPanel buildQuickActions() {

        JPanel outer = sectionPanel("FIELD OPERATIONS / QUICK ACTIONS");

        JPanel row = new JPanel(new GridLayout(2, 3, 9, 8));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        addAction(row, "+ New Release Mission", GOLD, DARK, e -> createMission());
        addAction(row, "Approve Selected Release", GREEN, WHITE, e -> approveRelease());
        addAction(row, "+ Record Observation", CARD, WHITE, e -> addObservation());
        addAction(row, "Add Health Follow-up", DARK, WHITE, e -> addFollowUp());
        addAction(row, "Process Next in Queue", RED, WHITE, e -> processFollowUp());
        addAction(row, "Complete Monitoring", GREEN, WHITE, e -> completeMonitoring());

        outer.add(row, BorderLayout.CENTER);

        return outer;
    }

    private JPanel buildMissionSection() {

        JPanel outer = sectionPanel("01  RELEASE MISSION REGISTER");

        JPanel tools = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        tools.setOpaque(false);

        quickSearchField = new JTextField(15);
        quickSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        tools.add(new JLabel("Animal ID / Name:"));
        tools.add(quickSearchField);

        addAction(tools, "Linear Search", DARK, WHITE, e -> searchMission(false));
        addAction(tools, "Binary Search by ID", CARD, WHITE, e -> searchMission(true));
        addAction(tools, "Sort by Animal ID", GREEN, WHITE, e -> sortMissions());
        addAction(tools, "Delete Selected", RED, WHITE, e -> deleteMission());

        outer.add(tools, BorderLayout.NORTH);

        String[] cols = {
            "Animal ID", "Name", "Species", "Habitat",
            "Release Date", "Mission Status", "Health",
            "Release Zone", "Readiness", "Assigned Team"
        };

        missionModel = model(cols);
        missionTable = new JTable(missionModel);
        styleTable(missionTable);

        JScrollPane sp = new JScrollPane(missionTable);
        sp.setPreferredSize(new Dimension(900, 190));

        outer.add(sp, BorderLayout.CENTER);

        JLabel note = new JLabel(
            "Select a row before approving or deleting. Demo records are provided; add your own missions anytime."
        );

        note.setForeground(MUTED);
        note.setFont(new Font("Segoe UI", Font.ITALIC, 10));

        outer.add(note, BorderLayout.SOUTH);

        return outer;
    }

    private JPanel buildMonitoringSection() {

        JPanel outer = sectionPanel(
            "02  FIELD OBSERVATIONS & HEALTH FOLLOW-UPS"
        );

        String[] cols = {
            "Animal ID", "Date", "Location",
            "Activity", "Health Condition", "Field Remarks"
        };

        observationModel = model(cols);
        observationTable = new JTable(observationModel);
        styleTable(observationTable);

        JScrollPane sp = new JScrollPane(observationTable);
        sp.setPreferredSize(new Dimension(900, 165));

        outer.add(sp, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 7)
        );

        buttons.setOpaque(false);

        addAction(buttons, "View Animal Journey", DARK, WHITE, e -> showJourney());
        addAction(buttons, "Refresh Records", GREEN, WHITE, e -> refreshAll());
        addAction(buttons, "Export CSV", GOLD, DARK, e -> exportReport());

        outer.add(buttons, BorderLayout.SOUTH);

        return outer;
    }

    private JPanel buildInsightsSection() {

        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel left = sectionPanel("03  HEALTH ALERT CENTER");

        alertArea = new JTextArea(5, 30);
        configureArea(alertArea);

        left.add(new JScrollPane(alertArea), BorderLayout.CENTER);

        JPanel right = sectionPanel("04  MONITORING PROGRESS");

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        progressValue = new JLabel("0% complete");
        progressValue.setFont(new Font("Serif", Font.BOLD, 23));
        progressValue.setForeground(GREEN);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(GREEN);
        progressBar.setPreferredSize(new Dimension(300, 23));

        queueValue = new JLabel("Pending follow-ups: 0");
        queueValue.setFont(new Font("Segoe UI", Font.BOLD, 12));
        queueValue.setForeground(DARK);

        teamValue = new JLabel("Next field team: —");
        teamValue.setFont(new Font("Segoe UI", Font.BOLD, 12));
        teamValue.setForeground(DARK);

        body.add(progressValue);
        body.add(Box.createVerticalStrut(9));
        body.add(progressBar);
        body.add(Box.createVerticalStrut(12));
        body.add(queueValue);
        body.add(Box.createVerticalStrut(7));
        body.add(teamValue);

        right.add(body, BorderLayout.CENTER);

        row.add(left);
        row.add(right);

        return row;
    }

    private JPanel buildDataStructureSection() {

        JPanel outer = sectionPanel(
            "05  WILDORA DATA STRUCTURE ACTIVITY / SYSTEM LOG"
        );

        activityArea = new JTextArea(6, 50);
        configureArea(activityArea);

        outer.add(new JScrollPane(activityArea), BorderLayout.CENTER);

        JLabel foot = new JLabel(
            "Array • ArrayList • Singly Linked List • Doubly Linked List • Circular Linked List • Stack • Queue • Traversal • Linear Search • Binary Search • Sorting"
        );

        foot.setForeground(GREEN);
        foot.setFont(new Font("Segoe UI", Font.BOLD, 10));

        outer.add(foot, BorderLayout.SOUTH);

        return outer;
    }

    private JPanel sectionPanel(String title) {

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(WHITE);

        p.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(224, 225, 214)
                ),
                new EmptyBorder(12, 14, 12, 14)
            )
        );

        JLabel h = new JLabel(title);
        h.setForeground(GREEN);
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));

        p.add(h, BorderLayout.NORTH);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        return p;
    }

    private DefaultTableModel model(String[] cols) {

        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private void configureArea(JTextArea a) {
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(new Font("Consolas", Font.PLAIN, 11));
        a.setForeground(DARK);
        a.setBackground(new Color(250, 250, 245));
        a.setBorder(new EmptyBorder(8, 9, 8, 9));
    }

    private JButton sideButton(String text) {

        JButton b = new JButton(text);

        b.setMaximumSize(new Dimension(195, 42));
        b.setPreferredSize(new Dimension(195, 42));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setBackground(GREEN);
        b.setForeground(WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return b;
    }

    private void addAction(
        JPanel p,
        String text,
        Color bg,
        Color fg,
        java.awt.event.ActionListener action
    ) {

        JButton b = new JButton(text);

        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 10));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        b.setPreferredSize(
            new Dimension(Math.max(125, text.length() * 8 + 25), 35)
        );

        b.addActionListener(action);
        p.add(b);
    }

    private void styleTable(JTable t) {

        t.setRowHeight(31);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.setForeground(DARK);
        t.setSelectionBackground(new Color(210, 225, 208));
        t.setSelectionForeground(DARK);
        t.setGridColor(new Color(225, 226, 217));
        t.setShowVerticalLines(false);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader h = t.getTableHeader();

        h.setBackground(DARK);
        h.setForeground(WHITE);
        h.setFont(new Font("Segoe UI", Font.BOLD, 11));
        h.setPreferredSize(new Dimension(100, 36));
    }

    private void scrollTo(Component component) {

        Point p = SwingUtilities.convertPoint(
            component.getParent(),
            component.getLocation(),
            mainScroll.getViewport().getView()
        );

        mainScroll.getViewport().setViewPosition(
            new Point(0, Math.max(0, p.y - 25))
        );
    }

    private void createMission() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField species = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField location = new JTextField();
        JTextField health = new JTextField("Stable");

        JComboBox<String> habitat = new JComboBox<>(habitats);

        JComboBox<String> ready = new JComboBox<>(
            new String[]{"Ready", "Needs Review", "Not Ready"}
        );

        Object[] f = {
            "Animal ID:", id,
            "Animal Name:", name,
            "Species:", species,
            "Release Date (YYYY-MM-DD):", date,
            "Release Zone:", location,
            "Health Assessment:", health,
            "Suitable Habitat:", habitat,
            "Readiness:", ready
        };

        if (JOptionPane.showConfirmDialog(
            this, f, "Create Release Mission",
            JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION) return;

        if (id.getText().trim().isEmpty()
            || name.getText().trim().isEmpty()
            || species.getText().trim().isEmpty()
            || location.getText().trim().isEmpty()) {

            message("Animal ID, name, species and release zone are required.");
            return;
        }

        if (findMission(id.getText().trim()) != null) {
            message("This Animal ID already exists.");
            return;
        }

        try {
            LocalDate.parse(date.getText().trim());
        } catch (Exception ex) {
            message("Enter date in YYYY-MM-DD format.");
            return;
        }

        saveSnapshot();

        String assigned = nextTeam();

        missions.add(new String[]{
            id.getText().trim(),
            name.getText().trim(),
            species.getText().trim(),
            habitat.getSelectedItem().toString(),
            date.getText().trim(),
            "Scheduled",
            health.getText().trim(),
            location.getText().trim(),
            ready.getSelectedItem().toString(),
            assigned
        });

        log(
            "MISSION CREATED: " + name.getText().trim()
            + " assigned to " + assigned
            + ". Circular team list advanced."
        );

        refreshAll();
        setStatus("New release mission registered");
    }

    private void approveRelease() {

        int r = missionTable.getSelectedRow();

        if (r < 0) {
            message("Select a mission row first.");
            return;
        }

        String id = missionModel.getValueAt(r, 0).toString();
        String[] a = findMission(id);

        if (!"Ready".equals(a[8])) {
            message("Approval denied. Readiness is: " + a[8] + ". Review the animal before release.");
            return;
        }

        if (!"Scheduled".equals(a[5])) {
            message("This mission is not awaiting approval.");
            return;
        }

        if (JOptionPane.showConfirmDialog(
            this,
            "Approve release for " + a[1]
            + "?\nHabitat: " + a[3]
            + "\nZone: " + a[7],
            "Release Approval",
            JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        saveSnapshot();

        a[5] = "Monitoring";

        log(
            "RELEASE APPROVED: " + a[1]
            + " (" + id + ") entered post-release monitoring."
        );

        refreshAll();
    }

    private void addObservation() {

        JTextField id = new JTextField();
        JTextField location = new JTextField();
        JTextField remarks = new JTextField();

        JComboBox<String> activity = new JComboBox<>(
            new String[]{
                "Moving Normally", "Feeding", "Resting",
                "Exploring Habitat", "Sheltering", "Needs Attention"
            }
        );

        JComboBox<String> health = new JComboBox<>(
            new String[]{
                "Healthy", "Stable", "Needs Attention", "Under Review"
            }
        );

        Object[] f = {
            "Animal ID:", id,
            "Observation Location:", location,
            "Activity:", activity,
            "Health Condition:", health,
            "Field Remarks:", remarks
        };

        if (JOptionPane.showConfirmDialog(
            this, f, "Record Field Observation",
            JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION) return;

        String[] a = findMission(id.getText().trim());

        if (a == null || !"Monitoring".equals(a[5])) {
            message("Enter an Animal ID that is currently under monitoring.");
            return;
        }

        if (location.getText().trim().isEmpty()) {
            message("Observation location is required.");
            return;
        }

        saveSnapshot();

        String h = health.getSelectedItem().toString();

        observations.add(new String[]{
            a[0],
            LocalDate.now().toString(),
            location.getText().trim(),
            activity.getSelectedItem().toString(),
            h,
            remarks.getText().trim()
        });

        a[6] = h;
        a[8] = isAlert(h) ? "Needs Review" : "Ready";

        log(
            "OBSERVATION ADDED: " + a[1]
            + " — " + activity.getSelectedItem()
            + ", health: " + h
            + ". LinkedList appended at tail."
        );

        refreshAll();
    }

    private void addFollowUp() {

        String id = JOptionPane.showInputDialog(
            this, "Enter Animal ID for follow-up:"
        );

        if (id == null || id.trim().isEmpty()) return;

        String[] a = findMission(id.trim());

        if (a == null || !"Monitoring".equals(a[5])) {
            message("Valid monitored Animal ID required.");
            return;
        }

        saveSnapshot();

        followUps.add(new String[]{
            a[0], a[1], "Routine health check"
        });

        log(
            "FOLLOW-UP QUEUED: " + a[1]
            + ". Queue uses FIFO order."
        );

        refreshAll();
    }

    private void processFollowUp() {

        if (followUps.isEmpty()) {
            message("Follow-up queue is empty.");
            return;
        }

        String[] f = followUps.peek();
        String[] a = findMission(f[0]);

        if (a == null) {
            saveSnapshot();
            followUps.poll();
            refreshAll();
            return;
        }

        JComboBox<String> condition = new JComboBox<>(
            new String[]{"Healthy", "Stable", "Needs Attention", "Under Review"}
        );

        JTextField remarks = new JTextField();

        Object[] fields = {
            "Next in FIFO queue:", f[1] + " (" + f[0] + ")",
            "Updated condition:", condition,
            "Remarks:", remarks
        };

        if (JOptionPane.showConfirmDialog(
            this, fields, "Process Next Health Follow-up",
            JOptionPane.OK_CANCEL_OPTION
        ) != JOptionPane.OK_OPTION) return;

        saveSnapshot();

        String h = condition.getSelectedItem().toString();

        observations.add(new String[]{
            a[0],
            LocalDate.now().toString(),
            a[7],
            "Health Follow-up",
            h,
            remarks.getText().trim()
        });

        a[6] = h;
        a[8] = isAlert(h) ? "Needs Review" : "Ready";

        followUps.poll();

        log(
            "FOLLOW-UP PROCESSED: " + a[1]
            + ". Queue removed its front element (FIFO)."
        );

        refreshAll();
    }

    private void completeMonitoring() {

        String id = JOptionPane.showInputDialog(
            this, "Enter Animal ID to complete monitoring:"
        );

        if (id == null || id.trim().isEmpty()) return;

        String[] a = findMission(id.trim());

        if (a == null || !"Monitoring".equals(a[5])) {
            message("Animal is not currently under monitoring.");
            return;
        }

        if (latestObservation(id.trim()) == null) {
            message("Add at least one field observation first.");
            return;
        }

        if ("Needs Review".equals(a[8])) {
            message("There is an unresolved health alert. Record a clear follow-up first.");
            return;
        }

        for (String[] f : followUps) {
            if (f[0].equalsIgnoreCase(id.trim())) {
                message("This animal still has a pending follow-up in the queue.");
                return;
            }
        }

        if (JOptionPane.showConfirmDialog(
            this,
            "Mark " + a[1] + " monitoring as completed?",
            "Complete Monitoring",
            JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        saveSnapshot();

        a[5] = "Completed";

        log(
            "MONITORING COMPLETED: " + a[1]
            + ". All completion checks passed."
        );

        refreshAll();
    }

    private boolean isAlert(String h) {
        return "Needs Attention".equals(h)
            || "Under Review".equals(h);
    }

    private void searchMission(boolean binary) {

        String q = quickSearchField.getText().trim();

        if (q.isEmpty()) {
            message("Enter an Animal ID or name in the search field.");
            return;
        }

        int index = -1;

        if (binary) {

            ArrayList<String[]> sorted = new ArrayList<>(missions);

            sorted.sort(
                Comparator.comparing(a -> a[0].toLowerCase())
            );

            int lo = 0;
            int hi = sorted.size() - 1;

            while (lo <= hi) {

                int mid = (lo + hi) / 2;

                int c = sorted.get(mid)[0].compareToIgnoreCase(q);

                if (c == 0) {

                    String foundId = sorted.get(mid)[0];

                    for (int i = 0; i < missions.size(); i++) {
                        if (missions.get(i)[0].equalsIgnoreCase(foundId)) {
                            index = i;
                            break;
                        }
                    }

                    break;

                } else if (c < 0) {
                    lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            }

            log("BINARY SEARCH executed on sorted ID copy for: " + q + ".");

        } else {

            for (int i = 0; i < missions.size(); i++) {

                if (missions.get(i)[0].equalsIgnoreCase(q)
                    || missions.get(i)[1].equalsIgnoreCase(q)) {

                    index = i;
                    break;
                }
            }

            log("LINEAR SEARCH traversed mission ArrayList for: " + q + ".");
        }

        if (index < 0) {
            message("No matching animal found.");
            return;
        }

        missionTable.setRowSelectionInterval(index, index);

        missionTable.scrollRectToVisible(
            missionTable.getCellRect(index, 0, true)
        );

        String[] a = missions.get(index);

        message(
            "Animal Found\n"
            + a[1] + " | " + a[2]
            + "\nStatus: " + a[5]
            + "\nHabitat: " + a[3]
            + "\nReadiness: " + a[8]
        );
    }

    private void sortMissions() {

        if (missions.size() < 2) {
            message("At least two missions are required for sorting.");
            return;
        }

        saveSnapshot();

        missions.sort(
            Comparator.comparing(a -> a[0].toLowerCase())
        );

        log("SORTING: Mission ArrayList sorted by Animal ID.");

        refreshAll();
    }

    private void deleteMission() {

        int r = missionTable.getSelectedRow();

        if (r < 0) {
            message("Select a mission first.");
            return;
        }

        String id = missionModel.getValueAt(r, 0).toString();

        if (JOptionPane.showConfirmDialog(
            this,
            "Delete mission " + id + " and linked records?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        saveSnapshot();

        missions.removeIf(a -> a[0].equals(id));
        observations.removeIf(o -> o[0].equals(id));
        followUps.removeIf(f -> f[0].equals(id));

        log(
            "MISSION DELETED: " + id
            + " and related observations/follow-ups removed."
        );

        refreshAll();
    }

    private String[] findMission(String id) {

        for (String[] a : missions) {
            if (a[0].equalsIgnoreCase(id)) return a;
        }

        return null;
    }

    private String[] latestObservation(String id) {

        for (int i = observations.size() - 1; i >= 0; i--) {
            if (observations.get(i)[0].equalsIgnoreCase(id)) {
                return observations.get(i);
            }
        }

        return null;
    }

    private void showJourney() {

        String id = JOptionPane.showInputDialog(this, "Enter Animal ID:");

        if (id == null || id.trim().isEmpty()) return;

        String[] a = findMission(id.trim());

        if (a == null) {
            message("Animal not found.");
            return;
        }

        StringBuilder s = new StringBuilder(
            "W I L D O R A  |  ANIMAL JOURNEY\n"
            + "==============================================\n"
        );

        s.append("Animal: ").append(a[1])
            .append(" ( ").append(a[0]).append(" )\n");

        s.append("Species: ").append(a[2]).append("\n");
        s.append("Habitat: ").append(a[3]).append("\n");
        s.append("Release Date: ").append(a[4]).append("\n");
        s.append("Mission Status: ").append(a[5]).append("\n");
        s.append("Health: ").append(a[6]).append("\n");
        s.append("Release Zone: ").append(a[7]).append("\n");
        s.append("Assigned Team: ").append(a[9]).append("\n");
        s.append("Readiness: ").append(a[8]).append("\n");

        s.append("\nFIELD HISTORY\n");
        s.append("----------------------------------------------\n");

        boolean any = false;

        for (String[] o : observations) {

            if (o[0].equalsIgnoreCase(id.trim())) {

                any = true;

                s.append(o[1]).append(" | ")
                    .append(o[3]).append(" | ")
                    .append(o[4]).append("\n");

                s.append("Location: ").append(o[2]).append("\n");
                s.append("Notes: ").append(o[5]).append("\n\n");
            }
        }

        if (!any) {
            s.append("No observations recorded.\n");
        }

        s.append("PENDING FOLLOW-UPS\n");

        for (String[] f : followUps) {
            if (f[0].equalsIgnoreCase(id.trim())) {
                s.append(f[1]).append(" — ")
                    .append(f[2]).append("\n");
            }
        }

        JTextArea area = new JTextArea(s.toString(), 22, 55);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "Animal Journey",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void saveSnapshot() {
        undoStack.push(new Snapshot(missions, observations, followUps));
    }

    private void undoAction() {

        if (undoStack.isEmpty()) {
            message("Nothing to undo yet.");
            return;
        }

        Snapshot s = undoStack.pop();

        missions = new ArrayList<>();
        observations = new LinkedList<>();
        followUps = new LinkedList<>();

        for (String[] a : s.missions) missions.add(a.clone());
        for (String[] a : s.observations) observations.add(a.clone());
        for (String[] a : s.followUps) followUps.add(a.clone());

        log("UNDO: Previous snapshot restored from Stack (LIFO).");

        refreshAll();
    }

    private void exportReport() {

        JFileChooser c = new JFileChooser();

        c.setSelectedFile(
            new File("Wildora_Release_Monitoring_Report.csv")
        );

        if (c.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter w = new FileWriter(c.getSelectedFile())) {

            w.write("WILDORA RELEASE MONITORING REPORT\n\n");

            w.write(
                "MISSIONS\n"
                + "Animal ID,Name,Species,Habitat,Release Date,Status,Health,Location,Readiness,Team\n"
            );

            for (String[] a : missions) {

                for (int i = 0; i < a.length; i++) {
                    w.write(csv(a[i]));

                    if (i < a.length - 1) w.write(",");
                }

                w.write("\n");
            }

            w.write(
                "\nOBSERVATIONS\n"
                + "Animal ID,Date,Location,Activity,Health,Remarks\n"
            );

            for (String[] o : observations) {

                for (int i = 0; i < o.length; i++) {
                    w.write(csv(o[i]));

                    if (i < o.length - 1) w.write(",");
                }

                w.write("\n");
            }

            w.write("\nPENDING FOLLOW-UPS\nAnimal ID,Name,Reason\n");

            for (String[] f : followUps) {
                w.write(
                    csv(f[0]) + ","
                    + csv(f[1]) + ","
                    + csv(f[2]) + "\n"
                );
            }

            message("Full CSV report exported successfully.");
            log("REPORT EXPORTED: CSV file created.");

        } catch (Exception ex) {
            message("Export failed: " + ex.getMessage());
        }
    }

    private String csv(String v) {
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    private void refreshAll() {

        rebuildLinkedStructures();

        if (missionModel != null) {
            missionModel.setRowCount(0);

            for (String[] a : missions) {
                missionModel.addRow(a);
            }
        }

        if (observationModel != null) {
            observationModel.setRowCount(0);

            for (String[] o : observations) {
                observationModel.addRow(o);
            }
        }

        int scheduled = 0;
        int monitoring = 0;
        int completed = 0;
        int alerts = 0;

        for (String[] a : missions) {

            if (a[5].equals("Scheduled")) scheduled++;
            if (a[5].equals("Monitoring")) monitoring++;
            if (a[5].equals("Completed")) completed++;

            if (a[5].equals("Monitoring")
                && "Needs Review".equals(a[8])) {
                alerts++;
            }
        }

        if (totalValue != null) {

            totalValue.setText("" + missions.size());
            scheduledValue.setText("" + scheduled);
            monitoringValue.setText("" + monitoring);
            completedValue.setText("" + completed);
            alertValue.setText("" + alerts);

            int percent = missions.isEmpty()
                ? 0
                : completed * 100 / missions.size();

            progressValue.setText(percent + "% complete");
            progressBar.setValue(percent);
            progressBar.setString(
                percent + "% of missions completed"
            );

            queueValue.setText(
                "Pending follow-ups in FIFO queue: " + followUps.size()
            );

            teamValue.setText(
                "Next field team in circular rotation: " + currentTeam.name
            );
        }

        updateAlerts();
        updateActivity();
    }

    private void rebuildLinkedStructures() {

        releaseHead = null;
        ReleaseNode releaseTail = null;
        releaseTrailCount = 0;

        for (String[] a : missions) {

            if ("Monitoring".equals(a[5])
                || "Completed".equals(a[5])) {

                ReleaseNode n = new ReleaseNode(a[0], a[1], a[5]);

                if (releaseHead == null) {
                    releaseHead = n;
                } else {
                    releaseTail.next = n;
                }

                releaseTail = n;
                releaseTrailCount++;
            }
        }

        observationHead = null;
        observationTail = null;
        observationChainCount = 0;

        for (String[] o : observations) {

            ObservationNode n = new ObservationNode(
                o[0], o[1], o[3]
            );

            if (observationHead == null) {
                observationHead = n;
            } else {
                observationTail.next = n;
                n.previous = observationTail;
            }

            observationTail = n;
            observationChainCount++;
        }
    }

    private void updateAlerts() {

        if (alertArea == null) return;

        StringBuilder s = new StringBuilder();

        for (String[] a : missions) {

            if (a[5].equals("Monitoring")
                && a[8].equals("Needs Review")) {

                String[] o = latestObservation(a[0]);

                s.append("ATTENTION  |  ")
                    .append(a[1])
                    .append(" ( ")
                    .append(a[0])
                    .append(" ) — ")
                    .append(a[6]);

                if (o != null) {
                    s.append(" | Latest: ").append(o[3]);
                }

                s.append("\n");
            }
        }

        if (s.length() == 0) {
            s.append(
                "No active health alerts. Continue scheduled field observations and follow-ups."
            );
        }

        alertArea.setText(s.toString());
    }

    private int countReleaseNodes() {

        int count = 0;

        for (ReleaseNode n = releaseHead; n != null; n = n.next) {
            count++;
        }

        return count;
    }

    private int countObservationNodesForward() {

        int count = 0;

        for (ObservationNode n = observationHead;
             n != null;
             n = n.next) {
            count++;
        }

        return count;
    }

    private int countObservationNodesBackward() {

        int count = 0;

        for (ObservationNode n = observationTail;
             n != null;
             n = n.previous) {
            count++;
        }

        return count;
    }

    private void updateActivity() {

        if (activityArea == null) return;

        StringBuilder s = new StringBuilder();

        s.append("LIVE SYSTEM SUMMARY\n");
        s.append("-----------------------------------------------\n");

        s.append("Missions stored in ArrayList: ")
            .append(missions.size()).append("\n");

        s.append("Field observations in Java LinkedList: ")
            .append(observations.size()).append("\n");

        s.append("Singly linked release trail nodes (traversed): ")
            .append(countReleaseNodes()).append("\n");

        s.append("Doubly linked observation timeline nodes: ")
            .append(countObservationNodesForward())
            .append(" (forward) / ")
            .append(countObservationNodesBackward())
            .append(" (backward)\n");

        s.append("Pending follow-ups in Queue (FIFO): ")
            .append(followUps.size()).append("\n");

        s.append("Undo snapshots in Stack (LIFO): ")
            .append(undoStack.size()).append("\n");

        s.append("Habitat reference Array entries: ")
            .append(habitats.length).append("\n");

        s.append("Field team circular linked-list members: ")
            .append(teamCount).append("\n\n");

        s.append("RECENT SYSTEM EVENTS\n");
        s.append("-----------------------------------------------\n");
        s.append(eventLog);

        activityArea.setText(s.toString());
        activityArea.setCaretPosition(0);
    }

    private void log(String s) {

        eventLog.insert(
            0,
            LocalDate.now() + "  " + s + "\n"
        );

        if (eventLog.length() > 6500) {
            eventLog.setLength(6500);
        }
    }

    private void setStatus(String s) {
        if (statusLabel != null) {
            statusLabel.setText("● " + s.toUpperCase());
        }
    }

    private void message(String s) {

        JOptionPane.showMessageDialog(
            this,
            s,
            "WILDORA",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            WildlifeReleaseMonitoring::new
        );
    }
}

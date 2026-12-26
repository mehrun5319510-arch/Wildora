
package Wildoraa;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

public class WildlifeIntelligenceAnalytics extends JFrame {

    private final Color dark = new Color(13, 43, 33);
    private final Color green = new Color(28, 75, 54);
    private final Color light = new Color(239, 245, 239);
    private final Color gold = new Color(224, 195, 125);
    private final Color ink = new Color(35, 49, 41);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Animal ID", "Animal Name", "Species", "Condition", "Habitat", "Observation Count"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable animalTable;
    private JTextArea insightArea;
    private JLabel totalValue, attentionValue, recoveryValue, speciesValue, queueValue, activityValue;
    private JTextField searchField;

    private final ArrayList<Animal> animals = new ArrayList<>();
    private final LinkedList<Animal> animalLinkedList = new LinkedList<>();
    private final Queue<String> rescueQueue = new LinkedList<>();
    private final Stack<String> activityStack = new Stack<>();
    private Animal[] animalArray;

    public WildlifeIntelligenceAnalytics() {
        setTitle("WILDORA - Wildlife Intelligence & Analytics Center");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1250, 820);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(light);

        loadSampleData();
        buildInterface();
        refreshDashboard();
    }

    private void loadSampleData() {
        addInitialAnimal(new Animal(101, "Raja", "Deer", "Recovering", "Forest Zone A", 2));
        addInitialAnimal(new Animal(102, "Milo", "Fox", "Needs Attention", "Woodland Zone B", 4));
        addInitialAnimal(new Animal(103, "Bella", "Elephant", "Stable", "Sanctuary Zone C", 1));
        addInitialAnimal(new Animal(104, "Simba", "Lion", "Needs Attention", "Forest Zone A", 3));
        addInitialAnimal(new Animal(105, "Coco", "Bear", "Recovering", "Mountain Zone D", 2));
        addInitialAnimal(new Animal(106, "Luna", "Deer", "Stable", "Forest Zone A", 1));
        addInitialAnimal(new Animal(107, "Rocky", "Wolf", "Needs Attention", "Woodland Zone B", 4));
        addInitialAnimal(new Animal(108, "Daisy", "Elephant", "Recovering", "Sanctuary Zone C", 2));
        addInitialAnimal(new Animal(109, "Max", "Fox", "Stable", "Woodland Zone B", 1));
        addInitialAnimal(new Animal(110, "Leo", "Lion", "Needs Attention", "Forest Zone A", 3));

        animalArray = animals.toArray(new Animal[0]);

        rescueQueue.offer("Animal #102 - Milo (Fox)");
        rescueQueue.offer("Animal #104 - Simba (Lion)");
        rescueQueue.offer("Animal #107 - Rocky (Wolf)");

        activityStack.push("System initialized");
        activityStack.push("Sample wildlife records loaded");
    }

    private void addInitialAnimal(Animal animal) {
        animals.add(animal);
        animalLinkedList.add(animal);
    }

    private void buildInterface() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(dark);
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("W I L D O R A");
        title.setForeground(gold);
        title.setFont(new Font("Serif", Font.BOLD, 27));

        JLabel subtitle = new JLabel("WILDLIFE INTELLIGENCE & ANALYTICS CENTER");
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel description = new JLabel("Turning wildlife records into meaningful insights");
        description.setForeground(new Color(205, 220, 208));
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));

        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);
        heading.add(Box.createVerticalStrut(5));
        heading.add(description);

        // BACK TO DASHBOARD BUTTON

        JButton backButton = createButton("Back to Dashboard", gold, dark);

        backButton.addActionListener(e -> {
            new Dashboard().setVisible(true);
            this.dispose();
        });

        header.add(heading, BorderLayout.CENTER);
        header.add(backButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(light);
        content.setBorder(new EmptyBorder(18, 22, 22, 22));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel overviewTitle = sectionTitle("WILDLIFE OVERVIEW");
        content.add(overviewTitle);
        content.add(Box.createVerticalStrut(12));

        JPanel cards = new JPanel(new GridLayout(2, 3, 13, 13));
        cards.setOpaque(false);
        totalValue = addMetricCard(cards, "TOTAL ANIMALS", "0", "Registered wildlife records");
        attentionValue = addMetricCard(cards, "NEEDS ATTENTION", "0", "Require staff review");
        recoveryValue = addMetricCard(cards, "RECOVERING", "0", "Under rehabilitation");
        speciesValue = addMetricCard(cards, "SPECIES TYPES", "0", "Different species recorded");
        queueValue = addMetricCard(cards, "RESCUE QUEUE", "0", "Pending queue entries");
        activityValue = addMetricCard(cards, "ACTIVITY LOG", "0", "Recorded system activities");

        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        content.add(cards);
        content.add(Box.createVerticalStrut(22));

        content.add(sectionTitle("SMART WILDLIFE INSIGHTS"));
        content.add(Box.createVerticalStrut(10));

        insightArea = new JTextArea(6, 40);
        insightArea.setEditable(false);
        insightArea.setLineWrap(true);
        insightArea.setWrapStyleWord(true);
        insightArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        insightArea.setForeground(ink);
        insightArea.setBackground(Color.WHITE);
        insightArea.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane insightScroll = new JScrollPane(insightArea);
        insightScroll.setBorder(new LineBorder(new Color(205, 218, 207), 1, true));
        insightScroll.setPreferredSize(new Dimension(900, 145));
        insightScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
        content.add(insightScroll);
        content.add(Box.createVerticalStrut(20));

        content.add(sectionTitle("WILDLIFE RECORDS & SMART SEARCH"));
        content.add(Box.createVerticalStrut(10));

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setToolTipText("Enter an animal ID to search");
        searchField.setPreferredSize(new Dimension(200, 38));

        JButton linearButton = createButton("Linear Search", green, Color.WHITE);
        JButton binaryButton = createButton("Binary Search", green, Color.WHITE);
        JButton sortButton = createButton("Sort by ID", dark, Color.WHITE);
        JButton refreshButton = createButton("Refresh Analytics", gold, dark);

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchActions.setOpaque(false);
        searchActions.add(linearButton);
        searchActions.add(binaryButton);
        searchActions.add(sortButton);
        searchActions.add(refreshButton);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchActions, BorderLayout.SOUTH);
        searchPanel.setBorder(new EmptyBorder(0, 0, 8, 0));
        content.add(searchPanel);

        animalTable = new JTable(tableModel);
        animalTable.setRowHeight(29);
        animalTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        animalTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        animalTable.getTableHeader().setBackground(dark);
        animalTable.getTableHeader().setForeground(Color.WHITE);
        animalTable.setSelectionBackground(new Color(215, 230, 216));
        animalTable.setGridColor(new Color(220, 228, 220));
        animalTable.setFillsViewportHeight(true);

        JScrollPane tableScroll = new JScrollPane(animalTable);
        tableScroll.setPreferredSize(new Dimension(900, 245));
        tableScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 245));
        tableScroll.setBorder(new LineBorder(new Color(205, 218, 207), 1, true));
        content.add(tableScroll);
        content.add(Box.createVerticalStrut(18));

        content.add(sectionTitle("DATA STRUCTURE OPERATIONS"));
        content.add(Box.createVerticalStrut(10));

        JPanel operations = new JPanel(new GridLayout(2, 3, 10, 10));
        operations.setOpaque(false);

        JButton addButton = createButton("Add Wildlife Record", green, Color.WHITE);
        JButton queueButton = createButton("Process Rescue Queue", green, Color.WHITE);
        JButton stackButton = createButton("View Activity Stack", green, Color.WHITE);
        JButton linkedButton = createButton("Traverse Linked List", green, Color.WHITE);
        JButton reportButton = createButton("Generate Intelligence Report", dark, Color.WHITE);
        JButton habitatButton = createButton("Habitat Recommendations", dark, Color.WHITE);

        operations.add(addButton);
        operations.add(queueButton);
        operations.add(stackButton);
        operations.add(linkedButton);
        operations.add(reportButton);
        operations.add(habitatButton);

        operations.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        content.add(operations);
        content.add(Box.createVerticalStrut(18));

        JLabel footer = new JLabel("WILDORA  |  Wildlife Rescue • Rehabilitation • Intelligence");
        footer.setFont(new Font("SansSerif", Font.BOLD, 11));
        footer.setForeground(new Color(83, 105, 88));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(footer);

        JScrollPane pageScroll = new JScrollPane(content);
        pageScroll.setBorder(null);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getHorizontalScrollBar().setUnitIncrement(16);
        add(pageScroll, BorderLayout.CENTER);

        linearButton.addActionListener(e -> linearSearch());
        binaryButton.addActionListener(e -> binarySearch());
        sortButton.addActionListener(e -> sortAnimals());
        refreshButton.addActionListener(e -> refreshDashboard());
        addButton.addActionListener(e -> addAnimalDialog());
        queueButton.addActionListener(e -> processQueue());
        stackButton.addActionListener(e -> showStack());
        linkedButton.addActionListener(e -> traverseLinkedList());
        reportButton.addActionListener(e -> generateReport());
        habitatButton.addActionListener(e -> showHabitatRecommendations());
    }

    private JLabel addMetricCard(JPanel parent, String heading, String value, String detail) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(210, 222, 211), 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setForeground(new Color(84, 106, 88));
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(dark);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel detailLabel = new JLabel(detail);
        detailLabel.setForeground(new Color(115, 127, 116));
        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));

        card.add(headingLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(3));
        card.add(detailLabel);
        parent.add(card);
        return valueLabel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(dark);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new CompoundBorder(
                new LineBorder(background.darker(), 1, true),
                new EmptyBorder(9, 11, 9, 11)));
        return button;
    }

    private void refreshDashboard() {
        tableModel.setRowCount(0);
        for (Animal animal : animals) {
            tableModel.addRow(new Object[]{
                animal.id, animal.name, animal.species, animal.condition,
                animal.habitat, animal.observationCount
            });
        }

        int attention = 0;
        int recovering = 0;
        ArrayList<String> species = new ArrayList<>();

        for (Animal animal : animals) {
            if (animal.condition.equalsIgnoreCase("Needs Attention")) attention++;
            if (animal.condition.equalsIgnoreCase("Recovering")) recovering++;
            if (!species.contains(animal.species)) species.add(animal.species);
        }

        totalValue.setText(String.valueOf(animals.size()));
        attentionValue.setText(String.valueOf(attention));
        recoveryValue.setText(String.valueOf(recovering));
        speciesValue.setText(String.valueOf(species.size()));
        queueValue.setText(String.valueOf(rescueQueue.size()));
        activityValue.setText(String.valueOf(activityStack.size()));

        buildSmartInsights();
    }

    private void buildSmartInsights() {
        StringBuilder text = new StringBuilder();
        int attention = 0;
        int repeatedAttention = 0;
        int recovering = 0;
        int stable = 0;

        for (Animal animal : animals) {
            if (animal.condition.equalsIgnoreCase("Needs Attention")) {
                attention++;
                if (animal.observationCount >= 3) repeatedAttention++;
            } else if (animal.condition.equalsIgnoreCase("Recovering")) {
                recovering++;
            } else if (animal.condition.equalsIgnoreCase("Stable")) {
                stable++;
            }
        }

        text.append("SMART WILDLIFE INSIGHTS\n");
        text.append("• Current records: ").append(animals.size())
                .append(" | Stable: ").append(stable)
                .append(" | Recovering: ").append(recovering)
                .append(" | Needs attention: ").append(attention).append("\n");

        if (repeatedAttention > 0) {
            text.append("• RISK ALERT: ").append(repeatedAttention)
                    .append(" animal record(s) have 'Needs Attention' status with 3 or more observations. ")
                    .append("Flag these records for staff review and veterinary assessment.\n");
        } else {
            text.append("• No repeated high-observation attention pattern is currently detected.\n");
        }

        if (recovering > 0) {
            text.append("• Rehabilitation insight: ").append(recovering)
                    .append(" animal(s) are marked Recovering. Continue routine progress monitoring.\n");
        }

        text.append("• Habitat insight: review each animal's recorded habitat and species needs before relocation.\n");
        text.append("• Note: These are rule-based record insights, not an AI diagnosis or a substitute for veterinary advice.");
        insightArea.setText(text.toString());
        insightArea.setCaretPosition(0);
    }

    private void linearSearch() {
        Integer id = readSearchId();
        if (id == null) return;

        for (int i = 0; i < animals.size(); i++) {
            if (animals.get(i).id == id) {
                animalTable.setRowSelectionInterval(i, i);
                animalTable.scrollRectToVisible(animalTable.getCellRect(i, 0, true));
                activityStack.push("Linear search found animal ID " + id);
                refreshDashboard();
                JOptionPane.showMessageDialog(this,
                        "Animal found using Linear Search.\nName: " + animals.get(i).name
                        + "\nSpecies: " + animals.get(i).species,
                        "Search Result", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        activityStack.push("Linear search: ID " + id + " not found");
        refreshDashboard();
        JOptionPane.showMessageDialog(this, "No animal found with ID " + id,
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
    }

    private void binarySearch() {
        Integer id = readSearchId();
        if (id == null) return;

        sortAnimalsSilently();
        int low = 0;
        int high = animalArray.length - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            if (animalArray[mid].id == id) {
                int row = findRowById(id);
                if (row >= 0) {
                    animalTable.setRowSelectionInterval(row, row);
                    animalTable.scrollRectToVisible(animalTable.getCellRect(row, 0, true));
                }
                activityStack.push("Binary search found animal ID " + id);
                refreshDashboard();
                JOptionPane.showMessageDialog(this,
                        "Animal found using Binary Search.\nName: " + animalArray[mid].name
                        + "\nSpecies: " + animalArray[mid].species
                        + "\n\nBinary Search works on sorted data.",
                        "Search Result", JOptionPane.INFORMATION_MESSAGE);
                return;
            } else if (animalArray[mid].id < id) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        activityStack.push("Binary search: ID " + id + " not found");
        refreshDashboard();
        JOptionPane.showMessageDialog(this, "No animal found with ID " + id,
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
    }

    private Integer readSearchId() {
        String value = searchField.getText().trim();
        if (value.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Animal ID first.");
            searchField.requestFocus();
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Animal ID must be a number.");
            searchField.requestFocus();
            return null;
        }
    }

    private void sortAnimals() {
        sortAnimalsSilently();
        activityStack.push("Animal records sorted by ID");
        refreshDashboard();
        JOptionPane.showMessageDialog(this, "Records sorted by Animal ID (ascending).");
    }

    private void sortAnimalsSilently() {
        Collections.sort(animals, (a, b) -> Integer.compare(a.id, b.id));
        animalArray = animals.toArray(new Animal[0]);
        tableModel.setRowCount(0);
        for (Animal animal : animals) {
            tableModel.addRow(new Object[]{
                animal.id, animal.name, animal.species, animal.condition,
                animal.habitat, animal.observationCount
            });
        }
    }

    private int findRowById(int id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (Integer.parseInt(tableModel.getValueAt(i, 0).toString()) == id) return i;
        }
        return -1;
    }

    private void addAnimalDialog() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField speciesField = new JTextField();
        JTextField habitatField = new JTextField();
        JTextField observationField = new JTextField("1");
        String[] conditions = {"Stable", "Recovering", "Needs Attention"};
        JComboBox<String> conditionBox = new JComboBox<>(conditions);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Animal ID:"));
        panel.add(idField);
        panel.add(new JLabel("Animal Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Species:"));
        panel.add(speciesField);
        panel.add(new JLabel("Condition:"));
        panel.add(conditionBox);
        panel.add(new JLabel("Habitat:"));
        panel.add(habitatField);
        panel.add(new JLabel("Observation Count:"));
        panel.add(observationField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Add Wildlife Record", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        try {
            int id = Integer.parseInt(idField.getText().trim());
            int observations = Integer.parseInt(observationField.getText().trim());
            if (id <= 0 || observations < 0) throw new NumberFormatException();

            for (Animal animal : animals) {
                if (animal.id == id) {
                    JOptionPane.showMessageDialog(this, "This Animal ID already exists.");
                    return;
                }
            }

            String name = nameField.getText().trim();
            String species = speciesField.getText().trim();
            String habitat = habitatField.getText().trim();

            if (name.isEmpty() || species.isEmpty() || habitat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all text fields.");
                return;
            }

            Animal animal = new Animal(id, name, species,
                    conditionBox.getSelectedItem().toString(), habitat, observations);
            animals.add(animal);
            animalLinkedList.add(animal);
            animalArray = animals.toArray(new Animal[0]);
            activityStack.push("Added animal record: " + name + " (#" + id + ")");
            refreshDashboard();
            JOptionPane.showMessageDialog(this, "Wildlife record added successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Animal ID must be a positive whole number and observations must be zero or more.");
        }
    }

    private void processQueue() {
        if (rescueQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The rescue queue is empty.");
            return;
        }

        String next = rescueQueue.poll();
        activityStack.push("Processed rescue queue entry: " + next);
        refreshDashboard();
        JOptionPane.showMessageDialog(this,
                "Next rescue entry processed:\n" + next
                + "\n\nQueue follows FIFO: First In, First Out.",
                "Rescue Queue", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStack() {
        if (activityStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No activity has been recorded yet.");
            return;
        }

        StringBuilder result = new StringBuilder("ACTIVITY STACK (Top to Bottom)\n\n");
        for (int i = activityStack.size() - 1; i >= 0; i--) {
            result.append("• ").append(activityStack.get(i)).append("\n");
        }
        result.append("\nStack follows LIFO: Last In, First Out.");
        JOptionPane.showMessageDialog(this, result.toString(),
                "Activity Stack", JOptionPane.INFORMATION_MESSAGE);
    }

    private void traverseLinkedList() {
        StringBuilder result = new StringBuilder("SINGLY LINKED LIST TRAVERSAL\n\nHEAD -> ");
        for (int i = 0; i < animalLinkedList.size(); i++) {
            Animal animal = animalLinkedList.get(i);
            result.append("[").append(animal.id).append(" ").append(animal.name).append("]");
            if (i < animalLinkedList.size() - 1) result.append(" -> ");
        }
        result.append(" -> NULL\n\nTotal nodes traversed: ").append(animalLinkedList.size());
        activityStack.push("Traversed animal linked list");
        refreshDashboard();
        JOptionPane.showMessageDialog(this, result.toString(),
                "Linked List Traversal", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showHabitatRecommendations() {
        StringBuilder result = new StringBuilder("HABITAT REVIEW SUGGESTIONS\n\n");
        result.append("• Deer: forest or woodland habitat with safe grazing areas.\n");
        result.append("• Fox and Wolf: suitable woodland habitat with appropriate shelter.\n");
        result.append("• Elephant: spacious sanctuary habitat with suitable water and vegetation.\n");
        result.append("• Lion: protected habitat with adequate space and trained staff.\n");
        result.append("• Bear: species-appropriate forest or mountain environment.\n\n");
        result.append("These are general planning suggestions only. Qualified wildlife staff must approve any habitat or relocation decision.");
        activityStack.push("Viewed habitat recommendations");
        refreshDashboard();
        JOptionPane.showMessageDialog(this, result.toString(),
                "Habitat Recommendations", JOptionPane.INFORMATION_MESSAGE);
    }

    private void generateReport() {
        StringBuilder report = new StringBuilder();
        int attention = 0, recovering = 0, stable = 0;
        ArrayList<String> species = new ArrayList<>();

        for (Animal animal : animals) {
            if (animal.condition.equalsIgnoreCase("Needs Attention")) attention++;
            else if (animal.condition.equalsIgnoreCase("Recovering")) recovering++;
            else if (animal.condition.equalsIgnoreCase("Stable")) stable++;
            if (!species.contains(animal.species)) species.add(animal.species);
        }

        report.append("WILDORA - WILDLIFE INTELLIGENCE REPORT\n");
        report.append("=====================================\n\n");
        report.append("Total animal records: ").append(animals.size()).append("\n");
        report.append("Different species: ").append(species.size()).append("\n");
        report.append("Stable: ").append(stable).append("\n");
        report.append("Recovering: ").append(recovering).append("\n");
        report.append("Needs attention: ").append(attention).append("\n");
        report.append("Pending rescue queue: ").append(rescueQueue.size()).append("\n\n");
        report.append("ANIMAL RECORD DETAILS\n");
        report.append("---------------------\n");

        for (Animal animal : animals) {
            report.append("ID: ").append(animal.id)
                    .append(" | Name: ").append(animal.name)
                    .append(" | Species: ").append(animal.species)
                    .append(" | Condition: ").append(animal.condition)
                    .append(" | Habitat: ").append(animal.habitat)
                    .append(" | Observations: ").append(animal.observationCount)
                    .append("\n");
        }

        report.append("\nSMART ALERTS\n");
        for (Animal animal : animals) {
            if (animal.condition.equalsIgnoreCase("Needs Attention")
                    && animal.observationCount >= 3) {
                report.append("Review recommended for ").append(animal.name)
                        .append(" (ID ").append(animal.id).append("): repeated attention observations.\n");
            }
        }
        report.append("\nThis report is generated from the current in-memory sample/application records.\n");
        report.append("It is not a veterinary diagnosis.\n");

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Wildlife Intelligence Report");
        chooser.setSelectedFile(new File("Wildora_Intelligence_Report.txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(report.toString());
                activityStack.push("Generated intelligence report");
                refreshDashboard();
                JOptionPane.showMessageDialog(this, "Report saved successfully:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save report: " + ex.getMessage());
            }
        }
    }

    private static class Animal {
        int id;
        String name;
        String species;
        String condition;
        String habitat;
        int observationCount;

        Animal(int id, String name, String species, String condition,
               String habitat, int observationCount) {
            this.id = id;
            this.name = name;
            this.species = species;
            this.condition = condition;
            this.habitat = habitat;
            this.observationCount = observationCount;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WildlifeIntelligenceAnalytics().setVisible(true));
    }
}

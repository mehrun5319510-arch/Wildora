
package Wildoraa;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Queue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AnimalInformation extends JFrame {

    private JTextField idField, nameField, ageField, habitatField, searchField;
    private JComboBox<String> speciesBox, foodBox, healthBox;
    private DefaultTableModel model;
    private JTable table;

    private final Deque<Animal> animalStack = new ArrayDeque<>();
    private final Queue<Animal> animalQueue = new ArrayDeque<>();

    private JPanel stackDisplay;
    private JLabel stackCountLabel, queueCountLabel;

    private static class Animal {
        String id, name, species, age, habitat, food, health;

        Animal(String id, String name, String species, String age,
               String habitat, String food, String health) {
            this.id = id;
            this.name = name;
            this.species = species;
            this.age = age;
            this.habitat = habitat;
            this.food = food;
            this.health = health;
        }

        @Override
        public String toString() {
            return id + " - " + name + " (" + species + ")";
        }
    }

    public AnimalInformation() {
        setTitle("WILDORA | Wildlife Rescue & Rehabilitation");
        setSize(1250, 850);
        setMinimumSize(new Dimension(1050, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color forest = new Color(12, 39, 30);
        Color panelGreen = new Color(25, 68, 51);
        Color gold = new Color(224, 190, 119);
        Color white = Color.WHITE;

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(forest);
        main.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel heading = new JLabel("WILDORA  |  ANIMAL RESCUE CENTER", JLabel.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 29));
        heading.setForeground(gold);
        heading.setBorder(BorderFactory.createEmptyBorder(4, 4, 10, 4));
        main.add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(forest);

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        formPanel.setBackground(panelGreen);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(gold, 1),
                "  ANIMAL REGISTRY  ",
                0, 0, new Font("Arial", Font.BOLD, 15), gold));

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.setBackground(panelGreen);
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        idField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        habitatField = new JTextField();

        speciesBox = new JComboBox<>(new String[]{
                "Elephant", "Tiger", "Deer", "Lion", "Bear",
                "Fox", "Wolf", "Monkey", "Zebra", "Giraffe",
                "Leopard", "Crocodile", "Eagle", "Parrot", "Panda",
                "Kangaroo", "Rhinoceros", "Hippopotamus", "Other"
        });
        speciesBox.setEditable(true);

        foodBox = new JComboBox<>(new String[]{
                "Herbivore", "Carnivore", "Omnivore", "Other"
        });
        foodBox.setEditable(true);

        healthBox = new JComboBox<>(new String[]{
                "Healthy", "Injured", "Under Treatment",
                "Recovering", "Recovered", "Critical", "Other"
        });
        healthBox.setEditable(true);

        addFormField(form, "Animal ID", idField, white);
        addFormField(form, "Animal Name", nameField, white);
        addFormField(form, "Species (type any)", speciesBox, white);
        addFormField(form, "Age", ageField, white);
        addFormField(form, "Habitat", habitatField, white);
        addFormField(form, "Food Type", foodBox, white);
        addFormField(form, "Health Status", healthBox, white);
        addFormField(form, "Tip",
                new JLabel("Select a row before Stack / Queue"), gold);

        formPanel.add(form, BorderLayout.CENTER);
        content.add(formPanel, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(12, 8));
        middle.setBackground(forest);

        model = new DefaultTableModel(
                new String[]{"ID", "Animal Name", "Species", "Age",
                        "Habitat", "Food Type", "Health Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(27);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(gold);
        table.getTableHeader().setForeground(forest);
        table.setGridColor(new Color(210, 220, 210));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(gold),
                "  REGISTERED ANIMALS  ",
                0, 0, new Font("Arial", Font.BOLD, 14), gold));

        JPanel tablePanel = new JPanel(new BorderLayout(6, 6));
        tablePanel.setBackground(forest);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(forest);
        searchField = new JTextField(20);

        JButton searchButton = makeButton("SEARCH", gold, forest);
        JButton showAllButton = makeButton("SHOW ALL", gold, forest);

        searchPanel.add(label("Search by ID / Name / Species:", white));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        JPanel stackPanel = new JPanel(new BorderLayout(6, 8));
        stackPanel.setPreferredSize(new Dimension(275, 360));
        stackPanel.setBackground(panelGreen);
        stackPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(gold, 1),
                "  EMERGENCY ACTION STACK  ",
                0, 0, new Font("Arial", Font.BOLD, 14), gold));

        JLabel stackInfo = new JLabel("LIFO: Last In, First Out", JLabel.CENTER);
        stackInfo.setForeground(gold);
        stackInfo.setFont(new Font("Arial", Font.BOLD, 12));

        stackDisplay = new JPanel();
        stackDisplay.setLayout(new BoxLayout(stackDisplay, BoxLayout.Y_AXIS));
        stackDisplay.setBackground(panelGreen);

        JScrollPane stackScroll = new JScrollPane(stackDisplay);
        stackScroll.setBorder(BorderFactory.createEmptyBorder());
        stackScroll.getViewport().setBackground(panelGreen);

        stackCountLabel = new JLabel("Animals in Stack: 0", JLabel.CENTER);
        stackCountLabel.setForeground(white);
        stackCountLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JPanel stackTop = new JPanel(new BorderLayout());
        stackTop.setBackground(panelGreen);
        stackTop.add(stackInfo, BorderLayout.NORTH);
        stackTop.add(stackCountLabel, BorderLayout.SOUTH);

        stackPanel.add(stackTop, BorderLayout.NORTH);
        stackPanel.add(stackScroll, BorderLayout.CENTER);

        middle.add(tablePanel, BorderLayout.CENTER);
        middle.add(stackPanel, BorderLayout.EAST);
        content.add(middle, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(3, 1, 5, 5));
        actions.setBackground(forest);

        JPanel recordButtons = buttonRow(forest);
        JButton save = makeButton("SAVE RECORD", gold, forest);
        JButton update = makeButton("UPDATE", gold, forest);
        JButton delete = makeButton("DELETE", gold, forest);
        JButton clear = makeButton("CLEAR", gold, forest);
        JButton back = makeButton("BACK", gold, forest);

        recordButtons.add(save);
        recordButtons.add(update);
        recordButtons.add(delete);
        recordButtons.add(clear);
        recordButtons.add(back);

        JPanel stackButtons = buttonRow(forest);
        JButton push = makeButton("PUSH SELECTED", gold, forest);
        JButton pop = makeButton("POP TOP", gold, forest);
        JButton peek = makeButton("PEEK TOP", gold, forest);

        stackButtons.add(label("STACK:", white));
        stackButtons.add(push);
        stackButtons.add(pop);
        stackButtons.add(peek);

        JPanel queueButtons = buttonRow(forest);
        JButton enqueue = makeButton("ADD TO RESCUE QUEUE", gold, forest);
        JButton dequeue = makeButton("PROCESS NEXT", gold, forest);
        JButton queuePeek = makeButton("NEXT REQUEST", gold, forest);
        JButton displayQueue = makeButton("VIEW QUEUE", gold, forest);

        queueCountLabel = new JLabel("Queue: 0", JLabel.CENTER);
        queueCountLabel.setForeground(white);

        queueButtons.add(label("RESCUE QUEUE:", white));
        queueButtons.add(enqueue);
        queueButtons.add(dequeue);
        queueButtons.add(queuePeek);
        queueButtons.add(displayQueue);
        queueButtons.add(queueCountLabel);

        actions.add(recordButtons);
        actions.add(stackButtons);
        actions.add(queueButtons);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(forest);
        bottom.add(actions, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        main.add(content, BorderLayout.CENTER);
        setContentPane(main);

        save.addActionListener(e -> saveAnimal());
        update.addActionListener(e -> updateAnimal());
        delete.addActionListener(e -> deleteAnimal());
        clear.addActionListener(e -> clearFields());

        // UPDATED BACK BUTTON: Return to Dashboard
        back.addActionListener(e -> {
            new Dashboard().setVisible(true);
            this.dispose();
        });

        push.addActionListener(e -> pushSelectedAnimal());
        pop.addActionListener(e -> popStack());
        peek.addActionListener(e -> peekStack());

        enqueue.addActionListener(e -> enqueueSelectedAnimal());
        dequeue.addActionListener(e -> dequeueAnimal());
        queuePeek.addActionListener(e -> peekQueue());
        displayQueue.addActionListener(e -> displayQueue());

        searchButton.addActionListener(e -> searchAnimals());
        searchField.addActionListener(e -> searchAnimals());
        showAllButton.addActionListener(e -> showAllAnimals());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                loadSelectedRowIntoForm();
            }
        });

        loadAnimalsFromDatabase();
        refreshStackDisplay();
        refreshQueueCount();
    }

    private void addFormField(JPanel panel, String title,
                              JComponent field, Color textColor) {
        JLabel l = label(title, textColor);
        panel.add(l);
        panel.add(field);
    }

    private JLabel label(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        return l;
    }

    private JButton makeButton(String text, Color background, Color foreground) {
        JButton b = new JButton(text);
        b.setBackground(background);
        b.setForeground(foreground);
        b.setFont(new Font("Arial", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buttonRow(Color background) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        p.setBackground(background);
        return p;
    }

    private String comboText(JComboBox<String> combo) {
        Object value = combo.isEditable()
                ? combo.getEditor().getItem()
                : combo.getSelectedItem();
        return value == null ? "" : value.toString().trim();
    }

    private Animal getAnimalFromForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String species = comboText(speciesBox);
        String age = ageField.getText().trim();
        String habitat = habitatField.getText().trim();
        String food = comboText(foodBox);
        String health = comboText(healthBox);

        if (id.isEmpty() || name.isEmpty() || species.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Animal ID, Animal Name and Species.");
            return null;
        }

        if (age.isEmpty()) age = "Not specified";
        if (habitat.isEmpty()) habitat = "Not specified";
        if (food.isEmpty()) food = "Not specified";
        if (health.isEmpty()) health = "Not specified";

        return new Animal(id, name, species, age, habitat, food, health);
    }

    private boolean idAlreadyExists(String id, int exceptRow) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (i != exceptRow &&
                    model.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private void saveAnimal() {
        Animal a = getAnimalFromForm();
        if (a == null) return;

        if (idAlreadyExists(a.id, -1)) {
            JOptionPane.showMessageDialog(this,
                    "This Animal ID already exists. Please use a unique ID.");
            return;
        }

        String sql = "INSERT INTO animals "
                + "(id, name, species, age, habitat, food, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, Integer.parseInt(a.id));
                pst.setString(2, a.name);
                pst.setString(3, a.species);
                pst.setString(4, a.age);
                pst.setString(5, a.habitat);
                pst.setString(6, a.food);
                pst.setString(7, a.health);
                pst.executeUpdate();
            }

            model.addRow(new Object[]{
                a.id, a.name, a.species, a.age,
                a.habitat, a.food, a.health
            });

            JOptionPane.showMessageDialog(this,
                    "Animal record saved successfully in database!");
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Animal ID must be a number because database ID is INT.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + e.getMessage());
        }
    }

    private void updateAnimal() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an animal record first.");
            return;
        }

        Animal a = getAnimalFromForm();
        if (a == null) return;

        if (idAlreadyExists(a.id, row)) {
            JOptionPane.showMessageDialog(this, "This Animal ID already exists.");
            return;
        }

        String oldId = model.getValueAt(row, 0).toString();
        String sql = "UPDATE animals SET id=?, name=?, species=?, age=?, "
                + "habitat=?, food=?, status=? WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, Integer.parseInt(a.id));
                pst.setString(2, a.name);
                pst.setString(3, a.species);
                pst.setString(4, a.age);
                pst.setString(5, a.habitat);
                pst.setString(6, a.food);
                pst.setString(7, a.health);
                pst.setInt(8, Integer.parseInt(oldId));
                pst.executeUpdate();
            }

            model.setValueAt(a.id, row, 0);
            model.setValueAt(a.name, row, 1);
            model.setValueAt(a.species, row, 2);
            model.setValueAt(a.age, row, 3);
            model.setValueAt(a.habitat, row, 4);
            model.setValueAt(a.food, row, 5);
            model.setValueAt(a.health, row, 6);

            updateAnimalInCollections(a);
            JOptionPane.showMessageDialog(this,
                    "Animal record updated successfully in database!");
            refreshStackDisplay();
            refreshQueueCount();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Animal ID must be a number because database ID is INT.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + e.getMessage());
        }
    }

    private void updateAnimalInCollections(Animal updated) {
        Deque<Animal> newStack = new ArrayDeque<>();
        for (Animal a : animalStack) {
            newStack.addLast(a.id.equalsIgnoreCase(updated.id) ? updated : a);
        }
        animalStack.clear();
        animalStack.addAll(newStack);

        Queue<Animal> newQueue = new ArrayDeque<>();
        for (Animal a : animalQueue) {
            newQueue.offer(a.id.equalsIgnoreCase(updated.id) ? updated : a);
        }
        animalQueue.clear();
        animalQueue.addAll(newQueue);
    }

    private void deleteAnimal() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an animal record first.");
            return;
        }

        String id = model.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this animal record and remove it from Stack / Queue?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM animals WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, Integer.parseInt(id));
                pst.executeUpdate();
            }

            model.removeRow(row);
            removeFromStack(id);
            removeFromQueue(id);
            refreshStackDisplay();
            refreshQueueCount();
            clearFields();

            JOptionPane.showMessageDialog(this,
                    "Animal record deleted from database.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + e.getMessage());
        }
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        idField.setText(model.getValueAt(row, 0).toString());
        nameField.setText(model.getValueAt(row, 1).toString());
        setComboValue(speciesBox, model.getValueAt(row, 2).toString());
        ageField.setText(model.getValueAt(row, 3).toString());
        habitatField.setText(model.getValueAt(row, 4).toString());
        setComboValue(foodBox, model.getValueAt(row, 5).toString());
        setComboValue(healthBox, model.getValueAt(row, 6).toString());
    }

    private void setComboValue(JComboBox<String> combo, String value) {
        combo.setSelectedItem(value);
        if (combo.isEditable()) combo.getEditor().setItem(value);
    }

    private Animal getSelectedTableAnimal() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a saved animal from the table first.");
            return null;
        }

        return new Animal(
                model.getValueAt(row, 0).toString(),
                model.getValueAt(row, 1).toString(),
                model.getValueAt(row, 2).toString(),
                model.getValueAt(row, 3).toString(),
                model.getValueAt(row, 4).toString(),
                model.getValueAt(row, 5).toString(),
                model.getValueAt(row, 6).toString()
        );
    }

    private void pushSelectedAnimal() {
        Animal a = getSelectedTableAnimal();
        if (a == null) return;

        if (isInStack(a.id)) {
            JOptionPane.showMessageDialog(this,
                    "This animal is already in the Stack.");
            return;
        }

        animalStack.push(a);
        refreshStackDisplay();
        JOptionPane.showMessageDialog(this,
                "PUSH successful!\nAdded to Stack TOP: " + a);
    }

    private boolean isInStack(String id) {
        for (Animal a : animalStack) {
            if (a.id.equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    private void popStack() {
        if (animalStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Stack is empty!");
            return;
        }

        Animal removed = animalStack.pop();
        refreshStackDisplay();
        JOptionPane.showMessageDialog(this,
                "POP successful!\nRemoved from Stack TOP: " + removed
                + "\nThe animal remains in the main records table.");
    }

    private void peekStack() {
        if (animalStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Stack is empty!");
            return;
        }

        JOptionPane.showMessageDialog(this, "TOP animal:\n" + animalStack.peek());
    }

    private void refreshStackDisplay() {
        stackDisplay.removeAll();

        if (animalStack.isEmpty()) {
            JLabel empty = new JLabel("Stack is empty", JLabel.CENTER);
            empty.setForeground(Color.WHITE);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            stackDisplay.add(Box.createVerticalStrut(15));
            stackDisplay.add(empty);
        } else {
            int position = 1;
            for (Animal a : animalStack) {
                JPanel card = new JPanel(new BorderLayout(4, 3));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
                card.setBackground(position == 1
                        ? new Color(76, 125, 83) : new Color(38, 88, 64));
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(224, 190, 119)),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));

                JLabel top = new JLabel(
                        (position == 1 ? "TOP  |  " : "#" + position + "  |  ")
                                + a.name);
                top.setForeground(Color.WHITE);
                top.setFont(new Font("Arial", Font.BOLD, 12));

                JLabel detail = new JLabel(a.id + "  •  " + a.species);
                detail.setForeground(new Color(235, 235, 220));
                detail.setFont(new Font("Arial", Font.PLAIN, 11));

                card.add(top, BorderLayout.NORTH);
                card.add(detail, BorderLayout.CENTER);
                card.setAlignmentX(Component.CENTER_ALIGNMENT);

                stackDisplay.add(card);
                stackDisplay.add(Box.createVerticalStrut(6));
                position++;
            }
        }

        stackCountLabel.setText("Animals in Stack: " + animalStack.size());
        stackDisplay.revalidate();
        stackDisplay.repaint();
    }

    private void removeFromStack(String id) {
        Iterator<Animal> it = animalStack.iterator();
        while (it.hasNext()) {
            if (it.next().id.equalsIgnoreCase(id)) it.remove();
        }
    }

    private void enqueueSelectedAnimal() {
        Animal a = getSelectedTableAnimal();
        if (a == null) return;

        if (isInQueue(a.id)) {
            JOptionPane.showMessageDialog(this,
                    "This animal is already waiting in the Rescue Queue.");
            return;
        }

        animalQueue.offer(a);
        refreshQueueCount();
        JOptionPane.showMessageDialog(this,
                "ENQUEUE successful!\nAdded to the end of Rescue Queue: " + a);
    }

    private boolean isInQueue(String id) {
        for (Animal a : animalQueue) {
            if (a.id.equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    private void dequeueAnimal() {
        if (animalQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Rescue Queue is empty!");
            return;
        }

        Animal next = animalQueue.poll();
        refreshQueueCount();
        JOptionPane.showMessageDialog(this,
                "DEQUEUE successful!\nNext request processed: " + next);
    }

    private void peekQueue() {
        if (animalQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Rescue Queue is empty!");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "NEXT rescue request:\n" + animalQueue.peek());
    }

    private void displayQueue() {
        if (animalQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Rescue Queue is empty!");
            return;
        }

        StringBuilder text = new StringBuilder(
                "RESCUE QUEUE (FRONT -> REAR)\n\n");
        int number = 1;
        for (Animal a : animalQueue) {
            text.append(number++).append(". ").append(a).append("\n");
        }
        JOptionPane.showMessageDialog(this, text.toString());
    }

    private void refreshQueueCount() {
        queueCountLabel.setText("Waiting: " + animalQueue.size());
    }

    private void removeFromQueue(String id) {
        Iterator<Animal> it = animalQueue.iterator();
        while (it.hasNext()) {
            if (it.next().id.equalsIgnoreCase(id)) it.remove();
        }
    }

    private void loadAnimalsFromDatabase() {
        String sql = "SELECT id, name, species, age, habitat, food, status "
                + "FROM animals ORDER BY id";

        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this,
                        "Database connection failed. Animal records could not be loaded.");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("species"),
                        rs.getString("age"),
                        rs.getString("habitat"),
                        rs.getString("food"),
                        rs.getString("status")
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load animals from database: " + e.getMessage());
        }
    }

    private void searchAnimals() {
        String query = searchField.getText().trim().toLowerCase();

        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter an Animal ID, Name or Species to search.");
            return;
        }

        table.clearSelection();
        for (int row = 0; row < model.getRowCount(); row++) {
            for (int col = 0; col <= 2; col++) {
                String value = model.getValueAt(row, col).toString().toLowerCase();
                if (value.contains(query)) {
                    table.setRowSelectionInterval(row, row);
                    table.scrollRectToVisible(table.getCellRect(row, 0, true));
                    return;
                }
            }
        }

        JOptionPane.showMessageDialog(this, "No matching animal found.");
    }

    private void showAllAnimals() {
        searchField.setText("");
        table.clearSelection();
        table.repaint();
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        habitatField.setText("");
        setComboValue(speciesBox, "Elephant");
        setComboValue(foodBox, "Herbivore");
        setComboValue(healthBox, "Healthy");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new AnimalInformation().setVisible(true));
    }
}

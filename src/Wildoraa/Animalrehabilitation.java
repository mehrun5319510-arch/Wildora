


package Wildoraa;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class Animalrehabilitation extends JFrame {

    private static final Color BG = new Color(239,246,240);
    private static final Color GREEN = new Color(24,75,53);
    private static final Color GREEN2 = new Color(42,112,78);
    private static final Color INK = new Color(35,54,44);
    private static final Color MUTED = new Color(111,130,117);
    private static final Color WHITE = Color.WHITE;

    private final List<RehabAnimal> animals = new ArrayList<>();
    private final SinglyAnimalList animalChain = new SinglyAnimalList();

    private final Queue<String> treatmentQueue = new ArrayDeque<>();

    private final PriorityQueue<RehabAnimal> emergencyQueue =
        new PriorityQueue<>(
            Comparator.comparingInt(
                (RehabAnimal a) -> a.priority
            ).reversed()
        );

    private final Stack<RehabAnimal> undoStack = new Stack<>();

    private final DoublyHistory history = new DoublyHistory();
    private final CircularCaretakers caretakers = new CircularCaretakers();

    private DefaultTableModel tableModel;
    private JTable table;

    private JTextField idField, nameField, speciesField,
        conditionField, caretakerField, notesField;

    private JComboBox<String> priorityBox, statusBox;

    private JLabel totalValue, recoveryValue,
        urgentValue, queueValue, messageLabel;

    public Animalrehabilitation() {

        setTitle("WILDORA | Animal Rehabilitation Center");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setSize(1250,800);
        setMinimumSize(new Dimension(1050,650));
        setLocationRelativeTo(null);

        caretakers.add("Ayesha Khan");
        caretakers.add("Usman Ali");
        caretakers.add("Sara Ahmed");

        buildUI();
        loadRecords();
        refreshTable();
    }

    // ================= MAIN UI =================

    private void buildUI() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        // SIDEBAR

        JPanel sidebar = new JPanel();
        sidebar.setBackground(GREEN);
        sidebar.setPreferredSize(new Dimension(215,0));
        sidebar.setBorder(new EmptyBorder(25,18,20,18));
        sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("WILDORA");
        brand.setForeground(WHITE);
        brand.setFont(new Font("SansSerif",Font.BOLD,25));

        JLabel sub = new JLabel("WILDLIFE CARE");
        sub.setForeground(new Color(184,214,192));

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(35));

        addNavLabel(sidebar,"OVERVIEW");
        addNavLabel(sidebar,"Animal Rehabilitation");
        addNavLabel(sidebar,"Medical Assessment");
        addNavLabel(sidebar,"Treatment Queue");
        addNavLabel(sidebar,"Recovery Records");

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
            "<html>WILDLIFE RESCUE<br>& REHABILITATION</html>"
        );
        footer.setForeground(new Color(184,214,192));
        sidebar.add(footer);

        root.add(sidebar,BorderLayout.WEST);

        // MAIN

        JPanel main = new JPanel(new BorderLayout(15,15));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(22,22,20,22));

        root.add(main,BorderLayout.CENTER);

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles,BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Animal Rehabilitation Center");
        title.setFont(new Font("SansSerif",Font.BOLD,26));
        title.setForeground(INK);

        JLabel subtitle = new JLabel(
            "Monitor treatment, care assignments and recovery progress."
        );
        subtitle.setForeground(MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(6));
        titles.add(subtitle);

        JButton back = button("BACK TO DASHBOARD",GREEN);
        back.addActionListener(e -> {

            new Dashboard().setVisible(true);
            dispose();

        });

        JButton monitor = button("DATA STRUCTURE MONITOR",GREEN2);
        monitor.addActionListener(e -> showMonitor());

        JPanel headerButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT,7,0)
        );
        headerButtons.setOpaque(false);

        headerButtons.add(back);
        headerButtons.add(monitor);

        header.add(titles,BorderLayout.WEST);
        header.add(headerButtons,BorderLayout.EAST);

        main.add(header,BorderLayout.NORTH);

        // CENTER

        JPanel center = new JPanel(new BorderLayout(12,12));
        center.setOpaque(false);

        // STATISTICS

        JPanel stats = new JPanel(new GridLayout(1,4,10,0));
        stats.setOpaque(false);

        totalValue = addStat(stats,"IN REHABILITATION","0","Registered cases");
        recoveryValue = addStat(stats,"RECOVERING","0","Progress in care");
        urgentValue = addStat(stats,"URGENT CASES","0","High priority");
        queueValue = addStat(stats,"TREATMENT QUEUE","0","Waiting cases");

        // CONTENT

        JPanel content = new JPanel(new BorderLayout(12,0));
        content.setOpaque(false);

        JPanel formPanel = createForm();

        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setPreferredSize(new Dimension(310,0));
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(18);

        content.add(formScroll,BorderLayout.WEST);
        content.add(createRecordsPanel(),BorderLayout.CENTER);

        center.add(stats,BorderLayout.NORTH);
        center.add(content,BorderLayout.CENTER);

        main.add(center,BorderLayout.CENTER);

        messageLabel = new JLabel("  Ready. Add a rehabilitation case to begin.");
        messageLabel.setForeground(GREEN2);
        messageLabel.setFont(new Font("SansSerif",Font.PLAIN,12));

        main.add(messageLabel,BorderLayout.SOUTH);
    }

    private void addNavLabel(JPanel panel,String text) {

        JLabel label = new JLabel(text);

        label.setForeground(
            text.equals("Animal Rehabilitation")
                ? WHITE : new Color(191,211,196)
        );

        label.setFont(new Font(
            "SansSerif",
            text.equals("Animal Rehabilitation") ? Font.BOLD : Font.PLAIN,
            13
        ));

        label.setBorder(new EmptyBorder(11,8,11,5));
        panel.add(label);
    }

    // ================= STAT CARDS =================

    private JLabel addStat(
        JPanel panel,String heading,String value,String hint
    ) {

        JPanel card = cardPanel();
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));

        JLabel h = new JLabel(heading);
        h.setForeground(MUTED);
        h.setFont(new Font("SansSerif",Font.BOLD,10));

        JLabel v = new JLabel(value);
        v.setForeground(GREEN);
        v.setFont(new Font("SansSerif",Font.BOLD,25));

        JLabel small = new JLabel(hint);
        small.setForeground(MUTED);

        card.add(h);
        card.add(Box.createVerticalStrut(7));
        card.add(v);
        card.add(small);

        panel.add(card);

        return v;
    }

    // ================= FORM =================

    private JPanel createForm() {

        JPanel card = cardPanel();
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));

        card.add(sectionTitle("New Rehabilitation Case"));
        card.add(Box.createVerticalStrut(15));

        idField = field("e.g. RH-101");
        nameField = field("Animal name");
        speciesField = field("Species");
        conditionField = field("Medical condition");
        caretakerField = field("Caretaker name");
        notesField = field("Treatment note");

        priorityBox = new JComboBox<>(
            new String[]{"Normal","High","Critical"}
        );

        statusBox = new JComboBox<>(
            new String[]{
                "Admitted",
                "Under Treatment",
                "Recovering",
                "Ready for Release"
            }
        );

        addField(card,"CASE ID",idField);
        addField(card,"ANIMAL NAME",nameField);
        addField(card,"SPECIES",speciesField);
        addField(card,"MEDICAL CONDITION",conditionField);
        addField(card,"CARETAKER",caretakerField);
        addField(card,"PRIORITY",priorityBox);
        addField(card,"RECOVERY STATUS",statusBox);
        addField(card,"TREATMENT NOTE",notesField);

        addFormButton(card,"ADD CASE",GREEN, e -> addAnimal());

        addFormButton(card,"SAVE RECORDS",GREEN2, e -> saveRecords(true));

        addFormButton(card,"CLEAR FORM",new Color(104,125,111),
            e -> clearForm());

        addFormButton(card,"CLEAR ALL RECORDS",
            new Color(160,55,55),e -> clearAllRecords());

        return card;
    }

    private void addFormButton(
        JPanel panel,String name,Color color,
        java.awt.event.ActionListener action
    ) {

        JButton b = button(name,color);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        b.addActionListener(action);

        panel.add(Box.createVerticalStrut(8));
        panel.add(b);
    }

    // ================= RECORDS TABLE =================

    private JPanel createRecordsPanel() {

        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0,10));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        top.add(sectionTitle("Rehabilitation Records"),BorderLayout.WEST);

        JButton search = button("SEARCH",GREEN2);
        search.addActionListener(e -> searchAnimal());

        top.add(search,BorderLayout.EAST);
        panel.add(top,BorderLayout.NORTH);

        String[] cols = {
            "Case ID","Animal","Species",
            "Condition","Caretaker","Priority","Status"
        };

        tableModel = new DefaultTableModel(cols,0) {

            @Override
            public boolean isCellEditable(int r,int c) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif",Font.PLAIN,12));
        table.setForeground(INK);
        table.setSelectionBackground(new Color(218,237,222));

        table.getTableHeader().setBackground(new Color(241,247,242));
        table.getTableHeader().setForeground(GREEN);

        JScrollPane scroll = new JScrollPane(table);

        panel.add(scroll,BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(0,2,7,7));
        actions.setOpaque(false);

        addAction(actions,"UPDATE STATUS",() -> updateStatus());
        addAction(actions,"TREATMENT QUEUE",() -> enqueueSelected());
        addAction(actions,"NEXT TREATMENT",() -> processNextTreatment());
        addAction(actions,"EMERGENCY VIEW",() -> showNextEmergency());
        addAction(actions,"UNDO LAST ADD",() -> undoLastAdd());
        addAction(actions,"SORT BY PRIORITY",() -> sortByPriority());
        addAction(actions,"BINARY ID SEARCH",() -> binarySearchById());

        panel.add(actions,BorderLayout.SOUTH);

        return panel;
    }

    // ================= DESIGN =================

    private JPanel cardPanel() {

        JPanel p = new JPanel();

        p.setBackground(WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(220,232,222)),
            new EmptyBorder(14,14,14,14)
        ));

        return p;
    }

    private JLabel sectionTitle(String text) {

        JLabel l = new JLabel(text);
        l.setForeground(INK);
        l.setFont(new Font("SansSerif",Font.BOLD,16));

        return l;
    }

    private JTextField field(String hint) {

        JTextField f = new JTextField();

        f.setFont(new Font("SansSerif",Font.PLAIN,12));
        f.setForeground(INK);
        f.setToolTipText(hint);

        f.setBorder(new CompoundBorder(
            new LineBorder(new Color(214,226,216)),
            new EmptyBorder(8,9,8,9)
        ));

        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,34));

        return f;
    }

    private void addField(JPanel p,String label,JComponent input) {

        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(new Font("SansSerif",Font.BOLD,9));

        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        input.setMaximumSize(new Dimension(Integer.MAX_VALUE,34));

        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(input);
        p.add(Box.createVerticalStrut(8));
    }

    private JButton button(String text,Color color) {

        JButton b = new JButton(text);

        b.setFont(new Font("SansSerif",Font.BOLD,10));
        b.setForeground(WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10,10,10,10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return b;
    }

    private void addAction(JPanel panel,String name,Runnable action) {

        JButton b = button(name,new Color(231,241,233));
        b.setForeground(GREEN);

        b.addActionListener(e -> action.run());

        panel.add(b);
    }

    // ================= ADD CASE =================

    private void addAnimal() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String species = speciesField.getText().trim();

        if(id.isEmpty() || name.isEmpty() || species.isEmpty()) {

            message("Please enter Case ID, Animal Name and Species.");
            return;
        }

        if(findById(id) != null) {

            message("Case ID already exists.");
            return;
        }

        int priority = priorityBox.getSelectedIndex()+1;

        RehabAnimal a = new RehabAnimal(
            id,name,species,
            conditionField.getText().trim(),
            caretakerField.getText().trim(),
            priority,
            (String)statusBox.getSelectedItem(),
            notesField.getText().trim(),
            LocalDate.now().toString()
        );

        animals.add(a);
        animalChain.add(a);
        undoStack.push(a);
        history.add("Added case "+id);

        if(priority >= 2) {
            emergencyQueue.offer(a);
        }

        refreshTable();
        clearForm();
        saveRecords(false);

        message("Animal rehabilitation case added successfully.");
    }

    // ================= CLEAR FORM =================

    private void clearForm() {

        idField.setText("");
        nameField.setText("");
        speciesField.setText("");
        conditionField.setText("");
        caretakerField.setText("");
        notesField.setText("");

        priorityBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);

        message("Form cleared.");
    }

    // ================= CLEAR ALL =================

    private void clearAllRecords() {

        if(animals.isEmpty()) {
            message("No records available.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete all rehabilitation records?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if(choice == JOptionPane.YES_OPTION) {

            animals.clear();
            animalChain.clear();
            treatmentQueue.clear();
            emergencyQueue.clear();
            undoStack.clear();

            history.add("All rehabilitation records cleared.");

            refreshTable();
            saveRecords(false);

            message("All records deleted successfully.");
        }
    }

    // ================= TABLE REFRESH =================

    private void refreshTable() {

        if(tableModel == null) return;

        tableModel.setRowCount(0);

        int recovering = 0;
        int urgent = 0;

        for(RehabAnimal a:animals) {

            tableModel.addRow(new Object[]{
                a.id,a.name,a.species,
                a.condition,a.caretaker,
                priorityName(a.priority),a.status
            });

            if(a.status.equals("Recovering")) recovering++;
            if(a.priority >= 2) urgent++;
        }

        totalValue.setText(""+animals.size());
        recoveryValue.setText(""+recovering);
        urgentValue.setText(""+urgent);
        queueValue.setText(""+treatmentQueue.size());
    }

    // ================= FIND ANIMAL =================

    private RehabAnimal findById(String id) {

        for(RehabAnimal a:animals) {
            if(a.id.equalsIgnoreCase(id)) return a;
        }

        return null;
    }

    // ================= SEARCH =================

    private void searchAnimal() {

        String q = JOptionPane.showInputDialog(
            this,"Enter Case ID, animal name or species:"
        );

        if(q == null || q.trim().isEmpty()) return;

        List<RehabAnimal> matches = new ArrayList<>();
        int checks = 0;

        for(RehabAnimal a:animals) {

            checks++;

            if(a.id.equalsIgnoreCase(q.trim())
                || a.name.toLowerCase().contains(q.trim().toLowerCase())
                || a.species.toLowerCase().contains(q.trim().toLowerCase())) {

                matches.add(a);
            }
        }

        JOptionPane.showMessageDialog(
            this,
            matches.isEmpty()
                ? "No matching animal found."
                : describe(matches)+"\nRecords checked: "+checks,
            "Linear Search",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String describe(List<RehabAnimal> list) {

        StringBuilder s = new StringBuilder();

        for(RehabAnimal a:list) {

            s.append(a.id).append(" - ")
                .append(a.name).append(" (")
                .append(a.status).append(")\n");
        }

        return s.toString();
    }

    // ================= TREATMENT QUEUE =================

    private void enqueueSelected() {

        RehabAnimal a = selectedAnimal();

        if(a == null) return;

        if(treatmentQueue.contains(a.id)) {

            message("Animal is already in treatment queue.");
            return;
        }

        treatmentQueue.offer(a.id);

        refreshTable();

        message(a.name+" added to treatment queue.");
    }

    private void processNextTreatment() {

        String id = treatmentQueue.poll();

        if(id == null) {

            message("Treatment queue is empty.");
            return;
        }

        RehabAnimal a = findById(id);

        if(a != null) {

            a.status = "Under Treatment";

            a.note += (a.note.isEmpty()?"":" | ")
                +"Treatment started "+LocalDate.now();

            history.add("Treatment started for "+id);
        }

        refreshTable();
        saveRecords(false);

        message("Next treatment processed: "+id);
    }

    // ================= EMERGENCY =================

    private void showNextEmergency() {

        while(!emergencyQueue.isEmpty()
            && findById(emergencyQueue.peek().id)==null) {

            emergencyQueue.poll();
        }

        RehabAnimal a = emergencyQueue.peek();

        if(a == null) {

            JOptionPane.showMessageDialog(
                this,"No urgent cases available."
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Animal: "+a.name+
                "\nSpecies: "+a.species+
                "\nPriority: "+priorityName(a.priority)+
                "\nCondition: "+a.condition,
                "Emergency Priority",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ================= UPDATE STATUS =================

    private void updateStatus() {

        RehabAnimal a = selectedAnimal();

        if(a == null) return;

        String[] states = {
            "Admitted",
            "Under Treatment",
            "Recovering",
            "Ready for Release"
        };

        String s = (String)JOptionPane.showInputDialog(
            this,
            "Select new recovery status:",
            "Update Status",
            JOptionPane.PLAIN_MESSAGE,
            null,
            states,
            a.status
        );

        if(s != null) {

            a.status = s;

            history.add("Updated "+a.id+" status to "+s);

            refreshTable();
            saveRecords(false);

            message("Status updated successfully.");
        }
    }

    // ================= BINARY SEARCH =================

    private void binarySearchById() {

        String key = JOptionPane.showInputDialog(
            this,"Enter exact Case ID:"
        );

        if(key == null || key.trim().isEmpty()) return;

        RehabAnimal[] data = animals.toArray(new RehabAnimal[0]);

        Arrays.sort(data,
            Comparator.comparing(a -> a.id.toLowerCase())
        );

        int low = 0;
        int high = data.length-1;
        int steps = 0;
        int found = -1;

        StringBuilder trace = new StringBuilder();

        while(low <= high) {

            int mid = (low+high)/2;
            steps++;

            int cmp = data[mid].id.compareToIgnoreCase(key.trim());

            trace.append("Step ").append(steps)
                .append(": checking ")
                .append(data[mid].id).append("\n");

            if(cmp == 0) {

                found = mid;
                break;

            } else if(cmp < 0) {

                low = mid+1;

            } else {

                high = mid-1;
            }
        }

        trace.append("\nComparisons: ").append(steps);

        if(found >= 0) {

            trace.append("\nFound: ").append(data[found].name)
                .append("\nSpecies: ").append(data[found].species)
                .append("\nStatus: ").append(data[found].status);

        } else {

            trace.append("\nCase ID not found.");
        }

        JTextArea area = new JTextArea(trace.toString(),12,40);
        area.setEditable(false);

        JOptionPane.showMessageDialog(
            this,new JScrollPane(area),"Binary Search",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= SORTING =================

    private void sortByPriority() {

        animals.sort(
            Comparator.comparingInt(
                (RehabAnimal a) -> a.priority
            ).reversed()
        );

        refreshTable();

        message("Sorted by priority: Critical, High, Normal.");
    }

    // ================= STACK UNDO =================

    private void undoLastAdd() {

        if(undoStack.isEmpty()) {

            message("No recent Add action available to undo.");
            return;
        }

        RehabAnimal last = undoStack.pop();

        animals.remove(last);
        animalChain.remove(last.id);

        treatmentQueue.remove(last.id);
        emergencyQueue.remove(last);

        history.add("Undid addition of "+last.id);

        refreshTable();
        saveRecords(false);

        message("Last added case removed.");
    }

    // ================= SELECTED ANIMAL =================

    private RehabAnimal selectedAnimal() {

        int row = table.getSelectedRow();

        if(row < 0) {

            message("Please select an animal from the table first.");
            return null;
        }

        row = table.convertRowIndexToModel(row);

        String id = String.valueOf(tableModel.getValueAt(row,0));

        return findById(id);
    }

    // ================= DATA STRUCTURE MONITOR =================

    private void showMonitor() {

        StringBuilder s = new StringBuilder();

        s.append("WILDORA DATA STRUCTURE MONITOR\n\n");

        s.append("ArrayList: ")
            .append(animals.size()).append(" records\n");

        s.append("Singly Linked List: ")
            .append(animalChain.size).append(" nodes\n");

        s.append("Queue: ")
            .append(treatmentQueue.size()).append(" waiting cases\n");

        s.append("Priority Queue: ")
            .append(emergencyQueue.size()).append(" urgent cases\n");

        s.append("Stack: ")
            .append(undoStack.size()).append(" undo items\n");

        s.append("Doubly Linked List: ")
            .append(history.size).append(" events\n");

        s.append("Circular Linked List: ")
            .append(caretakers.count).append(" caretakers\n");

        s.append("\nNext caretaker: ").append(caretakers.next());

        s.append("\n\nRecent activity:\n")
            .append(history.recent(6));

        s.append("\nArray traversal:\n");

        for(RehabAnimal a:animals) {
            s.append(a.id).append(" -> ");
        }

        s.append("END");

        JTextArea area = new JTextArea(s.toString(),20,45);
        area.setEditable(false);

        JOptionPane.showMessageDialog(
            this,new JScrollPane(area),
            "Data Structure Monitor",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= COMMON =================

    private String priorityName(int p) {

        if(p==3) return "Critical";
        if(p==2) return "High";

        return "Normal";
    }

    private void message(String text) {

        messageLabel.setText("  "+text);
    }

    // ================= FILE SAVE =================

    private File dataFile() {

        return new File(
            System.getProperty("user.dir"),
            "wildora_rehabilitation.dat"
        );
    }

    private void saveRecords(boolean showDialog) {

        try(ObjectOutputStream out = new ObjectOutputStream(
            new FileOutputStream(dataFile()))) {

            out.writeObject(new ArrayList<>(animals));

            if(showDialog) {

                JOptionPane.showMessageDialog(
                    this,
                    animals.size()+" records saved successfully.",
                    "Save Records",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch(IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Save Error: "+ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= LOAD RECORDS =================

    @SuppressWarnings("unchecked")
    private void loadRecords() {

        File file = dataFile();

        if(!file.exists()) return;

        try(ObjectInputStream in = new ObjectInputStream(
            new FileInputStream(file))) {

            Object stored = in.readObject();

            if(stored instanceof ArrayList<?>) {

                animals.clear();

                animals.addAll((ArrayList<RehabAnimal>)stored);

                animalChain.clear();
                emergencyQueue.clear();
                undoStack.clear();

                for(RehabAnimal a:animals) {

                    animalChain.add(a);

                    if(a.priority >= 2) {
                        emergencyQueue.offer(a);
                    }
                }

                history.add("Loaded saved rehabilitation records.");
            }

        } catch(Exception ex) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load records: "+ex.getMessage()
            );
        }
    }

    // ================= ANIMAL CLASS =================

    private static class RehabAnimal implements Serializable {

        private static final long serialVersionUID = 1L;

        String id,name,species,condition,caretaker;
        String status,note,admitted;

        int priority;

        RehabAnimal(
            String id,String name,String species,
            String condition,String caretaker,
            int priority,String status,String note,String admitted
        ) {

            this.id=id;
            this.name=name;
            this.species=species;
            this.condition=condition;
            this.caretaker=caretaker;
            this.priority=priority;
            this.status=status;
            this.note=note;
            this.admitted=admitted;
        }
    }

    // ================= SINGLY LINKED LIST =================

    private static class SinglyAnimalList {

        private static class Node {

            RehabAnimal data;
            Node next;

            Node(RehabAnimal a) {
                data=a;
            }
        }

        Node head,tail;
        int size=0;

        void add(RehabAnimal a) {

            Node n = new Node(a);

            if(head==null) {
                head=tail=n;
            } else {
                tail.next=n;
                tail=n;
            }

            size++;
        }

        void remove(String id) {

            Node prev=null;
            Node cur=head;

            while(cur!=null) {

                if(cur.data.id.equalsIgnoreCase(id)) {

                    if(prev==null) head=cur.next;
                    else prev.next=cur.next;

                    if(cur==tail) tail=prev;

                    size--;
                    return;
                }

                prev=cur;
                cur=cur.next;
            }
        }

        void clear() {

            head=tail=null;
            size=0;
        }
    }

    // ================= DOUBLY LINKED LIST =================

    private static class DoublyHistory {

        private static class Node {

            String value;
            Node prev,next;

            Node(String v) {
                value=v;
            }
        }

        Node head,tail;
        int size=0;

        void add(String value) {

            Node n=new Node(value);

            if(tail==null) {
                head=tail=n;
            } else {
                tail.next=n;
                n.prev=tail;
                tail=n;
            }

            size++;
        }

        String recent(int limit) {

            StringBuilder b=new StringBuilder();

            Node n=tail;
            int count=0;

            while(n!=null && count<limit) {

                b.append("- ").append(n.value).append("\n");

                n=n.prev;
                count++;
            }

            return b.length()==0 ? "No activity." : b.toString();
        }
    }

    // ================= CIRCULAR LINKED LIST =================

    private static class CircularCaretakers {

        private static class Node {

            String name;
            Node next;

            Node(String n) {
                name=n;
            }
        }

        Node current;
        int count=0;

        void add(String name) {

            Node n=new Node(name);

            if(current==null) {

                current=n;
                n.next=n;

            } else {

                Node tail=current;

                while(tail.next!=current) {
                    tail=tail.next;
                }

                tail.next=n;
                n.next=current;
            }

            count++;
        }

        String next() {

            if(current==null) return "No caretaker";

            String result=current.name;
            current=current.next;

            return result;
        }
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Animalrehabilitation().setVisible(true);
        });
    }
}

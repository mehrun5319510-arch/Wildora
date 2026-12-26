
package Wildoraa;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class Dashboard extends JFrame {

    CardLayout cardLayout;
    JPanel contentPanel;

    Color darkGreen = new Color(12, 39, 29);
    Color forestGreen = new Color(25, 66, 48);
    Color cardGreen = new Color(35, 77, 55);
    Color gold = new Color(221, 190, 125);
    Color cream = new Color(246, 243, 230);
    Color white = Color.WHITE;

    public Dashboard() {

        setTitle("WILDORA - Wildlife Rescue & Rehabilitation");
        setSize(1250, 800);
        setMinimumSize(new Dimension(1050, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(darkGreen);

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(darkGreen);
        header.setBorder(
            BorderFactory.createEmptyBorder(12, 28, 12, 28));

        JPanel logoPanel = new JPanel(new GridLayout(2, 1));
        logoPanel.setBackground(darkGreen);

        JLabel logo = new JLabel("W I L D O R A");
        logo.setFont(new Font("Serif", Font.BOLD, 34));
        logo.setForeground(gold);

        JLabel logoText = new JLabel(
            "WILDLIFE RESCUE & REHABILITATION");

        logoText.setFont(new Font("Arial", Font.BOLD, 10));
        logoText.setForeground(cream);

        logoPanel.add(logo);
        logoPanel.add(logoText);

        JLabel rightText = new JLabel(
            "PROTECT  •  RESCUE  •  REHABILITATE");

        rightText.setFont(new Font("Serif", Font.ITALIC, 16));
        rightText.setForeground(gold);

        header.add(logoPanel, BorderLayout.WEST);
        header.add(rightText, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        // CONTENT

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(darkGreen);

        contentPanel.add(createHomePanel(), "Home");

        main.add(contentPanel, BorderLayout.CENTER);

        // FOOTER

        JLabel footer = new JLabel(
            "Every Life Matters  |  Give Wildlife a Better Tomorrow",
            JLabel.CENTER);

        footer.setFont(new Font("Serif", Font.ITALIC, 15));
        footer.setForeground(gold);
        footer.setOpaque(true);
        footer.setBackground(new Color(8, 29, 22));
        footer.setBorder(
            BorderFactory.createEmptyBorder(10, 5, 10, 5));

        main.add(footer, BorderLayout.SOUTH);

        add(main);
        setVisible(true);
    }

    // HOME PANEL

    private JPanel createHomePanel() {

        JPanel home = new JPanel(new BorderLayout(0, 12));
        home.setBackground(darkGreen);

        home.setBorder(
            BorderFactory.createEmptyBorder(12, 20, 10, 20));

        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(forestGreen);

        hero.setBorder(
            BorderFactory.createEmptyBorder(16, 25, 16, 20));

        JPanel heroText = new JPanel(new GridLayout(2, 1, 0, 5));
        heroText.setBackground(forestGreen);

        JLabel welcome = new JLabel("WELCOME TO WILDORA");
        welcome.setFont(new Font("Serif", Font.BOLD, 32));
        welcome.setForeground(gold);

        JLabel description = new JLabel(
            "A home for wildlife. A hope for a better tomorrow.");

        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setForeground(cream);

        heroText.add(welcome);
        heroText.add(description);

        hero.add(heroText, BorderLayout.WEST);

        JLabel heroSymbol = new JLabel("WILDLIFE  &  NATURE");
        heroSymbol.setFont(new Font("Serif", Font.ITALIC, 17));
        heroSymbol.setForeground(gold);

        hero.add(heroSymbol, BorderLayout.EAST);

        home.add(hero, BorderLayout.NORTH);

        JLabel galleryHeading = new JLabel(
            "EXPLORE THE WILDLIFE", JLabel.CENTER);

        galleryHeading.setFont(new Font("Serif", Font.BOLD, 24));
        galleryHeading.setForeground(gold);

        galleryHeading.setBorder(
            BorderFactory.createEmptyBorder(5, 0, 8, 0));

        JPanel gallery = new JPanel(new GridLayout(1, 4, 14, 0));
        gallery.setBackground(darkGreen);

        gallery.setBorder(
            BorderFactory.createEmptyBorder(3, 2, 5, 2));

        addAnimal(gallery,
            "ELEPHANT",
            "/wildora/image/Elephant.jpg_1.png",
            "The gentle giant of the forest.",
            "Habitat: Forests and Grasslands",
            "Food: Herbivore");

        addAnimal(gallery,
            "TIGER",
            "/wildora/image/Tiger.jpg_1.png",
            "A powerful symbol of the wild.",
            "Habitat: Forests and Grasslands",
            "Food: Carnivore");

        addAnimal(gallery,
            "DEER",
            "/wildora/image/deer.jpg_1.png",
            "A graceful animal of nature.",
            "Habitat: Forests and Grasslands",
            "Food: Herbivore");

        addAnimal(gallery,
            "LION",
            "/wildora/image/lion.jpg.png",
            "The majestic king of the wild.",
            "Habitat: Grasslands and Savannas",
            "Food: Carnivore");

        JPanel galleryArea = new JPanel(new BorderLayout());
        galleryArea.setBackground(darkGreen);

        galleryArea.add(galleryHeading, BorderLayout.NORTH);
        galleryArea.add(gallery, BorderLayout.CENTER);

        home.add(galleryArea, BorderLayout.CENTER);

        // QUICK ACCESS

        JPanel quickSection = new JPanel(new BorderLayout(0, 8));
        quickSection.setBackground(darkGreen);

        JLabel quickHeading = new JLabel(
            "QUICK ACCESS", JLabel.CENTER);

        quickHeading.setFont(new Font("Arial", Font.BOLD, 14));
        quickHeading.setForeground(gold);

        quickSection.add(quickHeading, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(2, 4, 9, 7));
        buttons.setBackground(darkGreen);

        String[] buttonNames = {
            "Animal Information",
            "Rescue Management",
            "Animal Rehabilitation",
            "Wildlife Release Monitoring",
            "Wildlife Intelligence Analytics",
            "Home",
            "Logout"
        };

        for (String name : buttonNames) {
            addQuickButton(buttons, name);
        }

        quickSection.add(buttons, BorderLayout.CENTER);
        home.add(quickSection, BorderLayout.SOUTH);

        return home;
    }

    // ANIMAL CARDS

    private void addAnimal(
        JPanel gallery,
        String name,
        String path,
        String about,
        String habitat,
        String food
    ) {

        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setBackground(cardGreen);

        card.setBorder(
            BorderFactory.createLineBorder(gold, 1));

        JPanel imagePanel = new JPanel() {

            Image animalImage;

            {
                URL url = getClass().getResource(path);

                if (url != null) {
                    animalImage = new ImageIcon(url).getImage();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                if (animalImage != null) {

                    int iw = animalImage.getWidth(this);
                    int ih = animalImage.getHeight(this);

                    if (iw > 0 && ih > 0) {

                        double scale = Math.max(
                            (double) getWidth() / iw,
                            (double) getHeight() / ih);

                        int w = (int) (iw * scale);
                        int h = (int) (ih * scale);

                        int x = (getWidth() - w) / 2;
                        int y = (getHeight() - h) / 2;

                        g2.drawImage(
                            animalImage, x, y, w, h, this);
                    }

                } else {

                    g2.setColor(cream);
                    g2.setFont(new Font("Arial", Font.BOLD, 15));

                    String message = "Image Not Found";
                    FontMetrics fm = g2.getFontMetrics();

                    g2.drawString(
                        message,
                        (getWidth() - fm.stringWidth(message)) / 2,
                        getHeight() / 2);
                }

                g2.dispose();
            }
        };

        imagePanel.setPreferredSize(new Dimension(260, 205));
        imagePanel.setBackground(cardGreen);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(cardGreen);

        JLabel title = new JLabel(name);
        title.setFont(new Font("Serif", Font.BOLD, 21));
        title.setForeground(gold);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel aboutText = new JLabel(
            "<html><center>" + about + "</center></html>");

        aboutText.setFont(new Font("Arial", Font.PLAIN, 12));
        aboutText.setForeground(cream);
        aboutText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel habitatText = new JLabel(habitat);
        habitatText.setFont(new Font("Arial", Font.PLAIN, 11));
        habitatText.setForeground(white);
        habitatText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel foodText = new JLabel(food);
        foodText.setFont(new Font("Arial", Font.PLAIN, 11));
        foodText.setForeground(white);
        foodText.setAlignmentX(Component.CENTER_ALIGNMENT);

        details.setBorder(
            BorderFactory.createEmptyBorder(8, 5, 9, 5));

        details.add(title);
        details.add(Box.createVerticalStrut(5));
        details.add(aboutText);
        details.add(Box.createVerticalStrut(6));
        details.add(habitatText);
        details.add(foodText);

        card.add(imagePanel, BorderLayout.CENTER);
        card.add(details, BorderLayout.SOUTH);

        gallery.add(card);
    }

    // QUICK BUTTONS WITH CLASS CONNECTION

    private void addQuickButton(JPanel panel, String name) {

        JButton button = new JButton(name);

        button.setBackground(forestGreen);
        button.setForeground(white);
        button.setFont(new Font("Arial", Font.BOLD, 11));

        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createLineBorder(
                new Color(105, 145, 115), 1));

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(
            new java.awt.event.MouseAdapter() {

                public void mouseEntered(
                    java.awt.event.MouseEvent e) {

                    button.setBackground(cardGreen);
                    button.setForeground(gold);
                }

                public void mouseExited(
                    java.awt.event.MouseEvent e) {

                    button.setBackground(forestGreen);
                    button.setForeground(white);
                }
            });

        button.addActionListener(e -> {

            if (name.equals("Logout")) {

                int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "WILDORA LOGOUT",
                    JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    new LoginPage().setVisible(true);
                    this.dispose();
                }

            } else if (name.equals("Home")) {

                cardLayout.show(contentPanel, "Home");

            } else if (name.equals("Animal Information")) {

                new AnimalInformation().setVisible(true);
                this.dispose();

            } else if (name.equals("Rescue Management")) {

                new RescueManagement().setVisible(true);
                this.dispose();

            } else if (name.equals("Animal Rehabilitation")) {

                new Animalrehabilitation().setVisible(true);
                this.dispose();

            } else if (name.equals("Wildlife Release Monitoring")) {

                new WildlifeReleaseMonitoring().setVisible(true);
                this.dispose();

            } else if (name.equals("Wildlife Intelligence Analytics")) {

                new WildlifeIntelligenceAnalytics().setVisible(true);
                this.dispose();
            }
        });

        panel.add(button);
    }

    // MAIN

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Dashboard();
        });
    }
}



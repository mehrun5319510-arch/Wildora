
package Wildoraa;

import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {

    public LoginPage() {

        setTitle("Wildora - Wildlife Rescue");
        setSize(500, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(20, 55, 38));
        panel.setLayout(null);

        JLabel title = new JLabel("WILDORA");
        title.setBounds(155, 30, 200, 45);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        panel.add(title);

        JLabel email = new JLabel("Email Address");
        email.setBounds(90, 105, 130, 25);
        email.setForeground(Color.WHITE);
        panel.add(email);

        JTextField emailField = new JTextField();
        emailField.setBounds(90, 135, 300, 35);
        panel.add(emailField);

        JLabel password = new JLabel("Password");
        password.setBounds(90, 185, 130, 25);
        password.setForeground(Color.WHITE);
        panel.add(password);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(90, 215, 220, 35);
        panel.add(passwordField);

        JButton showHide = new JButton("Show");
        showHide.setBounds(315, 215, 75, 35);
        panel.add(showHide);

        showHide.addActionListener(e -> {
            if (passwordField.getEchoChar() != (char) 0) {
                passwordField.setEchoChar((char) 0);
                showHide.setText("Hide");
            } else {
                passwordField.setEchoChar('\u2022');
                showHide.setText("Show");
            }
        });

        JButton login = new JButton("LOGIN");
        login.setBounds(170, 285, 140, 40);
        panel.add(login);

        login.addActionListener(e -> {

            String emailInput = emailField.getText().trim();
            String passwordInput =
                new String(passwordField.getPassword());

            if (emailInput.equals("admin@wildora.com")
                && passwordInput.equals("Wildora123")) {

                JOptionPane.showMessageDialog(this,
                    "Login Successful!");

                // Login se Dashboard par jana
                new Dashboard().setVisible(true);
                this.dispose();

            } else {

                JOptionPane.showMessageDialog(this,
                    "Wrong Email or Password!");

            }
        });

        add(panel);
        setVisible(true);
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}

package com.grocery.ui;

import com.grocery.dao.UserDAO;
import com.grocery.model.User;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/** First screen: user enters username and password. */
public class LoginFrame extends JFrame {
    final JTextField txtUser = new JTextField(18);
    final JPasswordField txtPass = new JPasswordField(18);

    public LoginFrame() {
        super("Grocery Store Billing System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 10, 22, 10));
        JLabel title = new JLabel("FreshMart Grocery Store", SwingConstants.CENTER);
        title.setFont(UITheme.TITLE);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Billing System  |  Please login to continue", SwingConstants.CENTER);
        sub.setFont(UITheme.LABEL);
        sub.setForeground(new Color(220, 245, 230));
        header.add(title, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(label("Username"), g);
        g.gridx = 1; form.add(txtUser, g);
        g.gridx = 0; g.gridy = 1; form.add(label("Password"), g);
        g.gridx = 1; form.add(txtPass, g);
        g.gridx = 1; g.gridy = 2;
        var btnLogin = UITheme.button("  LOGIN  ", UITheme.PRIMARY);
        form.add(btnLogin, g);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        JLabel hint = new JLabel("Roles: Admin (all modules)  |  Cashier (billing only)");
        hint.setFont(new Font("DejaVu Sans", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        form.add(hint, g);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> doLogin());     // event handling
        txtPass.addActionListener(e -> doLogin());      // Enter key also logs in
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.BOLD);
        return l;
    }

    void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.",
                    "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User u = new UserDAO().login(user, pass);
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password!",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                new MainFrame(u).setVisible(true);
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

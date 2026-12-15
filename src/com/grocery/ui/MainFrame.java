package com.grocery.ui;

import com.grocery.model.User;
import com.grocery.util.ClockThread;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** Main window with header, side menu and CardLayout for the modules. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    final DashboardPanel dashboard;
    final ProductPanel productPanel;
    final BillingPanel billingPanel;
    final ReportPanel reportPanel;
    final JLabel lblClock = new JLabel();

    public MainFrame(User user) {
        super("Grocery Store Billing System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 700);
        setLocationRelativeTo(null);

        // ---------- Header ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel("FreshMart Grocery Store  -  Billing System");
        title.setFont(UITheme.TITLE);
        title.setForeground(Color.WHITE);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);
        JLabel lblUser = new JLabel("User: " + user.getFullName() + " (" + user.getRole() + ")");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(UITheme.BOLD);
        lblClock.setForeground(new Color(255, 236, 179));
        lblClock.setFont(UITheme.BOLD);
        right.add(lblUser);
        right.add(lblClock);
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        // ---------- Modules ----------
        dashboard    = new DashboardPanel();
        productPanel = new ProductPanel();
        billingPanel = new BillingPanel(user);
        reportPanel  = new ReportPanel();
        content.add(dashboard, "DASH");
        content.add(productPanel, "PRODUCTS");
        content.add(billingPanel, "BILLING");
        content.add(reportPanel, "REPORT");

        // ---------- Side menu ----------
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(UITheme.SIDEBAR);
        menu.setPreferredSize(new Dimension(190, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        JLabel m = new JLabel("MAIN MENU");
        m.setForeground(new Color(160, 175, 190));
        m.setFont(new Font("DejaVu Sans", Font.BOLD, 11));
        menu.add(m);
        menu.add(Box.createVerticalStrut(12));
        menu.add(menuButton("Dashboard", "DASH"));
        if (user.isAdmin()) {
            menu.add(menuButton("Products", "PRODUCTS"));     // only admin can edit stock
        }
        menu.add(menuButton("New Bill", "BILLING"));
        if (user.isAdmin()) {
            menu.add(menuButton("Sales Report", "REPORT"));
        }
        menu.add(Box.createVerticalGlue());
        JButton logout = UITheme.button("Logout", UITheme.DANGER);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(166, 38));
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        menu.add(logout);

        add(header, BorderLayout.NORTH);
        add(menu, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        new ClockThread(lblClock).start();     // live clock in a separate thread
        showCard("DASH");
    }

    private JButton menuButton(String text, String card) {
        JButton b = UITheme.button(text, UITheme.SIDEBAR);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(166, 40));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(52, 68, 84)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        b.addActionListener(e -> showCard(card));
        return b;
    }

    void showCard(String name) {
        if ("DASH".equals(name)) dashboard.refresh();
        if ("PRODUCTS".equals(name)) productPanel.loadTable("");
        if ("BILLING".equals(name)) billingPanel.reloadProducts();
        if ("REPORT".equals(name)) reportPanel.loadReport();
        cards.show(content, name);
    }
}

package com.grocery.ui;

import com.grocery.dao.BillDAO;
import com.grocery.dao.ProductDAO;
import com.grocery.model.Product;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

/** Home screen: summary cards and low-stock alert table. */
public class DashboardPanel extends JPanel {
    private final JLabel lblProducts = value();
    private final JLabel lblLow = value();
    private final JLabel lblBills = value();
    private final JLabel lblSales = value();
    private final DefaultTableModel lowModel =
            new DefaultTableModel(new String[] {"ID", "Product", "Category", "Stock Left"}, 0);

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);
        cards.add(card("Total Products", lblProducts, UITheme.PRIMARY));
        cards.add(card("Low Stock Items", lblLow, UITheme.DANGER));
        cards.add(card("Today's Bills", lblBills, new Color(41, 128, 185)));
        cards.add(card("Today's Sales (Rs.)", lblSales, UITheme.ACCENT));

        JTable table = new JTable(lowModel);
        UITheme.styleTable(table);
        JPanel lowPanel = new JPanel(new BorderLayout());
        lowPanel.setBackground(Color.WHITE);
        lowPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.DANGER),
                " Low Stock Alert (stock below 10) - reorder these items "));
        lowPanel.add(new JScrollPane(table));

        add(cards, BorderLayout.NORTH);
        add(lowPanel, BorderLayout.CENTER);
    }

    private static JLabel value() {
        JLabel l = new JLabel("0");
        l.setFont(new Font("DejaVu Sans", Font.BOLD, 30));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JPanel card(String title, JLabel value, Color bg) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bg);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);
        t.setFont(UITheme.BOLD);
        p.add(t, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        try {
            ProductDAO pdao = new ProductDAO();
            List<Product> all = pdao.getAllProducts();
            lblProducts.setText(String.valueOf(all.size()));
            lblLow.setText(String.valueOf(pdao.countLowStock()));
            double[] today = new BillDAO().getTodaySummary();
            lblBills.setText(String.valueOf((int) today[0]));
            lblSales.setText(String.format("%.2f", today[1]));
            lowModel.setRowCount(0);
            for (Product p : all) {
                if (p.isLowStock()) {
                    lowModel.addRow(new Object[] {p.getProductId(), p.getName(),
                            p.getCategory(), p.getStockQty() + " " + p.getUnit()});
                }
            }
        } catch (SQLException e) {
            lblProducts.setText("DB Error");
        }
    }
}

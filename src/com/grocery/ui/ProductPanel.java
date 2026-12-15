package com.grocery.ui;

import com.grocery.dao.ProductDAO;
import com.grocery.model.Product;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/** Admin screen to add, update, delete and search products. */
public class ProductPanel extends JPanel {
    private static final String[] CATEGORIES = {"Staples", "Pulses", "Oil & Ghee", "Spices",
            "Beverages", "Snacks", "Dairy", "Vegetables", "Personal Care", "Household"};

    final JTextField txtId = new JTextField(6);
    final JTextField txtName = new JTextField(18);
    final JComboBox<String> cmbCategory = new JComboBox<>(CATEGORIES);
    final JTextField txtPrice = new JTextField(8);
    final JComboBox<String> cmbGst = new JComboBox<>(new String[] {"0", "5", "12", "18"});
    final JTextField txtStock = new JTextField(6);
    final JTextField txtUnit = new JTextField(6);
    final JTextField txtSearch = new JTextField(20);
    final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Product Name", "Category", "Price (Rs.)", "GST %", "Stock", "Unit"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable table = new JTable(model);
    private final ProductDAO dao = new ProductDAO();

    public ProductPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        txtId.setEditable(false);

        // ----- form -----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder(" Product Details "));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.anchor = GridBagConstraints.WEST;
        addField(form, g, 0, 0, "Product ID", txtId);
        addField(form, g, 2, 0, "Product Name", txtName);
        addField(form, g, 4, 0, "Category", cmbCategory);
        addField(form, g, 0, 1, "Price (Rs.)", txtPrice);
        addField(form, g, 2, 1, "GST %", cmbGst);
        addField(form, g, 4, 1, "Stock Qty", txtStock);
        addField(form, g, 0, 2, "Unit", txtUnit);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        var btnAdd = UITheme.button("Add", UITheme.PRIMARY);
        var btnUpdate = UITheme.button("Update", new Color(41, 128, 185));
        var btnDelete = UITheme.button("Delete", UITheme.DANGER);
        var btnClear = UITheme.button("Clear", Color.GRAY);
        buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete); buttons.add(btnClear);
        g.gridx = 2; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);

        // ----- search + table -----
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setOpaque(false);
        JLabel s = new JLabel("Search (name / category): ");
        s.setFont(UITheme.BOLD);
        searchBar.add(s);
        searchBar.add(txtSearch);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(searchBar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // ----- events -----
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { loadTable(txtSearch.getText()); }
            public void removeUpdate(DocumentEvent e)  { loadTable(txtSearch.getText()); }
            public void changedUpdate(DocumentEvent e) { loadTable(txtSearch.getText()); }
        });
    }

    private void addField(JPanel p, GridBagConstraints g, int x, int y, String label,
                          java.awt.Component field) {
        g.gridwidth = 1;
        g.gridx = x; g.gridy = y;
        JLabel l = new JLabel(label);
        l.setFont(UITheme.BOLD);
        p.add(l, g);
        g.gridx = x + 1;
        p.add(field, g);
    }

    public void loadTable(String keyword) {
        try {
            model.setRowCount(0);
            for (Product p : dao.searchProducts(keyword)) {
                model.addRow(new Object[] {p.getProductId(), p.getName(), p.getCategory(),
                        String.format("%.2f", p.getPrice()), (int) p.getGstRate(),
                        p.getStockQty(), p.getUnit()});
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    /** Reads the form, validates it and returns a Product object. */
    private Product readForm() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        double price;
        int stock;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
            stock = Integer.parseInt(txtStock.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price and Stock must be valid numbers.");
        }
        if (price <= 0 || stock < 0) {
            throw new IllegalArgumentException("Price must be > 0 and stock cannot be negative.");
        }
        Product p = new Product();
        p.setName(name);
        p.setCategory((String) cmbCategory.getSelectedItem());
        p.setPrice(price);
        p.setGstRate(Double.parseDouble((String) cmbGst.getSelectedItem()));
        p.setStockQty(stock);
        p.setUnit(txtUnit.getText().trim().isEmpty() ? "Pack" : txtUnit.getText().trim());
        return p;
    }

    private void addProduct() {
        try {
            dao.addProduct(readForm());
            JOptionPane.showMessageDialog(this, "Product added successfully.");
            clearForm();
            loadTable("");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void updateProduct() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a product from the table first.");
            return;
        }
        try {
            Product p = readForm();
            p.setProductId(Integer.parseInt(txtId.getText()));
            dao.updateProduct(p);
            JOptionPane.showMessageDialog(this, "Product updated successfully.");
            loadTable(txtSearch.getText());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void deleteProduct() {
        if (txtId.getText().isEmpty()) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete product " + txtName.getText() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                dao.deleteProduct(Integer.parseInt(txtId.getText()));
                clearForm();
                loadTable("");
            } catch (SQLException e) {
                showError(e);   // e.g. product already used in a bill (foreign key)
            }
        }
    }

    void fillFormFromTable() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        txtId.setText(model.getValueAt(r, 0).toString());
        txtName.setText(model.getValueAt(r, 1).toString());
        cmbCategory.setSelectedItem(model.getValueAt(r, 2));
        txtPrice.setText(model.getValueAt(r, 3).toString());
        cmbGst.setSelectedItem(model.getValueAt(r, 4).toString());
        txtStock.setText(model.getValueAt(r, 5).toString());
        txtUnit.setText(model.getValueAt(r, 6).toString());
    }

    private void clearForm() {
        txtId.setText(""); txtName.setText(""); txtPrice.setText("");
        txtStock.setText(""); txtUnit.setText("");
        cmbCategory.setSelectedIndex(0); cmbGst.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}

package com.grocery.ui;

import com.grocery.dao.BillDAO;
import com.grocery.dao.ProductDAO;
import com.grocery.exception.InsufficientStockException;
import com.grocery.model.Bill;
import com.grocery.model.CartItem;
import com.grocery.model.Product;
import com.grocery.model.User;
import com.grocery.util.ReceiptWriter;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Billing screen: add products to cart, calculate GST/discount and generate the bill. */
public class BillingPanel extends JPanel {
    private final User cashier;
    /** Cart: productId -> CartItem (LinkedHashMap keeps the order in which items were added). */
    final Map<Integer, CartItem> cart = new LinkedHashMap<>();

    final JTextField txtCustomer = new JTextField(16);
    final JTextField txtPhone = new JTextField(11);
    final JComboBox<Product> cmbProduct = new JComboBox<>();
    final JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    final JComboBox<String> cmbDiscount = new JComboBox<>(new String[] {"0", "2", "5", "10"});
    final DefaultTableModel cartModel = new DefaultTableModel(
            new String[] {"S.No", "Product", "Rate", "Qty", "GST %", "Amount"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable cartTable = new JTable(cartModel);
    private final JLabel lblSub = amount(), lblGst = amount(), lblDisc = amount();
    private final JLabel lblTotal = amount();
    String lastReceipt;

    public BillingPanel(User cashier) {
        this.cashier = cashier;
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ----- top: customer + product selection -----
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createTitledBorder(" New Bill "));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row1.setOpaque(false);
        row1.add(bold("Customer Name")); row1.add(txtCustomer);
        row1.add(bold("Mobile No.")); row1.add(txtPhone);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row2.setOpaque(false);
        cmbProduct.setPreferredSize(new Dimension(300, 28));
        row2.add(bold("Product")); row2.add(cmbProduct);
        row2.add(bold("Qty")); row2.add(spnQty);
        var btnAdd = UITheme.button("Add to Cart", UITheme.PRIMARY);
        var btnRemove = UITheme.button("Remove Item", UITheme.DANGER);
        row2.add(btnAdd); row2.add(btnRemove);
        top.add(row1); top.add(row2);

        // ----- center: cart table -----
        UITheme.styleTable(cartTable);
        cartTable.getColumnModel().getColumn(0).setMaxWidth(50);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        cartTable.getColumnModel().getColumn(3).setMaxWidth(60);
        cartTable.getColumnModel().getColumn(4).setMaxWidth(70);

        // ----- bottom: totals -----
        JPanel totals = new JPanel(new GridLayout(5, 2, 8, 6));
        totals.setBackground(Color.WHITE);
        totals.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(" Bill Summary "),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        totals.setPreferredSize(new Dimension(320, 240));
        totals.add(bold("Sub Total (Rs.)")); totals.add(lblSub);
        totals.add(bold("GST (Rs.)")); totals.add(lblGst);
        totals.add(bold("Discount %")); totals.add(cmbDiscount);
        totals.add(bold("Discount (Rs.)")); totals.add(lblDisc);
        JLabel gt = bold("GRAND TOTAL");
        gt.setForeground(UITheme.PRIMARY_DK);
        lblTotal.setFont(new Font("DejaVu Sans", Font.BOLD, 20));
        lblTotal.setForeground(UITheme.PRIMARY_DK);
        totals.add(gt); totals.add(lblTotal);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        var btnGenerate = UITheme.button("Generate Bill", UITheme.PRIMARY_DK);
        var btnNew = UITheme.button("New Bill", Color.GRAY);
        actions.add(btnNew); actions.add(btnGenerate);

        JPanel east = new JPanel(new BorderLayout(0, 10));
        east.setOpaque(false);
        east.add(totals, BorderLayout.NORTH);
        east.add(actions, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(east, BorderLayout.EAST);

        btnAdd.addActionListener(e -> addToCart());
        btnRemove.addActionListener(e -> removeSelected());
        cmbDiscount.addActionListener(e -> refreshCart());
        btnNew.addActionListener(e -> newBill());
        btnGenerate.addActionListener(e -> generateBill());
        refreshCart();
    }

    private static JLabel bold(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.BOLD);
        return l;
    }

    private static JLabel amount() {
        JLabel l = new JLabel("0.00");
        l.setFont(UITheme.BOLD);
        return l;
    }

    public void reloadProducts() {
        try {
            cmbProduct.removeAllItems();
            for (Product p : new ProductDAO().getAllProducts()) {
                cmbProduct.addItem(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    void addToCart() {
        Product p = (Product) cmbProduct.getSelectedItem();
        int qty = (Integer) spnQty.getValue();
        if (p == null) return;
        CartItem existing = cart.get(p.getProductId());
        int already = existing == null ? 0 : existing.getQuantity();
        if (already + qty > p.getStockQty()) {          // stock check before adding
            JOptionPane.showMessageDialog(this, "Only " + p.getStockQty() + " "
                    + p.getUnit() + " of " + p.getName() + " available.",
                    "Out of Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (existing == null) {
            cart.put(p.getProductId(), new CartItem(p, qty));
        } else {
            existing.addQuantity(qty);                   // same product -> increase qty
        }
        spnQty.setValue(1);
        refreshCart();
    }

    private void removeSelected() {
        int r = cartTable.getSelectedRow();
        if (r < 0) return;
        Integer key = cart.keySet().toArray(new Integer[0])[r];
        cart.remove(key);
        refreshCart();
    }

    /** Builds a Bill object from the current cart. */
    private Bill buildBill() {
        Bill bill = new Bill();
        bill.getItems().addAll(cart.values());
        bill.setDiscountPercent(Double.parseDouble((String) cmbDiscount.getSelectedItem()));
        bill.setCustomerName(txtCustomer.getText().trim().isEmpty()
                ? "Walk-in Customer" : txtCustomer.getText().trim());
        bill.setCustomerPhone(txtPhone.getText().trim());
        bill.setCashierId(cashier.getUserId());
        return bill;
    }

    void refreshCart() {
        cartModel.setRowCount(0);
        int sn = 1;
        for (CartItem ci : cart.values()) {
            cartModel.addRow(new Object[] {sn++, ci.getProduct().getName(),
                    String.format("%.2f", ci.getProduct().getPrice()), ci.getQuantity(),
                    (int) ci.getProduct().getGstRate(), String.format("%.2f", ci.getAmount())});
        }
        Bill b = buildBill();
        lblSub.setText(String.format("%.2f", b.getSubtotal()));
        lblGst.setText(String.format("%.2f", b.getGstAmount()));
        lblDisc.setText(String.format("- %.2f", b.getDiscountAmount()));
        lblTotal.setText(String.format("Rs. %.2f", b.getGrandTotal()));
    }

    void generateBill() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty. Add at least one product.");
            return;
        }
        String phone = txtPhone.getText().trim();
        if (!phone.isEmpty() && !phone.matches("[6-9]\\d{9}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid 10-digit mobile number.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Bill bill = buildBill();
        try {
            new BillDAO().saveBill(bill);
            lastReceipt = ReceiptWriter.buildReceipt(bill, cashier.getFullName());
            File f = ReceiptWriter.save(bill, lastReceipt);
            showReceipt(lastReceipt, f.getPath());
            newBill();
            reloadProducts();                    // stock has changed
        } catch (InsufficientStockException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Stock Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException | IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save bill: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    JDialog showReceipt(String text, String path) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog d = new JDialog(owner, "Bill Generated - saved to " + path);
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("DejaVu Sans Mono", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        d.add(new JScrollPane(area));
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
        return d;
    }

    void newBill() {
        cart.clear();
        txtCustomer.setText("");
        txtPhone.setText("");
        cmbDiscount.setSelectedIndex(0);
        refreshCart();
    }
}

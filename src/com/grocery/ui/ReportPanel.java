package com.grocery.ui;

import com.grocery.dao.BillDAO;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Shows all bills between two dates and the total sales. */
public class ReportPanel extends JPanel {
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    final JTextField txtFrom = new JTextField(LocalDate.now().format(D), 9);
    final JTextField txtTo = new JTextField(LocalDate.now().format(D), 9);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Bill No", "Date & Time", "Customer", "Items", "Amount (Rs.)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel lblTotal = new JLabel();

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filter.setBorder(BorderFactory.createTitledBorder(" Sales Report "));
        filter.add(new JLabel("From (dd-MM-yyyy)")); filter.add(txtFrom);
        filter.add(new JLabel("To")); filter.add(txtTo);
        var btnShow = UITheme.button("Show Report", UITheme.PRIMARY);
        filter.add(btnShow);

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        lblTotal.setFont(new Font("DejaVu Sans", Font.BOLD, 16));
        lblTotal.setForeground(UITheme.PRIMARY_DK);

        add(filter, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblTotal, BorderLayout.SOUTH);
        btnShow.addActionListener(e -> loadReport());
    }

    public void loadReport() {
        try {
            LocalDate from = LocalDate.parse(txtFrom.getText().trim(), D);
            LocalDate to = LocalDate.parse(txtTo.getText().trim(), D);
            List<Object[]> rows = new BillDAO().getSalesReport(from, to);
            model.setRowCount(0);
            double total = 0;
            DateTimeFormatter dt = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
            for (Object[] r : rows) {
                model.addRow(new Object[] {r[0], ((LocalDateTime) r[1]).format(dt), r[2], r[3],
                        String.format("%.2f", (Double) r[4])});
                total += (Double) r[4];
            }
            lblTotal.setText(String.format("  Total Bills: %d      Total Sales: Rs. %.2f",
                    rows.size(), total));
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Enter dates as dd-MM-yyyy");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }
}

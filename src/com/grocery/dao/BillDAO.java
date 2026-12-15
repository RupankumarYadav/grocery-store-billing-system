package com.grocery.dao;

import com.grocery.db.DBConnection;
import com.grocery.exception.InsufficientStockException;
import com.grocery.model.Bill;
import com.grocery.model.CartItem;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Saves bills and reads sales reports. */
public class BillDAO {

    /**
     * Saves the bill, its items and reduces the stock in ONE transaction.
     * If any product does not have enough stock, everything is rolled back.
     */
    public int saveBill(Bill bill) throws SQLException, InsufficientStockException {
        Connection con = DBConnection.getConnection();
        String billSql  = "INSERT INTO bills (bill_date, customer_name, customer_phone, "
                        + "subtotal, gst_amount, discount, grand_total, cashier_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String itemSql  = "INSERT INTO bill_items (bill_id, product_id, quantity, "
                        + "unit_price, gst_rate, amount) VALUES (?, ?, ?, ?, ?, ?)";
        String stockSql = "UPDATE products SET stock_qty = stock_qty - ? "
                        + "WHERE product_id = ? AND stock_qty >= ?";
        try {
            con.setAutoCommit(false);                       // start transaction

            int billId;
            try (PreparedStatement ps =
                     con.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setTimestamp(1, Timestamp.valueOf(bill.getBillDate()));
                ps.setString(2, bill.getCustomerName());
                ps.setString(3, bill.getCustomerPhone());
                ps.setDouble(4, bill.getSubtotal());
                ps.setDouble(5, bill.getGstAmount());
                ps.setDouble(6, bill.getDiscountAmount());
                ps.setDouble(7, bill.getGrandTotal());
                ps.setInt(8, bill.getCashierId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    billId = keys.getInt(1);                // auto-generated bill number
                }
            }

            try (PreparedStatement items = con.prepareStatement(itemSql);
                 PreparedStatement stock = con.prepareStatement(stockSql)) {
                for (CartItem ci : bill.getItems()) {
                    stock.setInt(1, ci.getQuantity());
                    stock.setInt(2, ci.getProduct().getProductId());
                    stock.setInt(3, ci.getQuantity());
                    if (stock.executeUpdate() == 0) {       // not enough stock
                        throw new InsufficientStockException(ci.getProduct().getName(),
                                ci.getProduct().getStockQty(), ci.getQuantity());
                    }
                    items.setInt(1, billId);
                    items.setInt(2, ci.getProduct().getProductId());
                    items.setInt(3, ci.getQuantity());
                    items.setDouble(4, ci.getProduct().getPrice());
                    items.setDouble(5, ci.getProduct().getGstRate());
                    items.setDouble(6, ci.getTotal());
                    items.addBatch();
                }
                items.executeBatch();
            }

            con.commit();                                   // all good -> save
            bill.setBillId(billId);
            return billId;
        } catch (SQLException | InsufficientStockException e) {
            con.rollback();                                 // undo everything
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    /** Returns rows of {billId, date, customer, items, grandTotal} between two dates. */
    public List<Object[]> getSalesReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT b.bill_id, b.bill_date, b.customer_name, "
                   + "SUM(i.quantity) AS items, b.grand_total "
                   + "FROM bills b JOIN bill_items i ON b.bill_id = i.bill_id "
                   + "WHERE DATE(b.bill_date) BETWEEN ? AND ? "
                   + "GROUP BY b.bill_id ORDER BY b.bill_id";
        List<Object[]> rows = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                        rs.getInt("bill_id"),
                        rs.getTimestamp("bill_date").toLocalDateTime(),
                        rs.getString("customer_name"),
                        rs.getInt("items"),
                        rs.getDouble("grand_total")
                    });
                }
            }
        }
        return rows;
    }

    /** {number of bills, total sales} for today. */
    public double[] getTodaySummary() throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(grand_total),0) FROM bills "
                   + "WHERE DATE(bill_date) = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new double[] { rs.getInt(1), rs.getDouble(2) };
            }
        }
    }
}

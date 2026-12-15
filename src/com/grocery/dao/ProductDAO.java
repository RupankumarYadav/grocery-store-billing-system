package com.grocery.dao;

import com.grocery.db.DBConnection;
import com.grocery.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations on the products table using PreparedStatement. */
public class ProductDAO {

    public void addProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (name, category, price, gst_rate, stock_qty, unit) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setDouble(4, p.getGstRate());
            ps.setInt(5, p.getStockQty());
            ps.setString(6, p.getUnit());
            ps.executeUpdate();
        }
    }

    public void updateProduct(Product p) throws SQLException {
        String sql = "UPDATE products SET name=?, category=?, price=?, gst_rate=?, "
                   + "stock_qty=?, unit=? WHERE product_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setDouble(4, p.getGstRate());
            ps.setInt(5, p.getStockQty());
            ps.setString(6, p.getUnit());
            ps.setInt(7, p.getProductId());
            ps.executeUpdate();
        }
    }

    public void deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    /** Returns all products whose name or category matches the keyword. */
    public List<Product> searchProducts(String keyword) throws SQLException {
        String sql = "SELECT * FROM products WHERE name LIKE ? OR category LIKE ? "
                   + "ORDER BY product_id";
        List<Product> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Product> getAllProducts() throws SQLException {
        return searchProducts("");
    }

    public int countLowStock() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE stock_qty < 10";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("product_id"), rs.getString("name"),
                rs.getString("category"), rs.getDouble("price"),
                rs.getDouble("gst_rate"), rs.getInt("stock_qty"), rs.getString("unit"));
    }
}

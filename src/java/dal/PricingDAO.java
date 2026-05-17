package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pricing;

public class PricingDAO extends DBContext {

    public List<Pricing> getAllPricing() {
        List<Pricing> list = new ArrayList<>();
        String sql = "SELECT * FROM Pricing ORDER BY ID DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                Pricing p = new Pricing(
                        rs.getInt("ID"),
                        rs.getString("VehicleType"),
                        rs.getDouble("Price")
                );
                list.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getAllPricing: " + e.getMessage());
        }
        return list;
    }

    public Pricing getPricingById(int id) {
        String sql = "SELECT * FROM Pricing WHERE ID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, id);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return new Pricing(
                        rs.getInt("ID"),
                        rs.getString("VehicleType"),
                        rs.getDouble("Price")
                );
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getPricingById: " + e.getMessage());
        }
        return null;
    }

    public boolean addPricing(String vehicleType, double price) {
        String sql = "INSERT INTO Pricing (VehicleType, Price) VALUES (?, ?)";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, vehicleType);
            st.setDouble(2, price);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi addPricing: " + e.getMessage());
        }
        return false;
    }

    public boolean updatePricing(int id, String vehicleType, double price) {
        String sql = "UPDATE Pricing SET VehicleType = ?, Price = ? WHERE ID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, vehicleType);
            st.setDouble(2, price);
            st.setInt(3, id);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updatePricing: " + e.getMessage());
        }
        return false;
    }

    public boolean deletePricing(int id) {
        String sql = "DELETE FROM Pricing WHERE ID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, id);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi deletePricing: " + e.getMessage());
        }
        return false;
    }
}
package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Payment;

public class PaymentDAO extends DBContext {

    // Tạo record thanh toán khi xe ra khỏi bãi
    public boolean createPayment(Payment payment) {
        String sql = "INSERT INTO Payments (SessionID, BookingID, Amount, PaymentMethod, Status) VALUES (?, ?, ?, ?, 'Success')";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            if (payment.getSessionID() > 0) {
                st.setInt(1, payment.getSessionID());
            } else {
                st.setNull(1, java.sql.Types.INTEGER);
            }
            
            if (payment.getBookingID() > 0) {
                st.setInt(2, payment.getBookingID());
            } else {
                st.setNull(2, java.sql.Types.INTEGER);
            }
            
            st.setDouble(3, payment.getAmount());
            st.setString(4, payment.getPaymentMethod());
            
            int rows = st.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi createPayment: " + e.getMessage());
        }
        return false;
    }

    // Tính tổng doanh thu trong ngày hiện tại
    public double getTodayRevenue() {
        String sql = "SELECT SUM(Amount) FROM Payments WHERE CAST(PaymentDate AS DATE) = CAST(GETDATE() AS DATE) AND Status = 'Success'";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getTodayRevenue: " + e.getMessage());
        }
        return 0;
    }

    // Tính doanh thu 7 ngày gần nhất
    public java.util.LinkedHashMap<String, Double> getRevenueLast7Days() {
        java.util.LinkedHashMap<String, Double> data = new java.util.LinkedHashMap<>();
        String sql = "SELECT CAST(PaymentDate AS DATE) as Date, SUM(Amount) as Total " +
                     "FROM Payments " +
                     "WHERE PaymentDate >= DATEADD(day, -6, CAST(GETDATE() AS DATE)) " +
                     "AND Status = 'Success' " +
                     "GROUP BY CAST(PaymentDate AS DATE) " +
                     "ORDER BY Date ASC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("Date"), rs.getDouble("Total"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getRevenueLast7Days: " + e.getMessage());
        }
        return data;
    }
}

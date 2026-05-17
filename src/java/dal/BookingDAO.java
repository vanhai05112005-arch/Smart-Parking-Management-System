package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Booking;

public class BookingDAO extends DBContext {

    // Khách hàng tạo mới 1 booking
    public boolean createBooking(Booking booking) {
        String sql = "INSERT INTO Bookings (UserID, SpotID, LicensePlate, StartTime, EndTime, Status) "
                + "VALUES (?, ?, ?, ?, ?, 'Pending')";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, booking.getUserID());
            st.setInt(2, booking.getSpotID());
            st.setString(3, booking.getLicensePlate());
            st.setTimestamp(4, new java.sql.Timestamp(booking.getStartTime().getTime()));
            st.setTimestamp(5, new java.sql.Timestamp(booking.getEndTime().getTime()));

            int rows = st.executeUpdate();

            if (rows > 0) {
                ParkingDAO parkingDAO = new ParkingDAO();
                parkingDAO.updateSpotStatus(booking.getSpotID(), "Booked");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi createBooking: " + e.getMessage());
        }
        return false;
    }

    // Kiểm tra trùng giờ booking trên cùng 1 spot
    public boolean hasOverlappingBooking(int spotId, java.util.Date startTime, java.util.Date endTime) {
        String sql = "SELECT COUNT(*) FROM Bookings "
                + "WHERE SpotID = ? "
                + "AND Status IN ('Pending', 'Confirmed') "
                + "AND StartTime < ? "
                + "AND EndTime > ?";

        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, spotId);
            st.setTimestamp(2, new java.sql.Timestamp(endTime.getTime()));
            st.setTimestamp(3, new java.sql.Timestamp(startTime.getTime()));

            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi hasOverlappingBooking: " + e.getMessage());
        }
        return false;
    }

    // Lấy danh sách booking của 1 user cụ thể
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, p.SpotName FROM Bookings b "
                + "JOIN ParkingSpots p ON b.SpotID = p.SpotID "
                + "WHERE b.UserID = ? ORDER BY b.CreatedAt DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, userId);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getInt("BookingID"),
                        rs.getInt("UserID"),
                        rs.getInt("SpotID"),
                        rs.getString("LicensePlate"),
                        rs.getTimestamp("StartTime"),
                        rs.getTimestamp("EndTime"),
                        rs.getString("Status"),
                        rs.getTimestamp("CreatedAt")
                );
                booking.setSpotName(rs.getString("SpotName"));
                list.add(booking);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getBookingsByUserId: " + e.getMessage());
        }
        return list;
    }

    // Cập nhật trạng thái Booking
    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE Bookings SET Status = ? WHERE BookingID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, status);
            st.setInt(2, bookingId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updateBookingStatus: " + e.getMessage());
        }
        return false;
    }

    // Lấy tất cả danh sách booking (Cho Admin/Staff duyệt)
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, p.SpotName, u.FullName FROM Bookings b "
                + "JOIN ParkingSpots p ON b.SpotID = p.SpotID "
                + "JOIN Users u ON b.UserID = u.UserID "
                + "ORDER BY b.CreatedAt DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking(
                        rs.getInt("BookingID"),
                        rs.getInt("UserID"),
                        rs.getInt("SpotID"),
                        rs.getString("LicensePlate"),
                        rs.getTimestamp("StartTime"),
                        rs.getTimestamp("EndTime"),
                        rs.getString("Status"),
                        rs.getTimestamp("CreatedAt")
                );
                booking.setSpotName(rs.getString("SpotName"));
                booking.setCustomerName(rs.getString("FullName"));
                list.add(booking);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getAllBookings: " + e.getMessage());
        }
        return list;
    }

    // Lấy một booking theo ID
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM Bookings WHERE BookingID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, bookingId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return new Booking(
                        rs.getInt("BookingID"),
                        rs.getInt("UserID"),
                        rs.getInt("SpotID"),
                        rs.getString("LicensePlate"),
                        rs.getTimestamp("StartTime"),
                        rs.getTimestamp("EndTime"),
                        rs.getString("Status"),
                        rs.getTimestamp("CreatedAt")
                );
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getBookingById: " + e.getMessage());
        }
        return null;
    }

    // Lấy số phút quá hạn booking từ bảng SystemSettings
    public int getBookingExpireMinutes() {
        String sql = "SELECT SettingValue FROM SystemSettings WHERE SettingKey = 'BOOKING_EXPIRE_MINUTES'";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return Integer.parseInt(rs.getString("SettingValue"));
            }
        } catch (Exception e) {
            System.out.println("Lỗi getBookingExpireMinutes: " + e.getMessage());
        }
        return 20; // mặc định nếu lỗi
    }

    // Tự động chuyển booking Confirmed quá thời gian cấu hình thành Expired
    public void clearLateBookings() {
        int expireMinutes = getBookingExpireMinutes();

        String selectSql = "SELECT SpotID FROM Bookings "
                + "WHERE Status = 'Confirmed' "
                + "AND StartTime < DATEADD(MINUTE, ?, GETDATE())";

        String updateBookingSql = "UPDATE Bookings SET Status = 'Expired' "
                + "WHERE Status = 'Confirmed' "
                + "AND StartTime < DATEADD(MINUTE, ?, GETDATE())";

        try {
            List<Integer> expiredSpotIds = new ArrayList<>();

            PreparedStatement selectSt = connection.prepareStatement(selectSql);
            selectSt.setInt(1, -expireMinutes);
            ResultSet rs = selectSt.executeQuery();
            while (rs.next()) {
                expiredSpotIds.add(rs.getInt("SpotID"));
            }

            PreparedStatement updateBookingSt = connection.prepareStatement(updateBookingSql);
            updateBookingSt.setInt(1, -expireMinutes);
            int affectedRows = updateBookingSt.executeUpdate();

            if (affectedRows > 0) {
                ParkingDAO parkingDAO = new ParkingDAO();
                for (Integer spotId : expiredSpotIds) {
                    parkingDAO.updateSpotStatus(spotId, "Empty");
                }
            }

            System.out.println("System: Đã tự động chuyển booking quá giờ không đến thành Expired.");
        } catch (SQLException e) {
            System.out.println("Lỗi clearLateBookings: " + e.getMessage());
        }
    }

    // Xoá một đơn đặt chỗ
    public boolean deleteBooking(int bookingId) {
        String sql = "DELETE FROM Bookings WHERE BookingID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, bookingId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi deleteBooking: " + e.getMessage());
        }
        return false;
    }
}
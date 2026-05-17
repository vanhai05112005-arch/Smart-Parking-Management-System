package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ParkingSession;
import model.ParkingSpot;

public class SessionDAO extends DBContext {

    // Lấy danh sách các xe đang đỗ trong bãi (Status = 'Active')
    public List<ParkingSession> getCurrentlyParked() {
        List<ParkingSession> list = new ArrayList<>();
        String sql = "SELECT s.*, p.SpotName FROM ParkingSessions s "
                + "JOIN ParkingSpots p ON s.SpotID = p.SpotID "
                + "WHERE s.Status = 'Active' ORDER BY s.TimeIn DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSession session = new ParkingSession(
                        rs.getInt("SessionID"),
                        rs.getInt("SpotID"),
                        rs.getString("LicensePlate"),
                        rs.getTimestamp("TimeIn"),
                        rs.getTimestamp("TimeOut"),
                        rs.getDouble("Fee"),
                        rs.getString("Status")
                );
                session.setSpotName(rs.getString("SpotName"));
                list.add(session);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getCurrentlyParked: " + e.getMessage());
        }
        return list;
    }

    // Lấy lịch sử các xe đã ra khỏi bãi
    public List<ParkingSession> getCompletedSessions() {
        List<ParkingSession> list = new ArrayList<>();
        String sql = "SELECT s.*, p.SpotName FROM ParkingSessions s "
                + "JOIN ParkingSpots p ON s.SpotID = p.SpotID "
                + "WHERE s.Status = 'Completed' "
                + "ORDER BY s.TimeOut DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSession session = new ParkingSession(
                        rs.getInt("SessionID"),
                        rs.getInt("SpotID"),
                        rs.getString("LicensePlate"),
                        rs.getTimestamp("TimeIn"),
                        rs.getTimestamp("TimeOut"),
                        rs.getDouble("Fee"),
                        rs.getString("Status")
                );
                session.setSpotName(rs.getString("SpotName"));
                list.add(session);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getCompletedSessions: " + e.getMessage());
        }
        return list;
    }

    // Nhận xe vào (Check-in) - bản cũ trả true/false
    public boolean checkInVehicle(int spotId, String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            return false;
        }

        licensePlate = licensePlate.trim();

        try {
            ParkingDAO parkingDAO = new ParkingDAO();
            ParkingSpot spot = getSpotById(spotId);

            if (spot == null) {
                return false;
            }

            if (!"Empty".equalsIgnoreCase(spot.getStatus())) {
                return false;
            }

            if (hasActiveSessionByLicensePlate(licensePlate)) {
                return false;
            }

            String sql = "INSERT INTO ParkingSessions (SpotID, LicensePlate, Status) VALUES (?, ?, 'Active')";
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, spotId);
            st.setString(2, licensePlate);
            int rows = st.executeUpdate();

            if (rows > 0) {
                parkingDAO.updateSpotStatus(spotId, "Occupied");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkInVehicle: " + e.getMessage());
        }

        return false;
    }

    // Nhận xe vào (Check-in) - bản mới trả mã thông báo cụ thể
    public String checkInVehicleWithMessage(int spotId, String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            return "empty_plate";
        }

        licensePlate = licensePlate.trim();

        try {
            ParkingDAO parkingDAO = new ParkingDAO();
            ParkingSpot spot = getSpotById(spotId);

            if (spot == null) {
                return "invalid_spot";
            }

            if (!"Empty".equalsIgnoreCase(spot.getStatus())) {
                return "spot_not_empty";
            }

            if (hasActiveSessionByLicensePlate(licensePlate)) {
                return "plate_already_inside";
            }

            String sql = "INSERT INTO ParkingSessions (SpotID, LicensePlate, Status) VALUES (?, ?, 'Active')";
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, spotId);
            st.setString(2, licensePlate);
            int rows = st.executeUpdate();

            if (rows > 0) {
                parkingDAO.updateSpotStatus(spotId, "Occupied");
                return "checkin_success";
            }

        } catch (SQLException e) {
            System.out.println("Lỗi checkInVehicleWithMessage: " + e.getMessage());
        }

        return "checkin_failed";
    }

    // Lấy thông tin phiên đỗ theo ID
    public ParkingSession getSessionById(int sessionId) {
        String sql = "SELECT s.*, p.SpotName FROM ParkingSessions s "
                + "JOIN ParkingSpots p ON s.SpotID = p.SpotID "
                + "WHERE s.SessionID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, sessionId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                ParkingSession session = new ParkingSession(
                        rs.getInt("SessionID"),
                        rs.getInt("SpotID"),
                        rs.getString("LicensePlate"),
                        rs.getTimestamp("TimeIn"),
                        rs.getTimestamp("TimeOut"),
                        rs.getDouble("Fee"),
                        rs.getString("Status")
                );
                session.setSpotName(rs.getString("SpotName"));
                return session;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getSessionById: " + e.getMessage());
        }
        return null;
    }

    // Trả xe (Check-out)
    public boolean checkOutVehicle(int sessionId, double fee) {
        try {
            ParkingSession session = getSessionById(sessionId);
            if (session == null) {
                return false;
            }

            if (!"Active".equalsIgnoreCase(session.getStatus())) {
                return false;
            }

            String sql = "UPDATE ParkingSessions "
                    + "SET TimeOut = GETDATE(), Fee = ?, Status = 'Completed' "
                    + "WHERE SessionID = ? AND Status = 'Active'";
            PreparedStatement st = connection.prepareStatement(sql);
            st.setDouble(1, fee);
            st.setInt(2, sessionId);
            int rows = st.executeUpdate();

            if (rows > 0) {
                ParkingDAO parkingDAO = new ParkingDAO();
                parkingDAO.updateSpotStatus(session.getSpotID(), "Empty");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkOutVehicle: " + e.getMessage());
        }

        return false;
    }

    // Kiểm tra 1 biển số đã có session Active chưa
    public boolean hasActiveSessionByLicensePlate(String licensePlate) {
        String sql = "SELECT COUNT(*) FROM ParkingSessions WHERE LicensePlate = ? AND Status = 'Active'";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, licensePlate);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi hasActiveSessionByLicensePlate: " + e.getMessage());
        }
        return false;
    }

    // Lấy spot theo ID để check trạng thái trước khi check-in
    public ParkingSpot getSpotById(int spotId) {
        String sql = "SELECT * FROM ParkingSpots WHERE SpotID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, spotId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return new ParkingSpot(
                        rs.getInt("SpotID"),
                        rs.getInt("ZoneID"),
                        rs.getString("SpotName"),
                        rs.getString("Type"),
                        rs.getString("Status")
                );
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getSpotById: " + e.getMessage());
        }
        return null;
    }
    public boolean hasActiveSessionBySpotId(int spotId) {
    String sql = "SELECT COUNT(*) FROM ParkingSessions WHERE SpotID = ? AND Status = 'Active'";
    try {
        PreparedStatement st = connection.prepareStatement(sql);
        st.setInt(1, spotId);
        ResultSet rs = st.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
    } catch (SQLException e) {
        System.out.println("Lỗi hasActiveSessionBySpotId: " + e.getMessage());
    }
    return false;
}
}
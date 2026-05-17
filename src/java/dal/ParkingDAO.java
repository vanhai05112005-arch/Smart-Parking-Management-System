package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ParkingSpot;
import model.ParkingZone;

public class ParkingDAO extends DBContext {

    // Lấy toàn bộ danh sách bãi đỗ xe và sức chứa
    public List<ParkingZone> getAllZones() {
        List<ParkingZone> list = new ArrayList<>();
        String sql = "SELECT * FROM ParkingZones";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingZone zone = new ParkingZone(
                        rs.getInt("ZoneID"),
                        rs.getString("ZoneName"),
                        rs.getString("Description"),
                        rs.getInt("Capacity")
                );
                list.add(zone);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getAllZones: " + e.getMessage());
        }
        return list;
    }

    // Lấy 1 khu vực theo ID
    public ParkingZone getZoneById(int zoneId) {
        String sql = "SELECT * FROM ParkingZones WHERE ZoneID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return new ParkingZone(
                        rs.getInt("ZoneID"),
                        rs.getString("ZoneName"),
                        rs.getString("Description"),
                        rs.getInt("Capacity")
                );
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getZoneById: " + e.getMessage());
        }
        return null;
    }

    // Kiểm tra tên khu vực đã tồn tại chưa
    public boolean existsZoneName(String zoneName) {
        String sql = "SELECT COUNT(*) FROM ParkingZones WHERE ZoneName = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, zoneName);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsZoneName: " + e.getMessage());
        }
        return false;
    }

    // Kiểm tra tên khu vực đã tồn tại chưa, trừ chính nó
    public boolean existsZoneNameExceptId(String zoneName, int zoneId) {
        String sql = "SELECT COUNT(*) FROM ParkingZones WHERE ZoneName = ? AND ZoneID <> ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, zoneName);
            st.setInt(2, zoneId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsZoneNameExceptId: " + e.getMessage());
        }
        return false;
    }

    // Thêm khu vực mới
    public boolean addZone(String zoneName, String description, int capacity) {
        String sql = "INSERT INTO ParkingZones (ZoneName, Description, Capacity) VALUES (?, ?, ?)";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, zoneName);
            st.setString(2, description);
            st.setInt(3, capacity);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi addZone: " + e.getMessage());
        }
        return false;
    }

    // Cập nhật khu vực
    public boolean updateZone(int zoneId, String zoneName, String description, int capacity) {
        String sql = "UPDATE ParkingZones SET ZoneName = ?, Description = ?, Capacity = ? WHERE ZoneID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, zoneName);
            st.setString(2, description);
            st.setInt(3, capacity);
            st.setInt(4, zoneId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updateZone: " + e.getMessage());
        }
        return false;
    }

    // Xóa khu vực
    public boolean deleteZone(int zoneId) {
        String sql = "DELETE FROM ParkingZones WHERE ZoneID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi deleteZone: " + e.getMessage());
        }
        return false;
    }

    // Kiểm tra khu vực còn chỗ đỗ không
    public boolean hasSpotsInZone(int zoneId) {
        String sql = "SELECT COUNT(*) FROM ParkingSpots WHERE ZoneID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi hasSpotsInZone: " + e.getMessage());
        }
        return false;
    }

    // Lấy toàn bộ chỗ đỗ theo khu vực
    public List<ParkingSpot> getSpotsByZoneId(int zoneId) {
        List<ParkingSpot> list = new ArrayList<>();
        String sql = "SELECT * FROM ParkingSpots WHERE ZoneID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot(
                        rs.getInt("SpotID"),
                        rs.getInt("ZoneID"),
                        rs.getString("SpotName"),
                        rs.getString("Type"),
                        rs.getString("Status")
                );
                list.add(spot);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getSpotsByZoneId: " + e.getMessage());
        }
        return list;
    }

    // Lấy danh sách spot đang trống theo khu vực
    public List<ParkingSpot> getEmptySpotsByZoneId(int zoneId) {
        List<ParkingSpot> list = new ArrayList<>();
        String sql = "SELECT * FROM ParkingSpots WHERE ZoneID = ? AND Status = 'Empty'";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot(
                        rs.getInt("SpotID"),
                        rs.getInt("ZoneID"),
                        rs.getString("SpotName"),
                        rs.getString("Type"),
                        rs.getString("Status")
                );
                list.add(spot);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getEmptySpotsByZoneId: " + e.getMessage());
        }
        return list;
    }

    // Lấy thông tin 1 spot theo ID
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

    // Lấy giá theo loại xe từ bảng Pricing
    public double getPriceByType(String vehicleType) {
        String sql = "SELECT Price FROM Pricing WHERE VehicleType = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, vehicleType);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getDouble("Price");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getPriceByType: " + e.getMessage());
        }
        return 0;
    }

    // Đếm tổng số chỗ trống
    public int countEmptySpots(int zoneId) {
        String sql = "SELECT COUNT(*) FROM ParkingSpots WHERE Status = 'Empty'";
        if (zoneId > 0) {
            sql += " AND ZoneID = ?";
        }
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            if (zoneId > 0) {
                st.setInt(1, zoneId);
            }
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi countEmptySpots: " + e.getMessage());
        }
        return 0;
    }

    // Cập nhật trạng thái chỗ đỗ
    public boolean updateSpotStatus(int spotId, String status) {
        String sql = "UPDATE ParkingSpots SET Status = ? WHERE SpotID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, status);
            st.setInt(2, spotId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updateSpotStatus: " + e.getMessage());
        }
        return false;
    }

    // Đếm tổng số chỗ
    public int countAllSpots() {
        String sql = "SELECT COUNT(*) FROM ParkingSpots";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi countAllSpots: " + e.getMessage());
        }
        return 0;
    }

    // Đếm theo trạng thái
    public int countSpotsByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM ParkingSpots WHERE Status = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, status);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi countSpotsByStatus: " + e.getMessage());
        }
        return 0;
    }

    // Đếm số chỗ không khả dụng = Occupied + Booked
    public int countUnavailableSpots() {
        String sql = "SELECT COUNT(*) FROM ParkingSpots WHERE Status IN ('Occupied', 'Booked')";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi countUnavailableSpots: " + e.getMessage());
        }
        return 0;
    }

    // Lấy các chỗ đỗ mới thêm
    // Lưu ý: cần có cột CreatedAt trong ParkingSpots
    public List<ParkingSpot> getNewestSpots(int topN) {
        List<ParkingSpot> list = new ArrayList<>();
        String sql = "SELECT TOP (?) * FROM ParkingSpots ORDER BY CreatedAt DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, topN);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot(
                        rs.getInt("SpotID"),
                        rs.getInt("ZoneID"),
                        rs.getString("SpotName"),
                        rs.getString("Type"),
                        rs.getString("Status")
                );
                list.add(spot);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getNewestSpots: " + e.getMessage());
        }
        return list;
    }

    // Search + Sort chỗ đỗ
    public List<ParkingSpot> searchSpots(String keyword, String type, String status, int zoneId, String sortBy) {
        List<ParkingSpot> list = new ArrayList<>();
        String sql = "SELECT * FROM ParkingSpots WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND SpotName LIKE ?";
        }
        if (type != null && !type.trim().isEmpty()) {
            sql += " AND Type = ?";
        }
        if (status != null && !status.trim().isEmpty()) {
            sql += " AND Status = ?";
        }
        if (zoneId > 0) {
            sql += " AND ZoneID = ?";
        }

        if ("name".equals(sortBy)) {
            sql += " ORDER BY SpotName ASC";
        } else if ("status".equals(sortBy)) {
            sql += " ORDER BY Status ASC";
        } else if ("empty_first".equals(sortBy)) {
            sql += " ORDER BY CASE WHEN Status = 'Empty' THEN 0 ELSE 1 END, SpotName ASC";
        } else {
            sql += " ORDER BY SpotID DESC";
        }

        try {
            PreparedStatement st = connection.prepareStatement(sql);
            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                st.setString(index++, "%" + keyword.trim() + "%");
            }
            if (type != null && !type.trim().isEmpty()) {
                st.setString(index++, type);
            }
            if (status != null && !status.trim().isEmpty()) {
                st.setString(index++, status);
            }
            if (zoneId > 0) {
                st.setInt(index++, zoneId);
            }

            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot(
                        rs.getInt("SpotID"),
                        rs.getInt("ZoneID"),
                        rs.getString("SpotName"),
                        rs.getString("Type"),
                        rs.getString("Status")
                );
                list.add(spot);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi searchSpots: " + e.getMessage());
        }

        return list;
    }

    // Đếm tổng số bản ghi sau khi search/filter
    public int countSearchSpots(String keyword, String type, String status, int zoneId) {
        String sql = "SELECT COUNT(*) FROM ParkingSpots WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND SpotName LIKE ?";
        }
        if (type != null && !type.trim().isEmpty()) {
            sql += " AND Type = ?";
        }
        if (status != null && !status.trim().isEmpty()) {
            sql += " AND Status = ?";
        }
        if (zoneId > 0) {
            sql += " AND ZoneID = ?";
        }

        try {
            PreparedStatement st = connection.prepareStatement(sql);
            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                st.setString(index++, "%" + keyword.trim() + "%");
            }
            if (type != null && !type.trim().isEmpty()) {
                st.setString(index++, type);
            }
            if (status != null && !status.trim().isEmpty()) {
                st.setString(index++, status);
            }
            if (zoneId > 0) {
                st.setInt(index++, zoneId);
            }

            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi countSearchSpots: " + e.getMessage());
        }

        return 0;
    }

    // Search + Filter + Sort + Paging
    public List<ParkingSpot> searchSpotsPaging(String keyword, String type, String status,
            int zoneId, String sortBy, int page, int pageSize) {

        List<ParkingSpot> list = new ArrayList<>();

        String sql = "SELECT * FROM ParkingSpots WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND SpotName LIKE ?";
        }
        if (type != null && !type.trim().isEmpty()) {
            sql += " AND Type = ?";
        }
        if (status != null && !status.trim().isEmpty()) {
            sql += " AND Status = ?";
        }
        if (zoneId > 0) {
            sql += " AND ZoneID = ?";
        }

        if ("name".equals(sortBy)) {
            sql += " ORDER BY SpotName ASC";
        } else if ("status".equals(sortBy)) {
            sql += " ORDER BY Status ASC";
        } else if ("empty_first".equals(sortBy)) {
            sql += " ORDER BY CASE WHEN Status = 'Empty' THEN 0 ELSE 1 END, SpotName ASC";
        } else {
            sql += " ORDER BY SpotID DESC";
        }

        sql += " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try {
            PreparedStatement st = connection.prepareStatement(sql);
            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                st.setString(index++, "%" + keyword.trim() + "%");
            }
            if (type != null && !type.trim().isEmpty()) {
                st.setString(index++, type);
            }
            if (status != null && !status.trim().isEmpty()) {
                st.setString(index++, status);
            }
            if (zoneId > 0) {
                st.setInt(index++, zoneId);
            }

            int offset = (page - 1) * pageSize;
            st.setInt(index++, offset);
            st.setInt(index++, pageSize);

            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot(
                        rs.getInt("SpotID"),
                        rs.getInt("ZoneID"),
                        rs.getString("SpotName"),
                        rs.getString("Type"),
                        rs.getString("Status")
                );
                list.add(spot);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi searchSpotsPaging: " + e.getMessage());
        }

        return list;
    }

    // Thêm chỗ đỗ mới
    public boolean addParkingSpot(int zoneId, String spotName, String type, String status) {
        String sql = "INSERT INTO ParkingSpots (ZoneID, SpotName, Type, Status) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            st.setString(2, spotName);
            st.setString(3, type);
            st.setString(4, status);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi addParkingSpot: " + e.getMessage());
        }
        return false;
    }

    // Kiểm tra tên chỗ đỗ đã tồn tại chưa
    public boolean existsSpotName(String spotName) {
        String sql = "SELECT COUNT(*) FROM ParkingSpots WHERE SpotName = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, spotName);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsSpotName: " + e.getMessage());
        }
        return false;
    }

    public ParkingSpot getSpotDetail(int id) {
        String sql = "SELECT * FROM ParkingSpots WHERE SpotID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, id);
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
            System.out.println("Lỗi getSpotDetail: " + e.getMessage());
        }
        return null;
    }

    public boolean updateParkingSpot(int spotId, int zoneId, String spotName, String type, String status) {
        String sql = "UPDATE ParkingSpots SET ZoneID = ?, SpotName = ?, Type = ?, Status = ? WHERE SpotID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, zoneId);
            st.setString(2, spotName);
            st.setString(3, type);
            st.setString(4, status);
            st.setInt(5, spotId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updateParkingSpot: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteParkingSpot(int spotId) {
        String sql = "DELETE FROM ParkingSpots WHERE SpotID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, spotId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi deleteParkingSpot: " + e.getMessage());
        }
        return false;
    }

    public boolean canDeleteSpot(int spotId) {
        String sql1 = "SELECT COUNT(*) FROM ParkingSessions WHERE SpotID = ?";
        String sql2 = "SELECT COUNT(*) FROM Bookings WHERE SpotID = ? AND Status IN ('Pending', 'Confirmed')";
        try {
            PreparedStatement st1 = connection.prepareStatement(sql1);
            st1.setInt(1, spotId);
            ResultSet rs1 = st1.executeQuery();
            if (rs1.next() && rs1.getInt(1) > 0) {
                return false;
            }

            PreparedStatement st2 = connection.prepareStatement(sql2);
            st2.setInt(1, spotId);
            ResultSet rs2 = st2.executeQuery();
            if (rs2.next() && rs2.getInt(1) > 0) {
                return false;
            }

            return true;
        } catch (SQLException e) {
            System.out.println("Lỗi canDeleteSpot: " + e.getMessage());
        }
        return false;
    }
}

package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.UUID;
import model.Role;
import model.User;

public class UserDAO extends DBContext {

    // ================= LOGIN =================
    public User login(String username, String password) {
        String sql = "SELECT u.*, r.RoleName FROM Users u "
                + "JOIN Roles r ON u.RoleID = r.RoleID "
                + "WHERE u.Username = ? AND u.Password = ? AND u.IsActive = 1";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, username);
            st.setString(2, password);
            ResultSet rs = st.executeQuery();

            if (rs.next()) {
                Role role = new Role(rs.getInt("RoleID"), rs.getString("RoleName"));

                return new User(
                        rs.getInt("UserID"),
                        rs.getString("Username"),
                        rs.getString("Password"),
                        rs.getString("FullName"),
                        rs.getString("Phone"),
                        rs.getString("Email"),
                        role,
                        rs.getBoolean("IsActive")
                );
            }
        } catch (SQLException e) {
            System.out.println("Lỗi login: " + e.getMessage());
        }
        return null;
    }

    // ================= CHECK EXISTS =================
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Username = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, username);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsByUsername: " + e.getMessage());
        }
        return false;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Email = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, email);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsByEmail: " + e.getMessage());
        }
        return false;
    }

    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Phone = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, phone);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsByPhone: " + e.getMessage());
        }
        return false;
    }

    public boolean existsByEmailExceptUser(String email, int userId) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Email = ? AND UserID <> ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, email);
            st.setInt(2, userId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsByEmailExceptUser: " + e.getMessage());
        }
        return false;
    }

    public boolean existsByPhoneExceptUser(String phone, int userId) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Phone = ? AND UserID <> ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, phone);
            st.setInt(2, userId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi existsByPhoneExceptUser: " + e.getMessage());
        }
        return false;
    }

    // ================= REGISTER =================
    public boolean register(String username, String password, String fullName, String phone, String email) {
        String sql = "INSERT INTO Users (Username, Password, FullName, Phone, Email, RoleID, IsActive) "
                + "VALUES (?, ?, ?, ?, ?, 3, 1)";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, username);
            st.setString(2, password);
            st.setString(3, fullName);
            st.setString(4, phone);
            st.setString(5, email);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi register: " + e.getMessage());
        }
        return false;
    }

    // ================= PROFILE =================
    public User getUserById(int userId) {
        String sql = "SELECT u.*, r.RoleName FROM Users u "
                + "JOIN Roles r ON u.RoleID = r.RoleID "
                + "WHERE u.UserID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, userId);
            ResultSet rs = st.executeQuery();

            if (rs.next()) {
                Role role = new Role(rs.getInt("RoleID"), rs.getString("RoleName"));

                return new User(
                        rs.getInt("UserID"),
                        rs.getString("Username"),
                        rs.getString("Password"),
                        rs.getString("FullName"),
                        rs.getString("Phone"),
                        rs.getString("Email"),
                        role,
                        rs.getBoolean("IsActive")
                );
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getUserById: " + e.getMessage());
        }
        return null;
    }

    public boolean updateProfile(int userId, String fullName, String phone, String email) {
        String sql = "UPDATE Users SET FullName = ?, Phone = ?, Email = ? WHERE UserID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, fullName);
            st.setString(2, phone);
            st.setString(3, email);
            st.setInt(4, userId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updateProfile: " + e.getMessage());
        }
        return false;
    }

    // ================= USER MANAGEMENT =================
    public java.util.List<User> getAllUsers() {
        java.util.List<User> list = new java.util.ArrayList<>();
        String sql = "SELECT u.*, r.RoleName FROM Users u "
                + "JOIN Roles r ON u.RoleID = r.RoleID "
                + "ORDER BY u.UserID DESC";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                Role role = new Role(rs.getInt("RoleID"), rs.getString("RoleName"));
                User user = new User(
                        rs.getInt("UserID"),
                        rs.getString("Username"),
                        rs.getString("Password"),
                        rs.getString("FullName"),
                        rs.getString("Phone"),
                        rs.getString("Email"),
                        role,
                        rs.getBoolean("IsActive")
                );
                list.add(user);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi getAllUsers: " + e.getMessage());
        }
        return list;
    }

    public boolean updateUserActiveStatus(int userId, boolean isActive) {
        String sql = "UPDATE Users SET IsActive = ? WHERE UserID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setBoolean(1, isActive);
            st.setInt(2, userId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi updateUserActiveStatus: " + e.getMessage());
        }
        return false;
    }

    // ================= CHANGE PASSWORD =================
    public boolean checkOldPassword(int userId, String oldPassword) {
        String sql = "SELECT COUNT(*) FROM Users WHERE UserID = ? AND Password = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, userId);
            st.setString(2, oldPassword);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi checkOldPassword: " + e.getMessage());
        }
        return false;
    }

    public boolean changePassword(int userId, String newPassword) {
        String sql = "UPDATE Users SET Password = ? WHERE UserID = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, newPassword);
            st.setInt(2, userId);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi changePassword: " + e.getMessage());
        }
        return false;
    }

    // ================= FORGOT PASSWORD =================
    public String createResetTokenByEmail(String email) {
        String findUserSql = "SELECT UserID FROM Users WHERE Email = ?";
        try {
            PreparedStatement st = connection.prepareStatement(findUserSql);
            st.setString(1, email);
            ResultSet rs = st.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("UserID");

                String token = UUID.randomUUID().toString();
                long expiryMillis = System.currentTimeMillis() + (15 * 60 * 1000);
                Timestamp expiryTime = new Timestamp(expiryMillis);

                String insertSql = "INSERT INTO PasswordResetTokens (UserID, Token, ExpiryTime, IsUsed) "
                        + "VALUES (?, ?, ?, 0)";

                PreparedStatement st2 = connection.prepareStatement(insertSql);
                st2.setInt(1, userId);
                st2.setString(2, token);
                st2.setTimestamp(3, expiryTime);

                int rows = st2.executeUpdate();
                if (rows > 0) {
                    return token;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi createResetToken: " + e.getMessage());
        }
        return null;
    }

    // ================= RESET PASSWORD =================
    public boolean resetPasswordByToken(String token, String newPassword) {
        String sql = "SELECT UserID, ExpiryTime, IsUsed FROM PasswordResetTokens WHERE Token = ?";
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setString(1, token);
            ResultSet rs = st.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("UserID");
                Timestamp expiry = rs.getTimestamp("ExpiryTime");
                boolean isUsed = rs.getBoolean("IsUsed");

                if (isUsed || expiry.before(new Timestamp(System.currentTimeMillis()))) {
                    return false;
                }

                if (changePassword(userId, newPassword)) {
                    String updateTokenSql = "UPDATE PasswordResetTokens SET IsUsed = 1 WHERE Token = ?";
                    PreparedStatement st2 = connection.prepareStatement(updateTokenSql);
                    st2.setString(1, token);
                    st2.executeUpdate();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi resetPassword: " + e.getMessage());
        }
        return false;
    }
}
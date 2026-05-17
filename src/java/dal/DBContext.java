package dal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBContext {
    protected Connection connection;

    public DBContext() {
        try {
            // Thay đổi URL, username, password để phù hợp với database trên máy của bạn
            String url = "jdbc:sqlserver://localhost:1433;databaseName=SmartParking";
            String username = "sa"; 
            String password = "123"; // Điền mật khẩu SQL Server của bạn
            
            
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException | SQLException ex) {
            System.out.println("Lỗi kết nối CSDL: " + ex.getMessage());
        }
    }
    
    
    public static void main(String[] args) {
        DBContext db = new DBContext();
        if (db.connection != null) {
            System.out.println("Kết nối CSDL QuanLyBaiDoXe thành công!");
        } else {
            System.out.println("Kết nối CSDL thất bại.");
        }
    }
}

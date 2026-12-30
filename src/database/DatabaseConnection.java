package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:sqlserver://localhost:1433;"
        + "databaseName=QLRapChieuPhim;"
        + "encrypt=true;"
        + "trustServerCertificate=true;";

    // Thay bằng tài khoản SQL Server của bạn
    private static final String USER = "sa";
    private static final String PASSWORD = "123456";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {

        try (Connection conn = getConnection()) {

            return conn != null && !conn.isClosed();

        } catch (SQLException e) {

            System.out.println("Lỗi kết nối SQL Server:");
            e.printStackTrace();

            return false;
        }
    }
}
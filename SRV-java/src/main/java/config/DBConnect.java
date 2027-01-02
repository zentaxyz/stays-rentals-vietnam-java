/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author Lenovo
 */
public class DBConnect {
    private static final String SERVER  = "localhost\\MSSQLSERVER";
    private static final String DB_NAME = "SRV-DB";

private static final String URL = "jdbc:sqlserver://" + SERVER
        + ";databaseName=" + DB_NAME
        + ";integratedSecurity=true;"
        + "encrypt=true;trustServerCertificate=true;";

    static {
    try {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    } catch (ClassNotFoundException e) {
        throw new RuntimeException("Khong tim thay SQLServerDriver. Hay kiem tra pom.xml!", e);
    }
}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Ket noi thanh cong toi database: " + conn.getCatalog());
            }
        } catch (SQLException e) {
            System.out.println("Ket noi that bai: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

package Connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Class quản lý kết nối đến SQL Server.
 * - Query_Db(sql)     : chạy câu SELECT, trả về ResultSet
 * - ExecuteQuery(sql) : chạy câu INSERT / UPDATE / DELETE
 * - closeConnection() : đóng kết nối khi dùng xong
 */
public class DBConnect {

    // ===== Thông tin kết nối: SỬA LẠI CHO ĐÚNG MÁY CỦA BẠN =====
    private static final String SERVER   = "localhost";      // tên server (hoặc localhost\\SQLEXPRESS)
    private static final String PORT     = "1433";           // cổng mặc định của SQL Server
    private static final String DATABASE = "QuanLyThuVien";  // tên CSDL
    private static final String USER     = "sa";             // tài khoản SQL Server
    private static final String PASSWORD = "123456";         // mật khẩu của tài khoản trên

    private static final String URL = "jdbc:sqlserver://" + SERVER + ":" + PORT
            + ";databaseName=" + DATABASE
            + ";encrypt=true;trustServerCertificate=true";

    private Connection conn = null;   // đối tượng kết nối
    private Statement stmt = null;    // đối tượng thực thi câu lệnh

    // Hàm khởi tạo: mở kết nối ngay khi tạo đối tượng DBConnect
    public DBConnect() {
        try {
            // Nạp driver của SQL Server (file mssql-jdbc-xxx.jar)
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("Không tìm thấy driver JDBC. Hãy thêm file mssql-jdbc.jar vào project!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Kết nối SQL Server thất bại: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Trả về đối tượng Connection (nếu form nào cần dùng trực tiếp)
    public Connection getConnection() {
        return conn;
    }

    // Kiểm tra đã kết nối được chưa
    public boolean isConnected() {
        try {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // Chạy câu lệnh SELECT, trả về ResultSet ("lấy hàng từ nhà máy đổ vào kho")
    public ResultSet Query_Db(String sql) throws SQLException {
        if (conn == null) {
            throw new SQLException("Chưa kết nối được với CSDL!");
        }
        stmt = conn.createStatement();
        return stmt.executeQuery(sql);
    }

    // Chạy câu lệnh INSERT / UPDATE / DELETE, trả về số dòng bị ảnh hưởng
    public int ExecuteQuery(String sql) throws SQLException {
        if (conn == null) {
            throw new SQLException("Chưa kết nối được với CSDL!");
        }
        stmt = conn.createStatement();
        return stmt.executeUpdate(sql);
    }

    // Đóng kết nối
    public void closeConnection() {
        try {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Hàm main dùng để TEST kết nối: chuột phải file này -> Run File
    public static void main(String[] args) {
        DBConnect db = new DBConnect();
        if (db.isConnected()) {
            System.out.println("Kết nối SQL Server thành công!");
            try {
                ResultSet rs = db.Query_Db("SELECT fldMa_sach, fldTen_sach FROM tblSach");
                while (rs.next()) {
                    System.out.println(rs.getString(1) + " - " + rs.getString(2));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            db.closeConnection();
        }
    }
}

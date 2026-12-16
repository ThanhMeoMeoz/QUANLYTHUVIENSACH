package GUI;

import Connect.DBConnect;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * Form đăng nhập: kiểm tra tài khoản trong bảng tblUser.
 */
public class frmLogin extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin, btnExit;

    public frmLogin() {
        initComponents();
    }

    // ===== Thiết kế giao diện =====
    private void initComponents() {
        setTitle("Đăng nhập - Phần mềm quản lý thư viện");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(430, 300);
        setLocationRelativeTo(null);   // hiện giữa màn hình
        setResizable(false);

        // Tiêu đề
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblTitle.setForeground(new Color(0, 102, 153));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        // Khung nhập tài khoản / mật khẩu
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        txtUser = new JTextField(15);
        txtPass = new JPasswordField(15);
        Util.addField(pnlForm, "Tên đăng nhập:", txtUser, 0, 0);
        Util.addField(pnlForm, "Mật khẩu:", txtPass, 0, 1);

        // Hai nút Login và Exit
        btnLogin = new JButton("Login");
        btnExit = new JButton("Exit");
        JPanel pnlButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlButton.add(btnLogin);
        pnlButton.add(btnExit);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(lblTitle, BorderLayout.NORTH);
        getContentPane().add(pnlForm, BorderLayout.CENTER);
        getContentPane().add(pnlButton, BorderLayout.SOUTH);

        // ===== Sự kiện =====
        btnLogin.addActionListener(e -> Login());
        txtPass.addActionListener(e -> Login());     // nhấn Enter ở ô mật khẩu cũng đăng nhập
        txtUser.addActionListener(e -> txtPass.requestFocus());
        btnExit.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Bạn có muốn thoát chương trình?",
                    "Thoát", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    // ===== Xử lý đăng nhập =====
    private void Login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }

        boolean thanhCong = false;
        String tenNguoiDung = "";
        String quyen = "";

        DBConnect conn = new DBConnect();
        try {
            String sql = "SELECT fldName, fldQuyen, fldPassword FROM tblUser "
                    + "WHERE fldUser = N'" + Util.q(user) + "'";
            ResultSet rs = conn.Query_Db(sql);
            // Kiểm tra mật khẩu bằng Java để phân biệt chữ hoa/thường
            if (rs.next() && pass.equals(rs.getString(3))) {
                thanhCong = true;
                tenNguoiDung = rs.getString(1);
                quyen = rs.getString(2);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không kết nối được CSDL!\n" + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            conn.closeConnection();
        }

        if (thanhCong) {
            frmMain main = new frmMain(tenNguoiDung, quyen);
            main.setVisible(true);
            this.dispose();   // đóng form đăng nhập
        } else {
            JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!",
                    "Đăng nhập thất bại", JOptionPane.WARNING_MESSAGE);
            txtPass.setText("");
            txtPass.requestFocus();
        }
    }

    // ===== Hàm main: chạy chương trình từ đây =====
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        java.awt.EventQueue.invokeLater(() -> new frmLogin().setVisible(true));
    }
}

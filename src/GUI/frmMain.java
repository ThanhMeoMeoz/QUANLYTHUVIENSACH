package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Form giao diện chính: có thanh menu, thanh công cụ và vùng làm việc (JDesktopPane)
 * để mở các form con (JInternalFrame).
 */
public class frmMain extends JFrame {

    private JDesktopPane desktop;
    private String tenNguoiDung;
    private String quyen;

    public frmMain(String tenNguoiDung, String quyen) {
        this.tenNguoiDung = tenNguoiDung;
        this.quyen = quyen;
        initComponents();
    }

    // ===== Thiết kế giao diện =====
    private void initComponents() {
        setTitle("PHẦN MỀM QUẢN LÝ THƯ VIỆN SÁCH");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // ----- Thanh menu -----
        JMenuBar menuBar = new JMenuBar();

        JMenu mnuHeThong = new JMenu("Hệ thống");
        JMenuItem miDangXuat = new JMenuItem("Đăng xuất");
        JMenuItem miThoat = new JMenuItem("Thoát");
        mnuHeThong.add(miDangXuat);
        mnuHeThong.addSeparator();
        mnuHeThong.add(miThoat);

        JMenu mnuQuanLy = new JMenu("Quản lý");
        JMenuItem miSach = new JMenuItem("Quản lý sách");
        JMenuItem miDocGia = new JMenuItem("Quản lý độc giả");
        JMenuItem miMuonTra = new JMenuItem("Mượn - Trả sách");
        mnuQuanLy.add(miSach);
        mnuQuanLy.add(miDocGia);
        mnuQuanLy.addSeparator();
        mnuQuanLy.add(miMuonTra);

        JMenu mnuTroGiup = new JMenu("Trợ giúp");
        JMenuItem miGioiThieu = new JMenuItem("Giới thiệu");
        mnuTroGiup.add(miGioiThieu);

        menuBar.add(mnuHeThong);
        menuBar.add(mnuQuanLy);
        menuBar.add(mnuTroGiup);
        setJMenuBar(menuBar);

        // ----- Thanh công cụ (nút bấm nhanh) -----
        JButton btnSach = new JButton("Quản lý sách");
        JButton btnDocGia = new JButton("Quản lý độc giả");
        JButton btnMuonTra = new JButton("Mượn - Trả sách");
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlToolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        pnlToolbar.add(btnSach);
        pnlToolbar.add(btnDocGia);
        pnlToolbar.add(btnMuonTra);

        // ----- Vùng làm việc -----
        desktop = new JDesktopPane();
        desktop.setBackground(new Color(214, 228, 240));

        // ----- Thanh trạng thái -----
        JLabel lblStatus = new JLabel("  Xin chào: " + tenNguoiDung + "  |  Quyền: " + quyen);
        lblStatus.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pnlToolbar, BorderLayout.NORTH);
        getContentPane().add(desktop, BorderLayout.CENTER);
        getContentPane().add(lblStatus, BorderLayout.SOUTH);

        // ===== Sự kiện =====
        miSach.addActionListener(e -> moForm("sach"));
        btnSach.addActionListener(e -> moForm("sach"));
        miDocGia.addActionListener(e -> moForm("docgia"));
        btnDocGia.addActionListener(e -> moForm("docgia"));
        miMuonTra.addActionListener(e -> moForm("muontra"));
        btnMuonTra.addActionListener(e -> moForm("muontra"));

        miDangXuat.addActionListener(e -> DangXuat());
        miThoat.addActionListener(e -> Thoat());
        miGioiThieu.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "PHẦN MỀM QUẢN LÝ THƯ VIỆN SÁCH\n"
                + "Đồ án môn Lập trình Java\n"
                + "Công nghệ: Java Swing + SQL Server (JDBC)\n"
                + "Chức năng: Quản lý sách, độc giả, mượn - trả sách",
                "Giới thiệu", JOptionPane.INFORMATION_MESSAGE));

        // Bấm dấu X của cửa sổ cũng hỏi xác nhận thoát
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent evt) {
                Thoat();
            }
        });
    }

    // ===== Mở form con trong vùng làm việc (mỗi form chỉ mở 1 lần) =====
    private void moForm(String ten) {
        // Nếu form đã mở rồi thì chỉ đưa lên phía trước
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (ten.equals(f.getName()) && !f.isClosed()) {
                try {
                    f.setIcon(false);
                    f.setSelected(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                f.toFront();
                return;
            }
        }

        JInternalFrame f = null;
        if (ten.equals("sach")) {
            f = new frmQuanLySach();
        } else if (ten.equals("docgia")) {
            f = new frmQuanLyDocGia();
        } else if (ten.equals("muontra")) {
            f = new frmMuonTra();
        }
        if (f == null) {
            return;
        }
        f.setName(ten);
        desktop.add(f);
        f.setVisible(true);
        try {
            f.setSelected(true);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void DangXuat() {
        int c = JOptionPane.showConfirmDialog(this, "Bạn có muốn đăng xuất?",
                "Đăng xuất", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            this.dispose();
            new frmLogin().setVisible(true);
        }
    }

    private void Thoat() {
        int c = JOptionPane.showConfirmDialog(this, "Bạn có muốn thoát chương trình?",
                "Thoát", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}

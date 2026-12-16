package GUI;

import Connect.DBConnect;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Form quản lý độc giả: Thêm - Sửa - Xóa - Tìm kiếm - Làm mới.
 */
public class frmQuanLyDocGia extends JInternalFrame {

    private JTextField txtMaDG, txtHoTen, txtNgaySinh, txtDiaChi, txtSDT, txtEmail, txtTimKiem;
    private JRadioButton rdoNam, rdoNu;
    private JButton btnAdd, btnUpdate, btnDelete, btnReset, btnSearch;
    private JTable tblDocGia;
    private DefaultTableModel model;

    public frmQuanLyDocGia() {
        initComponents();
        LoadData("");
    }

    // ===== Thiết kế giao diện =====
    private void initComponents() {
        setTitle("Quản lý độc giả");
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBounds(40, 40, 960, 580);

        JLabel lblTitle = new JLabel("QUẢN LÝ ĐỘC GIẢ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 102, 153));

        txtMaDG = new JTextField(12);
        txtHoTen = new JTextField(20);
        txtNgaySinh = new JTextField(12);
        txtNgaySinh.setToolTipText("Nhập theo định dạng dd/MM/yyyy, ví dụ 15/03/2003");
        txtDiaChi = new JTextField(20);
        txtSDT = new JTextField(12);
        txtEmail = new JTextField(20);

        rdoNam = new JRadioButton("Nam", true);
        rdoNu = new JRadioButton("Nữ");
        ButtonGroup nhomGT = new ButtonGroup();
        nhomGT.add(rdoNam);
        nhomGT.add(rdoNu);
        JPanel pnlGioiTinh = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlGioiTinh.add(rdoNam);
        pnlGioiTinh.add(rdoNu);

        JPanel pnlForm = Util.newFormPanel();
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin độc giả"));
        Util.addField(pnlForm, "Mã độc giả:", txtMaDG, 0, 0);
        Util.addField(pnlForm, "Họ và tên:", txtHoTen, 0, 1);
        Util.addField(pnlForm, "Ngày sinh (dd/MM/yyyy):", txtNgaySinh, 0, 2);
        Util.addField(pnlForm, "Giới tính:", pnlGioiTinh, 0, 3);
        Util.addField(pnlForm, "Địa chỉ:", txtDiaChi, 1, 0);
        Util.addField(pnlForm, "Số điện thoại:", txtSDT, 1, 1);
        Util.addField(pnlForm, "Email:", txtEmail, 1, 2);

        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnReset = new JButton("Reset");
        JPanel pnlButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        pnlButton.add(btnAdd);
        pnlButton.add(btnUpdate);
        pnlButton.add(btnDelete);
        pnlButton.add(btnReset);

        txtTimKiem = new JTextField(25);
        btnSearch = new JButton("Tìm kiếm");
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlSearch.setBorder(BorderFactory.createTitledBorder("Tìm kiếm"));
        pnlSearch.add(new JLabel("Nhập mã, họ tên hoặc số điện thoại:"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnSearch);

        JPanel pnlMid = new JPanel(new BorderLayout());
        pnlMid.add(pnlButton, BorderLayout.NORTH);
        pnlMid.add(pnlSearch, BorderLayout.SOUTH);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(lblTitle, BorderLayout.NORTH);
        pnlTop.add(pnlForm, BorderLayout.CENTER);
        pnlTop.add(pnlMid, BorderLayout.SOUTH);

        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        model.addColumn("Mã độc giả");
        model.addColumn("Họ và tên");
        model.addColumn("Ngày sinh");
        model.addColumn("Giới tính");
        model.addColumn("Địa chỉ");
        model.addColumn("Số điện thoại");
        model.addColumn("Email");
        tblDocGia = new JTable(model);
        tblDocGia.setRowHeight(22);
        tblDocGia.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDocGia.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));

        getContentPane().setLayout(new BorderLayout(5, 5));
        getContentPane().add(pnlTop, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(tblDocGia), BorderLayout.CENTER);

        // ===== Sự kiện =====
        btnAdd.addActionListener(e -> ExecuteData("insert"));
        btnUpdate.addActionListener(e -> ExecuteData("update"));
        btnDelete.addActionListener(e -> ExecuteData("delete"));
        btnReset.addActionListener(e -> {
            txtTimKiem.setText("");
            ResetForm();
            LoadData("");
        });
        btnSearch.addActionListener(e -> TimKiem());
        txtTimKiem.addActionListener(e -> TimKiem());

        tblDocGia.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblDocGiaMouseClicked();
            }
        });
    }

    // ===== Đổ dữ liệu lên JTable =====
    private void LoadData(String tuKhoa) {
        model.setRowCount(0);
        DBConnect conn = new DBConnect();
        try {
            String sql = "SELECT fldMa_dg, fldHo_va_ten, fldNgay_sinh, fldGioi_tinh, fldDia_chi, fldSDT, fldEmail "
                    + "FROM tblDocGia ";
            if (!tuKhoa.isEmpty()) {
                String k = Util.q(tuKhoa);
                sql += "WHERE fldMa_dg LIKE N'%" + k + "%' OR fldHo_va_ten LIKE N'%" + k + "%' "
                        + "OR fldSDT LIKE N'%" + k + "%' ";
            }
            sql += "ORDER BY fldMa_dg";

            ResultSet rs = conn.Query_Db(sql);
            while (rs.next()) {
                Object[] row = new Object[7];
                row[0] = rs.getString(1);
                row[1] = rs.getString(2);
                row[2] = rs.getString(3);
                row[3] = rs.getBoolean(4) ? "Nam" : "Nữ";   // bit 1 = Nam, 0 = Nữ
                row[4] = rs.getString(5);
                row[5] = rs.getString(6);
                row[6] = rs.getString(7);
                model.addRow(row);
            }
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }

    // ===== Tìm kiếm =====
    private void TimKiem() {
        LoadData(txtTimKiem.getText().trim());
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy độc giả nào phù hợp!");
        }
    }

    // ===== Click vào bảng -> đổ dữ liệu lên các ô nhập =====
    private void tblDocGiaMouseClicked() {
        int r = tblDocGia.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMaDG.setText(giaTri(r, 0));
        txtHoTen.setText(giaTri(r, 1));
        txtNgaySinh.setText(giaTri(r, 2));
        if (giaTri(r, 3).equals("Nam")) {
            rdoNam.setSelected(true);
        } else {
            rdoNu.setSelected(true);
        }
        txtDiaChi.setText(giaTri(r, 4));
        txtSDT.setText(giaTri(r, 5));
        txtEmail.setText(giaTri(r, 6));
        txtMaDG.setEditable(false);
    }

    // Lấy giá trị 1 ô trong bảng, nếu null thì trả về chuỗi rỗng
    private String giaTri(int row, int col) {
        Object o = model.getValueAt(row, col);
        return (o == null) ? "" : o.toString();
    }

    // ===== Xóa trắng các ô nhập =====
    private void ResetForm() {
        txtMaDG.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtDiaChi.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        rdoNam.setSelected(true);
        txtMaDG.setEditable(true);
        tblDocGia.clearSelection();
        txtMaDG.requestFocus();
    }

    // ===== Kiểm tra dữ liệu nhập vào =====
    private boolean KiemTraDuLieu() {
        if (txtMaDG.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã độc giả không được để trống!");
            txtMaDG.requestFocus();
            return false;
        }
        if (txtHoTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ và tên không được để trống!");
            txtHoTen.requestFocus();
            return false;
        }
        String ns = txtNgaySinh.getText().trim();
        if (!Util.laNgayHopLe(ns)) {
            JOptionPane.showMessageDialog(this, "Ngày sinh không hợp lệ! Nhập theo dạng dd/MM/yyyy (ví dụ 15/03/2003).");
            txtNgaySinh.requestFocus();
            return false;
        }
        try {
            if (Util.layNgay(ns).after(new Date())) {
                JOptionPane.showMessageDialog(this, "Ngày sinh không được lớn hơn ngày hiện tại!");
                txtNgaySinh.requestFocus();
                return false;
            }
        } catch (Exception ex) {
            return false;
        }
        String sdt = txtSDT.getText().trim();
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại phải gồm 9 đến 11 chữ số!");
            txtSDT.requestFocus();
            return false;
        }
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            JOptionPane.showMessageDialog(this, "Email không đúng định dạng!");
            txtEmail.requestFocus();
            return false;
        }
        return true;
    }

    // ===== Xử lý chung cho Thêm / Sửa / Xóa =====
    private void ExecuteData(String type) {
        if ((type.equals("update") || type.equals("delete")) && txtMaDG.isEditable()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một độc giả trong bảng!");
            return;
        }
        if (type.equals("insert") || type.equals("update")) {
            if (!KiemTraDuLieu()) {
                return;
            }
        }
        if (type.equals("delete")) {
            int c = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa độc giả '" + txtHoTen.getText().trim() + "' không?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String maDG = Util.q(txtMaDG.getText());
        String hoTen = Util.q(txtHoTen.getText());
        String ngaySinh = Util.q(txtNgaySinh.getText());
        int gioiTinh = rdoNam.isSelected() ? 1 : 0;
        String diaChi = Util.q(txtDiaChi.getText());
        String sdt = Util.q(txtSDT.getText());
        String email = Util.q(txtEmail.getText());

        String sql = null;
        if (type.equals("insert")) {
            sql = "INSERT INTO tblDocGia(fldMa_dg, fldHo_va_ten, fldNgay_sinh, fldGioi_tinh, fldDia_chi, fldSDT, fldEmail)\n"
                    + "VALUES(N'" + maDG + "', N'" + hoTen + "', '" + ngaySinh + "', " + gioiTinh + ", N'" + diaChi
                    + "', N'" + sdt + "', N'" + email + "')";
        }
        if (type.equals("update")) {
            sql = "UPDATE tblDocGia SET fldHo_va_ten = N'" + hoTen + "', fldNgay_sinh = '" + ngaySinh + "', "
                    + "fldGioi_tinh = " + gioiTinh + ", fldDia_chi = N'" + diaChi + "', fldSDT = N'" + sdt + "', "
                    + "fldEmail = N'" + email + "'\n"
                    + "WHERE fldMa_dg = N'" + maDG + "'";
        }
        if (type.equals("delete")) {
            sql = "DELETE FROM tblDocGia WHERE fldMa_dg = N'" + maDG + "'";
        }

        DBConnect conn = new DBConnect();
        try {
            conn.ExecuteQuery(sql);
            if (type.equals("insert")) {
                JOptionPane.showMessageDialog(this, "Bạn đã thêm một độc giả thành công!");
            }
            if (type.equals("update")) {
                JOptionPane.showMessageDialog(this, "Bạn đã cập nhật độc giả thành công!");
            }
            if (type.equals("delete")) {
                JOptionPane.showMessageDialog(this, "Bạn đã xóa một độc giả thành công!");
            }
            ResetForm();
            LoadData(txtTimKiem.getText().trim());
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }
}

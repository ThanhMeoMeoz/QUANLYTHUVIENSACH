package GUI;

import Connect.DBConnect;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Form quản lý sách: Thêm - Sửa - Xóa - Tìm kiếm - Làm mới.
 * Bảng liên kết: tblSach INNER JOIN tblTheLoai.
 */
public class frmQuanLySach extends JInternalFrame {

    private JTextField txtMaSach, txtTenSach, txtTacGia, txtNhaXB, txtNamXB, txtSoLuong, txtGiaTien, txtTimKiem;
    private JComboBox<Util.Item> cboTheLoai;
    private JButton btnAdd, btnUpdate, btnDelete, btnReset, btnSearch;
    private JTable tblSach;
    private DefaultTableModel model;

    public frmQuanLySach() {
        initComponents();
        LoadTheLoai();
        LoadData("");
    }

    // ===== Thiết kế giao diện =====
    private void initComponents() {
        setTitle("Quản lý sách");
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBounds(20, 20, 960, 600);

        // Tiêu đề
        JLabel lblTitle = new JLabel("QUẢN LÝ SÁCH", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 102, 153));

        // Khung nhập thông tin sách
        txtMaSach = new JTextField(12);
        txtTenSach = new JTextField(20);
        txtTacGia = new JTextField(20);
        cboTheLoai = new JComboBox<>();
        txtNhaXB = new JTextField(20);
        txtNamXB = new JTextField(10);
        txtSoLuong = new JTextField(10);
        txtGiaTien = new JTextField(10);

        JPanel pnlForm = Util.newFormPanel();
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin sách"));
        Util.addField(pnlForm, "Mã sách:", txtMaSach, 0, 0);
        Util.addField(pnlForm, "Tên sách:", txtTenSach, 0, 1);
        Util.addField(pnlForm, "Tác giả:", txtTacGia, 0, 2);
        Util.addField(pnlForm, "Thể loại:", cboTheLoai, 0, 3);
        Util.addField(pnlForm, "Nhà xuất bản:", txtNhaXB, 1, 0);
        Util.addField(pnlForm, "Năm xuất bản:", txtNamXB, 1, 1);
        Util.addField(pnlForm, "Số lượng:", txtSoLuong, 1, 2);
        Util.addField(pnlForm, "Giá tiền (VNĐ):", txtGiaTien, 1, 3);

        // Các nút chức năng
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnReset = new JButton("Reset");
        JPanel pnlButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        pnlButton.add(btnAdd);
        pnlButton.add(btnUpdate);
        pnlButton.add(btnDelete);
        pnlButton.add(btnReset);

        // Khung tìm kiếm
        txtTimKiem = new JTextField(25);
        btnSearch = new JButton("Tìm kiếm");
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlSearch.setBorder(BorderFactory.createTitledBorder("Tìm kiếm"));
        pnlSearch.add(new JLabel("Nhập mã hoặc tên sách:"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnSearch);

        JPanel pnlMid = new JPanel(new BorderLayout());
        pnlMid.add(pnlButton, BorderLayout.NORTH);
        pnlMid.add(pnlSearch, BorderLayout.SOUTH);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(lblTitle, BorderLayout.NORTH);
        pnlTop.add(pnlForm, BorderLayout.CENTER);
        pnlTop.add(pnlMid, BorderLayout.SOUTH);

        // Bảng dữ liệu
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // không cho sửa trực tiếp trên bảng
            }
        };
        model.addColumn("Mã sách");
        model.addColumn("Tên sách");
        model.addColumn("Tác giả");
        model.addColumn("Mã TL");
        model.addColumn("Thể loại");
        model.addColumn("Nhà xuất bản");
        model.addColumn("Năm XB");
        model.addColumn("Số lượng");
        model.addColumn("Giá tiền");
        tblSach = new JTable(model);
        tblSach.setRowHeight(22);
        tblSach.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSach.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));

        getContentPane().setLayout(new BorderLayout(5, 5));
        getContentPane().add(pnlTop, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(tblSach), BorderLayout.CENTER);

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

        // Click vào dòng trên bảng -> đổ dữ liệu lên các ô nhập
        tblSach.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblSachMouseClicked();
            }
        });
    }

    // ===== Đổ danh sách thể loại vào ComboBox =====
    private void LoadTheLoai() {
        cboTheLoai.removeAllItems();
        DBConnect conn = new DBConnect();
        try {
            ResultSet rs = conn.Query_Db("SELECT fldMa_tl, fldTen_tl FROM tblTheLoai ORDER BY fldTen_tl");
            while (rs.next()) {
                cboTheLoai.addItem(new Util.Item(rs.getString(1), rs.getString(2)));
            }
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }

    // ===== Đổ dữ liệu từ SQL Server lên JTable (INNER JOIN 2 bảng) =====
    private void LoadData(String tuKhoa) {
        model.setRowCount(0);   // xóa dữ liệu cũ trên bảng
        DBConnect conn = new DBConnect();
        try {
            String sql = "SELECT s.fldMa_sach, s.fldTen_sach, s.fldTac_gia, s.fldMa_tl, t.fldTen_tl, "
                    + "s.fldNha_xb, s.fldNam_xb, s.fldSo_luong, s.fldGia_tien "
                    + "FROM tblSach s INNER JOIN tblTheLoai t ON s.fldMa_tl = t.fldMa_tl ";
            if (!tuKhoa.isEmpty()) {
                sql += "WHERE s.fldMa_sach LIKE N'%" + Util.q(tuKhoa) + "%' "
                        + "OR s.fldTen_sach LIKE N'%" + Util.q(tuKhoa) + "%' ";
            }
            sql += "ORDER BY s.fldMa_sach";

            ResultSet rs = conn.Query_Db(sql);
            while (rs.next()) {
                Object[] row = new Object[9];
                row[0] = rs.getString(1);
                row[1] = rs.getString(2);
                row[2] = rs.getString(3);
                row[3] = rs.getString(4);
                row[4] = rs.getString(5);
                row[5] = rs.getString(6);
                row[6] = rs.getInt(7);
                row[7] = rs.getInt(8);
                row[8] = (long) rs.getDouble(9);   // bỏ phần thập phân của giá tiền
                model.addRow(row);
            }
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }

    // ===== Tìm kiếm theo mã / tên sách =====
    private void TimKiem() {
        String tuKhoa = txtTimKiem.getText().trim();
        LoadData(tuKhoa);
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sách nào phù hợp!");
        }
    }

    // ===== Click vào bảng -> đổ dữ liệu lên các ô nhập =====
    private void tblSachMouseClicked() {
        int r = tblSach.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMaSach.setText(model.getValueAt(r, 0).toString());
        txtTenSach.setText(model.getValueAt(r, 1).toString());
        txtTacGia.setText(model.getValueAt(r, 2) == null ? "" : model.getValueAt(r, 2).toString());
        Util.chonTheoMa(cboTheLoai, model.getValueAt(r, 3).toString());
        txtNhaXB.setText(model.getValueAt(r, 5) == null ? "" : model.getValueAt(r, 5).toString());
        txtNamXB.setText(model.getValueAt(r, 6).toString());
        txtSoLuong.setText(model.getValueAt(r, 7).toString());
        txtGiaTien.setText(model.getValueAt(r, 8).toString());
        txtMaSach.setEditable(false);   // không cho đổi khóa chính khi đang sửa
    }

    // ===== Xóa trắng các ô nhập =====
    private void ResetForm() {
        txtMaSach.setText("");
        txtTenSach.setText("");
        txtTacGia.setText("");
        txtNhaXB.setText("");
        txtNamXB.setText("");
        txtSoLuong.setText("");
        txtGiaTien.setText("");
        if (cboTheLoai.getItemCount() > 0) {
            cboTheLoai.setSelectedIndex(0);
        }
        txtMaSach.setEditable(true);
        tblSach.clearSelection();
        txtMaSach.requestFocus();
    }

    // ===== Kiểm tra dữ liệu nhập vào =====
    private boolean KiemTraDuLieu() {
        if (txtMaSach.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã sách không được để trống!");
            txtMaSach.requestFocus();
            return false;
        }
        if (txtTenSach.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên sách không được để trống!");
            txtTenSach.requestFocus();
            return false;
        }
        if (cboTheLoai.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thể loại!");
            return false;
        }
        try {
            int nam = Integer.parseInt(txtNamXB.getText().trim());
            if (nam < 1000 || nam > 2100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Năm xuất bản phải là số nguyên từ 1000 đến 2100!");
            txtNamXB.requestFocus();
            return false;
        }
        try {
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            if (sl < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên không âm!");
            txtSoLuong.requestFocus();
            return false;
        }
        try {
            long gia = Long.parseLong(txtGiaTien.getText().trim());
            if (gia < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá tiền phải là số nguyên không âm!");
            txtGiaTien.requestFocus();
            return false;
        }
        return true;
    }

    // ===== Xử lý chung cho Thêm / Sửa / Xóa =====
    private void ExecuteData(String type) {
        // Sửa và xóa bắt buộc phải chọn 1 dòng trên bảng trước
        if ((type.equals("update") || type.equals("delete")) && txtMaSach.isEditable()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một cuốn sách trong bảng!");
            return;
        }
        if (type.equals("insert") || type.equals("update")) {
            if (!KiemTraDuLieu()) {
                return;
            }
        }
        if (type.equals("delete")) {
            int c = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa sách '" + txtTenSach.getText().trim() + "' không?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String maSach = Util.q(txtMaSach.getText());
        String tenSach = Util.q(txtTenSach.getText());
        String tacGia = Util.q(txtTacGia.getText());
        Util.Item tl = (Util.Item) cboTheLoai.getSelectedItem();
        String maTL = (tl == null) ? "" : Util.q(tl.ma);
        String nhaXB = Util.q(txtNhaXB.getText());
        String namXB = txtNamXB.getText().trim();
        String soLuong = txtSoLuong.getText().trim();
        String giaTien = txtGiaTien.getText().trim();

        String sql = null;
        if (type.equals("insert")) {
            sql = "INSERT INTO tblSach(fldMa_sach, fldTen_sach, fldTac_gia, fldMa_tl, fldNha_xb, fldNam_xb, fldSo_luong, fldGia_tien)\n"
                    + "VALUES(N'" + maSach + "', N'" + tenSach + "', N'" + tacGia + "', N'" + maTL + "', N'" + nhaXB + "', "
                    + namXB + ", " + soLuong + ", " + giaTien + ")";
        }
        if (type.equals("update")) {
            sql = "UPDATE tblSach SET fldTen_sach = N'" + tenSach + "', fldTac_gia = N'" + tacGia + "', "
                    + "fldMa_tl = N'" + maTL + "', fldNha_xb = N'" + nhaXB + "', fldNam_xb = " + namXB + ", "
                    + "fldSo_luong = " + soLuong + ", fldGia_tien = " + giaTien + "\n"
                    + "WHERE fldMa_sach = N'" + maSach + "'";
        }
        if (type.equals("delete")) {
            sql = "DELETE FROM tblSach WHERE fldMa_sach = N'" + maSach + "'";
        }

        DBConnect conn = new DBConnect();
        try {
            conn.ExecuteQuery(sql);
            if (type.equals("insert")) {
                JOptionPane.showMessageDialog(this, "Bạn đã thêm một cuốn sách thành công!");
            }
            if (type.equals("update")) {
                JOptionPane.showMessageDialog(this, "Bạn đã cập nhật sách thành công!");
            }
            if (type.equals("delete")) {
                JOptionPane.showMessageDialog(this, "Bạn đã xóa một cuốn sách thành công!");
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

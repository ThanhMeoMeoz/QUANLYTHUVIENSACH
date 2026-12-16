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
 * Form quản lý mượn - trả sách.
 * - Add    : lập phiếu mượn mới (trừ số lượng sách trong kho)
 * - Update : sửa ngày mượn / ngày hẹn trả của phiếu đang mượn
 * - Trả sách: đánh dấu đã trả (cộng lại số lượng sách vào kho)
 * - Delete : xóa phiếu (nếu phiếu đang mượn thì trả lại số lượng vào kho)
 * - Tìm kiếm theo mã phiếu / tên độc giả / tên sách
 */
public class frmMuonTra extends JInternalFrame {

    private static final String DANG_MUON = "Đang mượn";
    private static final String DA_TRA = "Đã trả";

    private JTextField txtMaPM, txtNgayMuon, txtNgayHenTra, txtNgayTra, txtSoLuong, txtTrangThai, txtTimKiem;
    private JComboBox<Util.Item> cboDocGia, cboSach;
    private JButton btnAdd, btnUpdate, btnReturn, btnDelete, btnReset, btnSearch;
    private JTable tblPhieu;
    private DefaultTableModel model;

    public frmMuonTra() {
        initComponents();
        LoadDocGia();
        LoadSach();
        LoadData("");
        ResetForm();
    }

    // ===== Thiết kế giao diện =====
    private void initComponents() {
        setTitle("Quản lý mượn - trả sách");
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBounds(60, 60, 1020, 620);

        JLabel lblTitle = new JLabel("QUẢN LÝ MƯỢN - TRẢ SÁCH", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 102, 153));

        txtMaPM = new JTextField(12);
        txtMaPM.setEditable(false);          // mã phiếu được tạo tự động
        cboDocGia = new JComboBox<>();
        cboSach = new JComboBox<>();
        txtSoLuong = new JTextField(8);
        txtNgayMuon = new JTextField(12);
        txtNgayHenTra = new JTextField(12);
        txtNgayTra = new JTextField(12);
        txtNgayTra.setEditable(false);       // ngày trả được ghi khi bấm "Trả sách"
        txtTrangThai = new JTextField(12);
        txtTrangThai.setEditable(false);

        JPanel pnlForm = Util.newFormPanel();
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin phiếu mượn"));
        Util.addField(pnlForm, "Mã phiếu:", txtMaPM, 0, 0);
        Util.addField(pnlForm, "Độc giả:", cboDocGia, 0, 1);
        Util.addField(pnlForm, "Sách:", cboSach, 0, 2);
        Util.addField(pnlForm, "Số lượng mượn:", txtSoLuong, 0, 3);
        Util.addField(pnlForm, "Ngày mượn (dd/MM/yyyy):", txtNgayMuon, 1, 0);
        Util.addField(pnlForm, "Ngày hẹn trả:", txtNgayHenTra, 1, 1);
        Util.addField(pnlForm, "Ngày trả thực tế:", txtNgayTra, 1, 2);
        Util.addField(pnlForm, "Trạng thái:", txtTrangThai, 1, 3);

        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnReturn = new JButton("Trả sách");
        btnDelete = new JButton("Delete");
        btnReset = new JButton("Reset");
        JPanel pnlButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        pnlButton.add(btnAdd);
        pnlButton.add(btnUpdate);
        pnlButton.add(btnReturn);
        pnlButton.add(btnDelete);
        pnlButton.add(btnReset);

        txtTimKiem = new JTextField(25);
        btnSearch = new JButton("Tìm kiếm");
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlSearch.setBorder(BorderFactory.createTitledBorder("Tìm kiếm"));
        pnlSearch.add(new JLabel("Nhập mã phiếu, tên độc giả hoặc tên sách:"));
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
        model.addColumn("Mã phiếu");
        model.addColumn("Mã ĐG");
        model.addColumn("Độc giả");
        model.addColumn("Mã sách");
        model.addColumn("Tên sách");
        model.addColumn("Ngày mượn");
        model.addColumn("Hẹn trả");
        model.addColumn("Ngày trả");
        model.addColumn("SL");
        model.addColumn("Trạng thái");
        tblPhieu = new JTable(model);
        tblPhieu.setRowHeight(22);
        tblPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhieu.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));

        getContentPane().setLayout(new BorderLayout(5, 5));
        getContentPane().add(pnlTop, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(tblPhieu), BorderLayout.CENTER);

        // ===== Sự kiện =====
        btnAdd.addActionListener(e -> ExecuteData("insert"));
        btnUpdate.addActionListener(e -> ExecuteData("update"));
        btnReturn.addActionListener(e -> ExecuteData("return"));
        btnDelete.addActionListener(e -> ExecuteData("delete"));
        btnReset.addActionListener(e -> {
            txtTimKiem.setText("");
            LoadSach();
            ResetForm();
            LoadData("");
        });
        btnSearch.addActionListener(e -> TimKiem());
        txtTimKiem.addActionListener(e -> TimKiem());

        tblPhieu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblPhieuMouseClicked();
            }
        });
    }

    // ===== Đổ danh sách độc giả vào ComboBox =====
    private void LoadDocGia() {
        cboDocGia.removeAllItems();
        DBConnect conn = new DBConnect();
        try {
            ResultSet rs = conn.Query_Db("SELECT fldMa_dg, fldHo_va_ten FROM tblDocGia ORDER BY fldHo_va_ten");
            while (rs.next()) {
                cboDocGia.addItem(new Util.Item(rs.getString(1), rs.getString(1) + " - " + rs.getString(2)));
            }
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }

    // ===== Đổ danh sách sách (kèm số lượng còn) vào ComboBox =====
    private void LoadSach() {
        Util.Item dangChon = (Util.Item) cboSach.getSelectedItem();
        cboSach.removeAllItems();
        DBConnect conn = new DBConnect();
        try {
            ResultSet rs = conn.Query_Db("SELECT fldMa_sach, fldTen_sach, fldSo_luong FROM tblSach ORDER BY fldTen_sach");
            while (rs.next()) {
                String text = rs.getString(1) + " - " + rs.getString(2) + " (còn " + rs.getInt(3) + ")";
                cboSach.addItem(new Util.Item(rs.getString(1), text));
            }
            if (dangChon != null) {
                Util.chonTheoMa(cboSach, dangChon.ma);   // giữ lại mục đang chọn
            }
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }

    // ===== Đổ dữ liệu lên JTable (INNER JOIN 3 bảng) =====
    private void LoadData(String tuKhoa) {
        model.setRowCount(0);
        DBConnect conn = new DBConnect();
        try {
            String sql = "SELECT pm.fldMa_pm, pm.fldMa_dg, dg.fldHo_va_ten, pm.fldMa_sach, s.fldTen_sach, "
                    + "pm.fldNgay_muon, pm.fldNgay_hen_tra, pm.fldNgay_tra, pm.fldSo_luong, pm.fldTrang_thai "
                    + "FROM tblPhieuMuon pm "
                    + "INNER JOIN tblDocGia dg ON pm.fldMa_dg = dg.fldMa_dg "
                    + "INNER JOIN tblSach s ON pm.fldMa_sach = s.fldMa_sach ";
            if (!tuKhoa.isEmpty()) {
                String k = Util.q(tuKhoa);
                sql += "WHERE pm.fldMa_pm LIKE N'%" + k + "%' OR dg.fldHo_va_ten LIKE N'%" + k + "%' "
                        + "OR s.fldTen_sach LIKE N'%" + k + "%' ";
            }
            sql += "ORDER BY pm.fldMa_pm";

            ResultSet rs = conn.Query_Db(sql);
            while (rs.next()) {
                Object[] row = new Object[10];
                row[0] = rs.getString(1);
                row[1] = rs.getString(2);
                row[2] = rs.getString(3);
                row[3] = rs.getString(4);
                row[4] = rs.getString(5);
                row[5] = rs.getString(6);
                row[6] = rs.getString(7);
                row[7] = rs.getString(8) == null ? "" : rs.getString(8);   // chưa trả thì để trống
                row[8] = rs.getInt(9);
                row[9] = rs.getString(10);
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
            JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu mượn nào phù hợp!");
        }
    }

    // ===== Tạo mã phiếu mới tự động: PM001, PM002, ... =====
    private String TaoMaPM() {
        String ma = "PM001";
        DBConnect conn = new DBConnect();
        try {
            ResultSet rs = conn.Query_Db(
                    "SELECT MAX(TRY_CAST(SUBSTRING(fldMa_pm, 3, 10) AS INT)) FROM tblPhieuMuon");
            if (rs.next()) {
                int max = rs.getInt(1);   // NULL sẽ trả về 0
                ma = String.format("PM%03d", max + 1);
            }
        } catch (Exception e) {
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
        return ma;
    }

    // ===== Click vào bảng -> đổ dữ liệu lên các ô nhập =====
    private void tblPhieuMouseClicked() {
        int r = tblPhieu.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMaPM.setText(giaTri(r, 0));
        Util.chonTheoMa(cboDocGia, giaTri(r, 1));
        Util.chonTheoMa(cboSach, giaTri(r, 3));
        txtNgayMuon.setText(giaTri(r, 5));
        txtNgayHenTra.setText(giaTri(r, 6));
        txtNgayTra.setText(giaTri(r, 7));
        txtSoLuong.setText(giaTri(r, 8));
        txtTrangThai.setText(giaTri(r, 9));

        // Khi đang xem phiếu cũ thì khóa các ô không được sửa
        cboDocGia.setEnabled(false);
        cboSach.setEnabled(false);
        txtSoLuong.setEditable(false);
    }

    private String giaTri(int row, int col) {
        Object o = model.getValueAt(row, col);
        return (o == null) ? "" : o.toString();
    }

    // ===== Chuẩn bị form để lập phiếu mới =====
    private void ResetForm() {
        txtMaPM.setText(TaoMaPM());
        if (cboDocGia.getItemCount() > 0) {
            cboDocGia.setSelectedIndex(0);
        }
        if (cboSach.getItemCount() > 0) {
            cboSach.setSelectedIndex(0);
        }
        txtSoLuong.setText("1");
        txtNgayMuon.setText(Util.homNay());
        txtNgayHenTra.setText(Util.congNgay(14));   // mặc định mượn 14 ngày
        txtNgayTra.setText("");
        txtTrangThai.setText(DANG_MUON);
        cboDocGia.setEnabled(true);
        cboSach.setEnabled(true);
        txtSoLuong.setEditable(true);
        tblPhieu.clearSelection();
    }

    // ===== Kiểm tra dữ liệu nhập vào =====
    private boolean KiemTraDuLieu(boolean kiemTraSoLuong) {
        if (cboDocGia.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả!");
            return false;
        }
        if (cboSach.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sách!");
            return false;
        }
        if (kiemTraSoLuong) {
            try {
                int sl = Integer.parseInt(txtSoLuong.getText().trim());
                if (sl <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số lượng mượn phải là số nguyên lớn hơn 0!");
                txtSoLuong.requestFocus();
                return false;
            }
        }
        if (!Util.laNgayHopLe(txtNgayMuon.getText())) {
            JOptionPane.showMessageDialog(this, "Ngày mượn không hợp lệ! Nhập theo dạng dd/MM/yyyy.");
            txtNgayMuon.requestFocus();
            return false;
        }
        if (!Util.laNgayHopLe(txtNgayHenTra.getText())) {
            JOptionPane.showMessageDialog(this, "Ngày hẹn trả không hợp lệ! Nhập theo dạng dd/MM/yyyy.");
            txtNgayHenTra.requestFocus();
            return false;
        }
        try {
            if (Util.layNgay(txtNgayHenTra.getText()).before(Util.layNgay(txtNgayMuon.getText()))) {
                JOptionPane.showMessageDialog(this, "Ngày hẹn trả phải sau hoặc bằng ngày mượn!");
                txtNgayHenTra.requestFocus();
                return false;
            }
        } catch (Exception ex) {
            return false;
        }
        return true;
    }

    // Lấy thông tin phiếu từ CSDL: {mã sách, số lượng, ngày trả}; không có phiếu thì trả về null
    private Object[] layThongTinPhieu(DBConnect conn, String maPM) throws Exception {
        ResultSet rs = conn.Query_Db("SELECT fldMa_sach, fldSo_luong, fldNgay_tra FROM tblPhieuMuon "
                + "WHERE fldMa_pm = N'" + Util.q(maPM) + "'");
        Object[] kq = null;
        if (rs.next()) {
            kq = new Object[]{rs.getString(1), rs.getInt(2), rs.getString(3)};
        }
        rs.close();   // đóng ResultSet trước khi chạy câu lệnh tiếp theo
        return kq;
    }

    // ===== Xử lý chung: "insert", "update", "return", "delete" =====
    private void ExecuteData(String type) {
        boolean daChonPhieu = !cboDocGia.isEnabled();   // đang chọn 1 phiếu cũ trong bảng

        if (type.equals("insert") && daChonPhieu) {
            JOptionPane.showMessageDialog(this,
                    "Bạn đang chọn một phiếu cũ. Hãy bấm Reset rồi lập phiếu mới!");
            return;
        }
        if (!type.equals("insert") && !daChonPhieu) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu mượn trong bảng!");
            return;
        }
        if (type.equals("insert") && !KiemTraDuLieu(true)) {
            return;
        }
        if (type.equals("update") && !KiemTraDuLieu(false)) {
            return;
        }
        if (type.equals("return")) {
            int c = JOptionPane.showConfirmDialog(this, "Xác nhận độc giả đã trả sách?",
                    "Trả sách", JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) {
                return;
            }
        }
        if (type.equals("delete")) {
            int c = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa phiếu " + txtMaPM.getText() + " không?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String maPM = Util.q(txtMaPM.getText());
        DBConnect conn = new DBConnect();
        if (!conn.isConnected()) {
            JOptionPane.showMessageDialog(this, "Không kết nối được CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Dùng transaction: các câu lệnh cùng thành công hoặc cùng hủy
            conn.getConnection().setAutoCommit(false);
            String thongBao = "";

            if (type.equals("insert")) {
                Util.Item dg = (Util.Item) cboDocGia.getSelectedItem();
                Util.Item sach = (Util.Item) cboSach.getSelectedItem();
                int sl = Integer.parseInt(txtSoLuong.getText().trim());

                // Kiểm tra số lượng sách còn trong kho
                ResultSet rs = conn.Query_Db("SELECT fldSo_luong FROM tblSach WHERE fldMa_sach = N'"
                        + Util.q(sach.ma) + "'");
                int ton = 0;
                if (rs.next()) {
                    ton = rs.getInt(1);
                }
                rs.close();
                if (ton < sl) {
                    JOptionPane.showMessageDialog(this,
                            "Sách này chỉ còn " + ton + " cuốn, không đủ để cho mượn " + sl + " cuốn!");
                    conn.getConnection().rollback();
                    return;
                }

                conn.ExecuteQuery("INSERT INTO tblPhieuMuon(fldMa_pm, fldMa_dg, fldMa_sach, fldNgay_muon, "
                        + "fldNgay_hen_tra, fldNgay_tra, fldSo_luong, fldTrang_thai)\n"
                        + "VALUES(N'" + maPM + "', N'" + Util.q(dg.ma) + "', N'" + Util.q(sach.ma) + "', '"
                        + Util.q(txtNgayMuon.getText()) + "', '" + Util.q(txtNgayHenTra.getText())
                        + "', NULL, " + sl + ", N'" + DANG_MUON + "')");
                conn.ExecuteQuery("UPDATE tblSach SET fldSo_luong = fldSo_luong - " + sl
                        + " WHERE fldMa_sach = N'" + Util.q(sach.ma) + "'");
                thongBao = "Bạn đã lập phiếu mượn sách thành công!";
            }

            if (type.equals("update") || type.equals("return") || type.equals("delete")) {
                Object[] info = layThongTinPhieu(conn, maPM);
                if (info == null) {
                    JOptionPane.showMessageDialog(this, "Phiếu mượn không còn tồn tại!");
                    conn.getConnection().rollback();
                    return;
                }
                String maSach = (String) info[0];
                int sl = (Integer) info[1];
                boolean dangMuon = (info[2] == null);   // chưa có ngày trả = đang mượn

                if (type.equals("update")) {
                    if (!dangMuon) {
                        JOptionPane.showMessageDialog(this, "Phiếu này đã trả sách, không thể sửa!");
                        conn.getConnection().rollback();
                        return;
                    }
                    conn.ExecuteQuery("UPDATE tblPhieuMuon SET fldNgay_muon = '" + Util.q(txtNgayMuon.getText())
                            + "', fldNgay_hen_tra = '" + Util.q(txtNgayHenTra.getText()) + "'\n"
                            + "WHERE fldMa_pm = N'" + maPM + "'");
                    thongBao = "Bạn đã cập nhật phiếu mượn thành công!";
                }

                if (type.equals("return")) {
                    if (!dangMuon) {
                        JOptionPane.showMessageDialog(this, "Phiếu này đã được trả sách rồi!");
                        conn.getConnection().rollback();
                        return;
                    }
                    conn.ExecuteQuery("UPDATE tblPhieuMuon SET fldNgay_tra = '" + Util.homNay()
                            + "', fldTrang_thai = N'" + DA_TRA + "'\n"
                            + "WHERE fldMa_pm = N'" + maPM + "'");
                    conn.ExecuteQuery("UPDATE tblSach SET fldSo_luong = fldSo_luong + " + sl
                            + " WHERE fldMa_sach = N'" + Util.q(maSach) + "'");
                    thongBao = "Trả sách thành công!";
                }

                if (type.equals("delete")) {
                    conn.ExecuteQuery("DELETE FROM tblPhieuMuon WHERE fldMa_pm = N'" + maPM + "'");
                    if (dangMuon) {
                        // Phiếu chưa trả mà xóa thì trả lại số lượng sách vào kho
                        conn.ExecuteQuery("UPDATE tblSach SET fldSo_luong = fldSo_luong + " + sl
                                + " WHERE fldMa_sach = N'" + Util.q(maSach) + "'");
                    }
                    thongBao = "Bạn đã xóa phiếu mượn thành công!";
                }
            }

            conn.getConnection().commit();
            JOptionPane.showMessageDialog(this, thongBao);
            LoadSach();
            LoadData(txtTimKiem.getText().trim());
            ResetForm();
        } catch (Exception e) {
            try {
                conn.getConnection().rollback();   // có lỗi thì hủy toàn bộ thay đổi
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            Util.xuLyLoi(this, e);
        } finally {
            conn.closeConnection();
        }
    }
}

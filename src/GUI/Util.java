package GUI;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Các hàm dùng chung cho tất cả các Form (để code trong form ngắn gọn hơn).
 */
public class Util {

    // Lớp nhỏ chứa (mã, nội dung hiển thị) để đổ vào ComboBox
    public static class Item {
        public String ma;      // giá trị thật (khóa chính)
        public String text;    // chữ hiển thị trên ComboBox

        public Item(String ma, String text) {
            this.ma = ma;
            this.text = text;
        }

        @Override
        public String toString() {
            return text;
        }
    }

    // Chọn một mục trong ComboBox theo mã
    public static void chonTheoMa(JComboBox<Item> cbo, String ma) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).ma.equals(ma)) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
    }

    // Xử lý dấu nháy đơn ' để câu SQL không bị lỗi (O'Brien -> O''Brien)
    public static String q(String s) {
        if (s == null) {
            return "";
        }
        return s.trim().replace("'", "''");
    }

    // Kiểm tra chuỗi có đúng định dạng ngày dd/MM/yyyy không
    public static boolean laNgayHopLe(String s) {
        if (s == null || s.trim().length() != 10) {
            return false;
        }
        try {
            SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
            f.setLenient(false);
            f.parse(s.trim());
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // Chuyển chuỗi dd/MM/yyyy thành Date (dùng để so sánh ngày)
    public static Date layNgay(String s) throws ParseException {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        f.setLenient(false);
        return f.parse(s.trim());
    }

    // Ngày hôm nay dạng dd/MM/yyyy
    public static String homNay() {
        return new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }

    // Ngày hôm nay cộng thêm n ngày
    public static String congNgay(int n) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, n);
        return new SimpleDateFormat("dd/MM/yyyy").format(c.getTime());
    }

    // Thêm 1 dòng "Nhãn + ô nhập" vào panel dùng GridBagLayout
    public static void addField(JPanel p, String label, JComponent comp, int col, int row) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = col * 2;
        g.gridy = row;
        p.add(new JLabel(label), g);
        g.gridx = col * 2 + 1;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(comp, g);
    }

    // Tạo panel mới có GridBagLayout
    public static JPanel newFormPanel() {
        return new JPanel(new GridBagLayout());
    }

    // Hiển thị thông báo lỗi thân thiện theo mã lỗi của SQL Server
    public static void xuLyLoi(Component parent, Exception e) {
        String msg;
        if (e instanceof SQLException) {
            int code = ((SQLException) e).getErrorCode();
            if (code == 2627 || code == 2601) {
                msg = "Mã này đã tồn tại, vui lòng nhập mã khác!";
            } else if (code == 547) {
                msg = "Dữ liệu liên kết không hợp lệ hoặc đang được sử dụng ở bảng khác\n"
                        + "(ví dụ: đang có phiếu mượn) nên không thể thực hiện!";
            } else {
                msg = "Lỗi CSDL: " + e.getMessage();
            }
        } else {
            msg = "Lỗi: " + e.getMessage();
        }
        JOptionPane.showMessageDialog(parent, msg, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

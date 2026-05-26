package gui;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import dao.VeDAO;

public class FormDanhSachVe extends JPanel implements ActionListener, MouseListener {

    public static FormDanhSachVe instance;
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;

    private JComboBox<String> cbNgay;
    private JComboBox<String> cbPhim;
    private JComboBox<String> cbSuatChieu;

    Color BUTTON_COLOR = new Color(250, 193, 7);

    private JButton btnLoc;
    private JButton btnReset;
    private JButton btnInVe;
    private JButton btnXoaVe;

    // FIX: Dùng List để lưu nhiều vé được chọn
    private List<String> dsVeSelected = new ArrayList<>();
    private VeDAO veDAO = new VeDAO();

    public FormDanhSachVe() throws SQLException {

        instance = this;

        setLayout(new BorderLayout());

        // ===== TITLE =====
        JLabel lblT = new JLabel("QUẢN LÝ VÉ XEM PHIM", JLabel.CENTER);
        lblT.setFont(new Font("Arial", Font.BOLD, 26));
        lblT.setBorder(new EmptyBorder(20, 0, 10, 0));
        add(lblT, BorderLayout.NORTH);

        // ===== MAIN =====
        JPanel pnMain = new JPanel(new BorderLayout(15, 0));
        pnMain.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(pnMain, BorderLayout.CENTER);

        // ===== TABLE =====
        String[] cols = {"Mã Vé", "Phim", "Suất Chiếu", "Ghế", "Ngày Đặt", "Trạng Thái"};

        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        // FIX: Cho phép chọn nhiều dòng (giữ Ctrl hoặc Shift)
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JPanel pnTable = new JPanel(new BorderLayout());
        pnTable.setBorder(BorderFactory.createTitledBorder("Danh Sách Vé  (Giữ Ctrl để chọn nhiều)"));
        pnTable.add(new JScrollPane(table), BorderLayout.CENTER);
        pnMain.add(pnTable, BorderLayout.CENTER);

        // ===== RIGHT =====
        JPanel pnRight = new JPanel();
        pnRight.setPreferredSize(new Dimension(270, 0));

        JPanel pnFilter = new JPanel();
        pnFilter.setLayout(new BoxLayout(pnFilter, BoxLayout.Y_AXIS));
        pnFilter.setBorder(BorderFactory.createTitledBorder("Bộ Lọc"));

        Dimension lblSize = new Dimension(90, 25);

        cbNgay      = new JComboBox<>();
        cbPhim      = new JComboBox<>();
        cbSuatChieu = new JComboBox<>();

        JComboBox<?>[] cbs = {cbNgay, cbPhim, cbSuatChieu};
        for (JComboBox<?> cb : cbs)
            cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        pnFilter.add(createRow(createLabel("Theo Ngày:", lblSize), cbNgay));
        pnFilter.add(Box.createVerticalStrut(10));
        pnFilter.add(createRow(createLabel("Theo Phim:", lblSize), cbPhim));
        pnFilter.add(Box.createVerticalStrut(10));
        pnFilter.add(createRow(createLabel("Theo Suất:", lblSize), cbSuatChieu));

        // ===== NÚT LỌC + RESET =====
        pnFilter.add(Box.createVerticalStrut(15));

        btnLoc   = new JButton("Lọc");
        btnReset = new JButton("Reset");

        for (JButton btn : new JButton[]{btnLoc, btnReset}) {
            btn.setBackground(BUTTON_COLOR);
            btn.setForeground(Color.BLACK);
            btn.setPreferredSize(new Dimension(100, 35));
        }

        JPanel pnBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnBtn.setOpaque(false);
        pnBtn.add(btnLoc);
        pnBtn.add(btnReset);
        pnFilter.add(pnBtn);

        // ===== IN VÉ =====
        pnFilter.add(Box.createVerticalStrut(10));

        btnInVe = new JButton("In Vé");
        btnInVe.setBackground(new Color(40, 167, 69));
        btnInVe.setForeground(Color.WHITE);
        btnInVe.setFont(new Font("Arial", Font.BOLD, 14));
        btnInVe.setPreferredSize(new Dimension(210, 40));

        JPanel pnInVe = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnInVe.setOpaque(false);
        pnInVe.add(btnInVe);
        pnFilter.add(pnInVe);

        // ===== XÓA VÉ =====
        btnXoaVe = new JButton("Xóa Vé");
        btnXoaVe.setBackground(Color.RED);
        btnXoaVe.setForeground(Color.WHITE);
        btnXoaVe.setFont(new Font("Arial", Font.BOLD, 14));
        btnXoaVe.setPreferredSize(new Dimension(210, 40));

        JPanel pnXoa = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnXoa.setOpaque(false);
        pnXoa.add(btnXoaVe);
        pnFilter.add(Box.createVerticalStrut(10));
        pnFilter.add(pnXoa);

        pnRight.add(pnFilter);
        pnMain.add(pnRight, BorderLayout.EAST);

        // ===== EVENTS =====
        btnLoc.addActionListener(this);
        btnReset.addActionListener(this);
        btnXoaVe.addActionListener(this);
        btnInVe.addActionListener(this);
        table.addMouseListener(this);

        napDuLieuComboBox();
        docDuLieuTuDatabaseVaoTable();
    }

    // ================= NẠP COMBOBOX TỪ DB =================
    private void napDuLieuComboBox() {
        cbNgay.removeAllItems();
        cbNgay.addItem("Tất Cả");
        veDAO.getDanhSachNgay().forEach(cbNgay::addItem);

        cbPhim.removeAllItems();
        cbPhim.addItem("Tất Cả");
        veDAO.getDanhSachPhim().forEach(cbPhim::addItem);

        cbSuatChieu.removeAllItems();
        cbSuatChieu.addItem("Tất Cả");
        veDAO.getDanhSachSuat().forEach(cbSuatChieu::addItem);
    }

    // ================= LOAD DATA =================
    public void docDuLieuTuDatabaseVaoTable() {
        hienThiDs(veDAO.getAllVe());
    }

    // ================= HIỂN THỊ DS VÉ RA TABLE =================
    private void hienThiDs(List<entity.Ve> ds) {
        model.setRowCount(0);
        dsVeSelected.clear();

        ds.forEach(v -> model.addRow(new Object[]{
            v.getMaVe(),
            v.getSuatChieu() != null && v.getSuatChieu().getPhim() != null
                ? v.getSuatChieu().getPhim().getTenPhim() : "",
            v.getSuatChieu() != null ? v.getSuatChieu().getMaSuat() : "",
            v.getGhe()       != null ? v.getGhe().getMaGhe()        : "",
            v.getNgayDat(),
            v.getTrangThai()
        }));

        model.fireTableDataChanged();
    }

    // ================= ACTION =================
    @Override
    public void actionPerformed(ActionEvent e) {

        // ===== LỌC =====
        if (e.getSource() == btnLoc) {
            String ngay = cbNgay.getSelectedItem()      != null ? cbNgay.getSelectedItem().toString()      : "Tất Cả";
            String phim = cbPhim.getSelectedItem()      != null ? cbPhim.getSelectedItem().toString()      : "Tất Cả";
            String suat = cbSuatChieu.getSelectedItem() != null ? cbSuatChieu.getSelectedItem().toString() : "Tất Cả";
            hienThiDs(veDAO.locVe(ngay, phim, suat));
        }

        // ===== RESET =====
        if (e.getSource() == btnReset) {
            cbNgay.setSelectedIndex(0);
            cbPhim.setSelectedIndex(0);
            cbSuatChieu.setSelectedIndex(0);
            docDuLieuTuDatabaseVaoTable();
        }

        // ===== XÓA NHIỀU VÉ =====
        if (e.getSource() == btnXoaVe) {

            // Lấy tất cả các dòng đang được chọn trên table
            int[] rows = table.getSelectedRows();

            if (rows.length == 0) {
                JOptionPane.showMessageDialog(this, "Chọn ít nhất 1 vé cần xóa!");
                return;
            }

            // Lấy danh sách mã vé từ các dòng được chọn
            List<String> dsMaVe = new ArrayList<>();
            for (int row : rows) {
                dsMaVe.add(model.getValueAt(row, 0).toString());
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Xóa " + dsMaVe.size() + " vé đã chọn?\n" + String.join(", ", dsMaVe),
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                // Gọi hàm xóa nhiều vé trong VeDAO
                int soVeXoaOk = veDAO.xoaNhieuVe(dsMaVe);

                if (soVeXoaOk == dsMaVe.size()) {
                    JOptionPane.showMessageDialog(this,
                            "Xóa thành công " + soVeXoaOk + " vé!");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Xóa được " + soVeXoaOk + "/" + dsMaVe.size() + " vé. Một số vé xóa thất bại!");
                }

                napDuLieuComboBox();
                docDuLieuTuDatabaseVaoTable();
                dsVeSelected.clear();
            }
        }

        // ===== IN VÉ =====
        if (e.getSource() == btnInVe) {

            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Chọn vé cần in!");
                return;
            }

            // In vé chỉ cho 1 vé (lấy dòng đầu tiên được chọn)
            String maVe = model.getValueAt(row, 0).toString();

            try {
                var ve = veDAO.getVeByMa(maVe);

                if (ve == null) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy vé!");
                    return;
                }

                FormInVe form = new FormInVe(
                        ve.getSuatChieu().getPhim().getTenPhim(),
                        ve.getSuatChieu().getPhong().getMaPhong(),
                        ve.getSuatChieu().getPhim().getThoiLuong(),
                        ve.getSuatChieu().getPhim().getTheLoai(),
                        ve.getSuatChieu().getThoiGian(),
                        new ArrayList<>(java.util.List.of(ve.getGhe().getMaGhe())),
                        ve.getGiaVe()
                );

                form.setLocationRelativeTo(this);
                form.setVisible(true);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi in vé!");
            }
        }
    }

    // ================= TABLE CLICK =================
    @Override
    public void mouseClicked(MouseEvent e) {
        // Cập nhật dsVeSelected theo các dòng đang được chọn
        dsVeSelected.clear();
        for (int row : table.getSelectedRows()) {
            dsVeSelected.add(model.getValueAt(row, 0).toString());
        }
    }

    @Override public void mousePressed(MouseEvent e)  {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e)  {}
    @Override public void mouseExited(MouseEvent e)   {}

    // ================= UI HELPERS =================
    private JLabel createLabel(String text, Dimension size) {
        JLabel lbl = new JLabel(text);
        lbl.setPreferredSize(size);
        lbl.setHorizontalAlignment(SwingConstants.LEFT);
        return lbl;
    }

    private JPanel createRow(Component... comps) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        for (int i = 0; i < comps.length; i++) {
            row.add(comps[i]);
            if (i < comps.length - 1)
                row.add(Box.createHorizontalStrut(10));
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return row;
    }
}
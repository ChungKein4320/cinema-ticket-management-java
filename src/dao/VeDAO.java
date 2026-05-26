package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import connectDB.ConnectDB;
import entity.Ghe;
import entity.Phim;
import entity.Phong;
import entity.SuatChieu;
import entity.Ve;

public class VeDAO {

    // =========================
    // HELPER: map ResultSet → Ve (dùng chung)
    // =========================
    private Ve mapVe(ResultSet rs) throws Exception {
        Phim phim = new Phim();
        phim.setTenPhim(rs.getString("tenPhim"));

        SuatChieu sc = new SuatChieu();
        sc.setMaSuat(rs.getString("maSuat"));
        sc.setPhim(phim);

        Ve ve = new Ve();
        ve.setMaVe(rs.getString("maVe"));
        ve.setGiaVe(rs.getDouble("giaVe"));
        ve.setNgayDat(rs.getDate("ngayDat").toLocalDate());
        ve.setTrangThai(rs.getString("trangThai"));
        ve.setGhe(new Ghe(rs.getString("maGhe")));
        ve.setSuatChieu(sc);
        return ve;
    }

    // =========================
    // LẤY TẤT CẢ VÉ
    // =========================
    public List<Ve> getAllVe() {
        return locVe(null, null, null);
    }

    // =========================
    // LỌC VÉ THEO NGÀY / TÊN PHIM / SUẤT CHIẾU
    // Truyền null hoặc "Tất Cả" = bỏ qua điều kiện đó
    // =========================
    public List<Ve> locVe(String ngayDat, String tenPhim, String maSuat) {

        List<Ve> ds = new ArrayList<>();

        // WHERE 1=1 để dễ nối điều kiện động
        StringBuilder sql = new StringBuilder("""
            SELECT
                v.maVe,
                v.giaVe,
                v.ngayDat,
                v.trangThai,
                v.maGhe,
                v.maSuat,
                p.tenPhim
            FROM Ve v
            JOIN SuatChieu sc ON v.maSuat  = sc.maSuat
            JOIN Phim p       ON sc.maPhim = p.maPhim
            WHERE 1=1
        """);

        boolean locNgay  = ngayDat  != null && !ngayDat.equals("Tất Cả");
        boolean locPhim  = tenPhim  != null && !tenPhim.equals("Tất Cả");
        boolean locSuat  = maSuat   != null && !maSuat.equals("Tất Cả");

        if (locNgay) sql.append(" AND CAST(v.ngayDat AS DATE) = ?");
        if (locPhim) sql.append(" AND p.tenPhim = ?");
        if (locSuat) sql.append(" AND v.maSuat  = ?");

        sql.append(" ORDER BY v.ngayDat DESC");

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql.toString());

            int idx = 1;
            if (locNgay) ps.setString(idx++, ngayDat);
            if (locPhim) ps.setString(idx++, tenPhim);
            if (locSuat) ps.setString(idx++, maSuat);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapVe(rs));
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ds;
    }

    // =========================
    // LẤY DANH SÁCH NGÀY DISTINCT (đổ vào cbNgay)
    // =========================
    public List<String> getDanhSachNgay() {

        List<String> ds = new ArrayList<>();

        String sql = """
            SELECT DISTINCT CONVERT(VARCHAR, ngayDat, 23) AS ngay
            FROM Ve
            ORDER BY ngay DESC
        """;

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(rs.getString("ngay"));
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ds;
    }

    // =========================
    // LẤY DANH SÁCH TÊN PHIM DISTINCT (đổ vào cbPhim)
    // =========================
    public List<String> getDanhSachPhim() {

        List<String> ds = new ArrayList<>();

        String sql = """
            SELECT DISTINCT p.tenPhim
            FROM Ve v
            JOIN SuatChieu sc ON v.maSuat  = sc.maSuat
            JOIN Phim p       ON sc.maPhim = p.maPhim
            ORDER BY p.tenPhim
        """;

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(rs.getString("tenPhim"));
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ds;
    }

    // =========================
    // LẤY DANH SÁCH MÃ SUẤT DISTINCT (đổ vào cbSuatChieu)
    // =========================
    public List<String> getDanhSachSuat() {

        List<String> ds = new ArrayList<>();

        String sql = "SELECT DISTINCT maSuat FROM Ve ORDER BY maSuat";

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(rs.getString("maSuat"));
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ds;
    }

    // =========================
    // THÊM VÉ
    // =========================
    public boolean themVe(Ve ve) {

        String sql = """
            INSERT INTO Ve(maVe, giaVe, ngayDat, trangThai, maNhanVien, maGhe, maSuat)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, ve.getMaVe());
            ps.setDouble(2, ve.getGiaVe());
            ps.setDate(3, java.sql.Date.valueOf(ve.getNgayDat()));
            ps.setString(4, ve.getTrangThai());
            ps.setString(5, ve.getNhanVien().getMaNhanVien());
            ps.setString(6, ve.getGhe().getMaGhe());
            ps.setString(7, ve.getSuatChieu().getMaSuat());

            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================
    // XÓA VÉ + TRẢ GHẾ VỀ TRỐNG
    // =========================
    public boolean xoaVe(String maVe) {

        Connection con = ConnectDB.getConnection();

        try {
            con.setAutoCommit(false);

            String maGhe  = null;
            String maSuat = null;

            // Bước 1: Lấy maGhe, maSuat
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT maGhe, maSuat FROM Ve WHERE maVe = ?")) {

                ps.setString(1, maVe);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        maGhe  = rs.getString("maGhe");
                        maSuat = rs.getString("maSuat");
                    }
                }
            }

            if (maGhe == null) {
                con.rollback();
                return false;
            }

            // Bước 2: Trả ghế
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Ghe SET trangThai = 0 WHERE maGhe = ? AND maSuat = ?")) {
                ps.setString(1, maGhe);
                ps.setString(2, maSuat);
                ps.executeUpdate();
            }

            // Bước 3: Xóa vé
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM Ve WHERE maVe = ?")) {
                ps.setString(1, maVe);
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            try { con.rollback(); } catch (Exception ex) { ex.printStackTrace(); }

        } finally {
            try { con.setAutoCommit(true); } catch (Exception e) { e.printStackTrace(); }
        }

        return false;
    }

    // =========================
    // LẤY VÉ THEO MÃ (cho In Vé)
    // =========================
    public Ve getVeByMa(String maVe) {

        String sql = """
                SELECT
                    v.maVe, v.giaVe, v.ngayDat, v.trangThai,
                    v.maGhe,
                    sc.maSuat, sc.thoiGian,
                    p.maPhim, p.tenPhim, p.theLoai, p.thoiLuong,
                    ph.maPhong
                FROM Ve v
                JOIN SuatChieu sc ON v.maSuat   = sc.maSuat
                JOIN Phim p       ON sc.maPhim  = p.maPhim
                JOIN Phong ph     ON sc.maPhong = ph.maPhong
                JOIN Ghe g        ON v.maGhe    = g.maGhe
                                 AND v.maSuat   = g.maSuat
                WHERE v.maVe = ?
                """;

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, maVe);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    Phim phim = new Phim();
                    phim.setMaPhim(rs.getString("maPhim"));
                    phim.setTenPhim(rs.getString("tenPhim"));
                    phim.setTheLoai(rs.getString("theLoai"));
                    phim.setThoiLuong(rs.getInt("thoiLuong"));

                    Phong phong = new Phong();
                    phong.setMaPhong(rs.getString("maPhong"));

                    SuatChieu sc = new SuatChieu();
                    sc.setMaSuat(rs.getString("maSuat"));
                    sc.setThoiGian(rs.getTimestamp("thoiGian").toLocalDateTime());
                    sc.setPhim(phim);
                    sc.setPhong(phong);

                    Ve ve = new Ve();
                    ve.setMaVe(rs.getString("maVe"));
                    ve.setGiaVe(rs.getDouble("giaVe"));
                    ve.setNgayDat(rs.getDate("ngayDat").toLocalDate());
                    ve.setTrangThai(rs.getString("trangThai"));
                    ve.setSuatChieu(sc);
                    ve.setGhe(new Ghe(rs.getString("maGhe")));

                    ps.close();
                    return ve;
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================
    // LẤY GHẾ ĐÃ ĐẶT THEO SUẤT
    // =========================
    public List<String> getDanhSachGheDaDatTheoSuat(String maSuat) {

        List<String> ds = new ArrayList<>();

        String sql = "SELECT maGhe FROM Ve WHERE maSuat = ? AND trangThai = N'DA_DAT'";

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, maSuat);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(rs.getString("maGhe").trim());
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ds;
    }

    // =========================
    // TẠO MÃ VÉ MỚI TỰ ĐỘNG
    // =========================
    public String taoMaVeMoi() {

        String sql = "SELECT TOP 1 maVe FROM Ve ORDER BY maVe DESC";

        try {
            Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String maCu = rs.getString("maVe");
                    int so = Integer.parseInt(maCu.substring(2)) + 1;
                    ps.close();
                    return String.format("VE%03d", so);
                }
            }

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "VE001";
    }

    // =========================
    // XÓA NHIỀU VÉ + TRẢ GHẾ VỀ TRỐNG
    // Trả về số vé xóa thành công
    // Mỗi vé dùng transaction riêng: vé nào lỗi không ảnh hưởng vé khác
    // =========================
    public int xoaNhieuVe(List<String> dsMaVe) {
        int soVeXoaOk = 0;
        for (String maVe : dsMaVe) {
            if (xoaVe(maVe)) soVeXoaOk++;
        }
        return soVeXoaOk;
    }
}
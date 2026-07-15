package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import connectDB.ConnectionProvider;
import connectDB.ConnectDB;
import entity.Phim;

public class PhimDAO {

    private final ConnectionProvider connectionProvider;

    public PhimDAO() {
        this(ConnectDB::openConnection);
    }

    PhimDAO(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider);
    }

    public List<Phim> getAllPhim() {
        ArrayList<Phim> ds = new ArrayList<>();
        String sql = "SELECT * FROM Phim";

        try (Connection con = connectionProvider.openConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ds.add(mapPhim(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }

    public boolean themPhim(Phim phim) {
        String sql = "INSERT INTO Phim VALUES(?,?,?,?,?,?)";

        try (Connection con = connectionProvider.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phim.getMaPhim());
            ps.setString(2, phim.getTenPhim());
            ps.setInt(3, phim.getThoiLuong());
            ps.setString(4, phim.getTheLoai());
            ps.setString(5, phim.getGioiHanTuoi());
            ps.setString(6, phim.getNgonNgu());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaPhim(String ma) {
        String sql = "DELETE FROM Phim WHERE maPhim=?";

        try (Connection con = connectionProvider.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean suaPhim(Phim p) {
        String sql = "UPDATE Phim SET tenPhim=?, thoiLuong=?, theLoai=?, gioiHanTuoi=?, ngonNgu=? WHERE maPhim=?";

        try (Connection con = connectionProvider.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getTenPhim());
            ps.setInt(2, p.getThoiLuong());
            ps.setString(3, p.getTheLoai());
            ps.setString(4, p.getGioiHanTuoi());
            ps.setString(5, p.getNgonNgu());
            ps.setString(6, p.getMaPhim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Phim timPhim(String ma) {
        String sql = "SELECT * FROM Phim WHERE maPhim=?";

        try (Connection con = connectionProvider.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPhim(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Phim timPhimTheoTen(String tenPhim) {
        String sql = """
            SELECT *
            FROM Phim
            WHERE LOWER(LTRIM(RTRIM(tenPhim))) = LOWER(LTRIM(RTRIM(?)))
            """;

        try (Connection con = connectionProvider.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tenPhim);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPhim(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private Phim mapPhim(ResultSet rs) throws SQLException {
        return new Phim(
            rs.getString("maPhim").trim(),
            rs.getString("tenPhim"),
            rs.getInt("thoiLuong"),
            rs.getString("theLoai"),
            rs.getString("gioiHanTuoi"),
            rs.getString("ngonNgu")
        );
    }
}

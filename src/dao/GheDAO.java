package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import connectDB.ConnectDB;
import entity.Ghe;
import entity.SuatChieu;

public class GheDAO {

    // ===============================
    // LẤY DANH SÁCH GHẾ THEO SUẤT CHIẾU
    // ===============================
	public List<Ghe> getAllGhe(String maSuat) {

	    List<Ghe> ds = new ArrayList<>();

	    String sql = "SELECT * FROM Ghe WHERE maSuat = ? ORDER BY maGhe";
	    Connection con = ConnectDB.getConnection();
	    try (
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, maSuat);

	        try (ResultSet rs = ps.executeQuery()) {

	            while (rs.next()) {
	                Ghe ghe = new Ghe(
	                    rs.getString("maGhe"),
	                    rs.getBoolean("loaiGhe"),
	                    rs.getInt("trangThai"),
	                    new SuatChieu(maSuat)
	                );
	                ds.add(ghe);
	            }
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return ds;
	}

    // ===============================
    // ĐẶT NHIỀU GHẾ
    // ===============================
    public boolean datNhieuGhe(List<String> dsGhe, String maSuatChieu) {

        Connection con = null;
        PreparedStatement ps = null;

        String sql = """
                UPDATE Ghe
                SET trangThai = 1
                WHERE maGhe = ? AND maSuat = ?
                """;

        try {
            con = ConnectDB.getConnection();
            con.setAutoCommit(false);

            ps = con.prepareStatement(sql);

            for (String maGhe : dsGhe) {
                ps.setString(1, maGhe);
                ps.setString(2, maSuatChieu);
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();

            return true;

        } catch (Exception e) {
            e.printStackTrace();

            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return false;
    }

  

  

}
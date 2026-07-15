package dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import connectDB.ConnectionProvider;

class ThongKeDAOTest {

    private ThongKeDAO thongKeDAO;

    @BeforeEach
    void setUp() throws SQLException {
        String databaseName = "cinema_stats_"
                + UUID.randomUUID().toString().replace("-", "");
        String url = "jdbc:h2:mem:" + databaseName
                + ";MODE=MSSQLServer;DB_CLOSE_DELAY=-1";
        ConnectionProvider connectionProvider =
                () -> DriverManager.getConnection(url, "sa", "");

        try (Connection con = connectionProvider.openConnection();
             Statement statement = con.createStatement()) {
            statement.execute("""
                CREATE TABLE Ve (
                    maVe VARCHAR(20) PRIMARY KEY,
                    giaVe DECIMAL(12,2) NOT NULL,
                    ngayDat DATE NOT NULL,
                    trangThai VARCHAR(20) NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE SuatChieu (
                    maSuat VARCHAR(20) PRIMARY KEY,
                    ngayChieu DATE NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE Ghe (
                    maGhe VARCHAR(20) NOT NULL,
                    maSuat VARCHAR(20) NOT NULL,
                    trangThai INT NOT NULL,
                    PRIMARY KEY (maGhe, maSuat)
                )
                """);

            statement.executeUpdate("""
                INSERT INTO Ve(maVe, giaVe, ngayDat, trangThai) VALUES
                    ('V001', 100000, DATE '2026-07-10', 'DA_DAT'),
                    ('V002', 150000, DATE '2026-07-12', 'DA_DAT'),
                    ('V003', 200000, DATE '2026-07-11', 'DA_HUY'),
                    ('V004', 300000, DATE '2026-08-01', 'DA_DAT')
                """);
            statement.executeUpdate("""
                INSERT INTO SuatChieu(maSuat, ngayChieu) VALUES
                    ('S001', DATE '2026-07-10'),
                    ('S002', DATE '2026-07-12'),
                    ('S003', DATE '2026-08-01')
                """);
            statement.executeUpdate("""
                INSERT INTO Ghe(maGhe, maSuat, trangThai) VALUES
                    ('A01', 'S001', 1),
                    ('A02', 'S001', 0),
                    ('B01', 'S002', 1),
                    ('B02', 'S002', 1),
                    ('C01', 'S003', 1)
                """);
        }

        thongKeDAO = new ThongKeDAO(connectionProvider);
    }

    @Test
    void tongQuanChiTinhVeDaDatTrongKhoangNgay() {
        Date tuNgay = Date.valueOf("2026-07-10");
        Date denNgay = Date.valueOf("2026-07-12");

        Map<String, Object> ketQua = thongKeDAO.getTongQuan(tuNgay, denNgay);

        assertEquals(250000.0, (double) ketQua.get("doanhThu"), 0.001);
        assertEquals(2, ketQua.get("soVe"));
        assertEquals(2, ketQua.get("soSuatChieu"));
        assertEquals(75.0, (double) ketQua.get("tyLeLapDay"), 0.001);
    }

    @Test
    void doanhThuTheoNgaySapXepVaLoaiVeBiHuy() {
        List<Object[]> ketQua = thongKeDAO.getDoanhThuTheoNgay(
                Date.valueOf("2026-07-10"),
                Date.valueOf("2026-07-12")
        );

        assertEquals(2, ketQua.size());
        assertNgay(ketQua.get(0), "2026-07-10", 100000.0, 1);
        assertNgay(ketQua.get(1), "2026-07-12", 150000.0, 1);
    }

    @Test
    void khoangNgayKhongCoDuLieuTraVeGiaTriRongAnToan() {
        Date tuNgay = Date.valueOf("2026-09-01");
        Date denNgay = Date.valueOf("2026-09-30");

        Map<String, Object> tongQuan = thongKeDAO.getTongQuan(tuNgay, denNgay);

        assertEquals(0.0, (double) tongQuan.get("doanhThu"), 0.001);
        assertEquals(0, tongQuan.get("soVe"));
        assertEquals(0, tongQuan.get("soSuatChieu"));
        assertEquals(0.0, (double) tongQuan.get("tyLeLapDay"), 0.001);
        assertTrue(thongKeDAO.getDoanhThuTheoNgay(tuNgay, denNgay).isEmpty());
    }

    private void assertNgay(Object[] row, String ngay, double doanhThu, int soVe) {
        assertEquals(Date.valueOf(ngay), row[0]);
        assertEquals(doanhThu, (double) row[1], 0.001);
        assertEquals(soVe, row[2]);
    }
}

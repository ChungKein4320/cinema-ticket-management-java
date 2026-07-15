package dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import connectDB.ConnectionProvider;
import entity.Phim;

class PhimDAOTest {

    private PhimDAO phimDAO;

    @BeforeEach
    void setUp() throws SQLException {
        String databaseName = "cinema_" + UUID.randomUUID().toString().replace("-", "");
        String url = "jdbc:h2:mem:" + databaseName
                + ";MODE=MSSQLServer;DB_CLOSE_DELAY=-1";
        ConnectionProvider connectionProvider =
                () -> DriverManager.getConnection(url, "sa", "");

        try (Connection con = connectionProvider.openConnection();
             Statement statement = con.createStatement()) {
            statement.execute("""
                CREATE TABLE Phim (
                    maPhim VARCHAR(20) PRIMARY KEY,
                    tenPhim NVARCHAR(255) NOT NULL,
                    thoiLuong INT NOT NULL,
                    theLoai NVARCHAR(100),
                    gioiHanTuoi VARCHAR(20),
                    ngonNgu NVARCHAR(100)
                )
                """);
        }

        phimDAO = new PhimDAO(connectionProvider);
    }

    @Test
    void themVaDocPhimBaoToanTatCaTruong() {
        Phim phim = new Phim("P001", "Mắt Biếc", 117, "Tình cảm", "C13", "Tiếng Việt");

        assertTrue(phimDAO.themPhim(phim));

        Phim ketQua = phimDAO.timPhim("P001");
        assertEquals("P001", ketQua.getMaPhim());
        assertEquals("Mắt Biếc", ketQua.getTenPhim());
        assertEquals(117, ketQua.getThoiLuong());
        assertEquals("Tình cảm", ketQua.getTheLoai());
        assertEquals("C13", ketQua.getGioiHanTuoi());
        assertEquals("Tiếng Việt", ketQua.getNgonNgu());
        assertEquals(1, phimDAO.getAllPhim().size());
    }

    @Test
    void suaTimTheoTenVaXoaPhim() {
        assertTrue(phimDAO.themPhim(
                new Phim("P002", "Dune", 155, "Khoa học viễn tưởng", "C13", "English")
        ));

        Phim daSua = new Phim(
                "P002", "Dune: Part Two", 166,
                "Khoa học viễn tưởng", "C13", "English"
        );
        assertTrue(phimDAO.suaPhim(daSua));

        Phim timThay = phimDAO.timPhimTheoTen("  dune: part two  ");
        assertEquals("P002", timThay.getMaPhim());
        assertEquals(166, timThay.getThoiLuong());

        assertTrue(phimDAO.xoaPhim("P002"));
        assertNull(phimDAO.timPhim("P002"));
        assertTrue(phimDAO.getAllPhim().isEmpty());
    }

    @Test
    void thaoTacVoiMaKhongTonTaiTraVeKetQuaAnToan() {
        assertNull(phimDAO.timPhim("KHONG_TON_TAI"));
        assertFalse(phimDAO.xoaPhim("KHONG_TON_TAI"));
    }
}

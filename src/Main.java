import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;

class SinhVien {
    private String maSV;
    private String hoTen;
    private LocalDate ngaySinh;
    private String nganh;
    private double dtb;
    private String lop;

    public SinhVien(String maSV, String hoTen, LocalDate ngaySinh,
                    String nganh, double dtb, String lop) {
        if (!maSV.matches("(455105\\d{4}|455109\\d{4})")) {
            throw new IllegalArgumentException("Mã SV không hợp lệ!");
        }
        this.maSV = maSV;
        this.hoTen = chuanHoaTen(hoTen);

        int age = Period.between(ngaySinh, LocalDate.now()).getYears();
        if (age < 15 || age > 110) throw new IllegalArgumentException("Tuổi không hợp lệ!");
        this.ngaySinh = ngaySinh;

        if (!nganh.equals("CNTT") && !nganh.equals("KTPM"))
            throw new IllegalArgumentException("Ngành phải CNTT/KTPM!");
        this.nganh = nganh;

        if (dtb < 0 || dtb > 10) throw new IllegalArgumentException("Điểm TB phải [0-10]");
        this.dtb = dtb;
        this.lop = lop;
    }

    private String chuanHoaTen(String name) {
        name = name.trim().toLowerCase();
        String[] parts = name.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

    public String getMaSV() { return maSV; }
    public String getHoTen() { return hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public String getNganh() { return nganh; }
    public double getDtb() { return dtb; }
    public String getLop() { return lop; }

    @Override
    public String toString() {
        return maSV + " | " + hoTen + " | " + ngaySinh + " | " +
                nganh + " | " + dtb + " | " + lop;
    }
}

class SinhVienDAO {
    private Connection conn;
    public SinhVienDAO() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(
                    "jdbc:sqlserver://localhost:1433;databaseName=QLSVN;encrypt=true;trustServerCertificate=true",
                    "sa", "3004"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void them(SinhVien sv) {
        String sql = "INSERT INTO SinhVien(maSV, hoTen, ngaySinh, nganh, dtb, lop) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sv.getMaSV());
            ps.setString(2, sv.getHoTen());
            ps.setDate(3, java.sql.Date.valueOf(sv.getNgaySinh()));
            ps.setString(4, sv.getNganh());
            ps.setDouble(5, sv.getDtb());
            ps.setString(6, sv.getLop());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi thêm: " + e.getMessage());
        }
    }

    public void xoa(String ma) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM SinhVien WHERE maSV=?")) {
            ps.setString(1, ma);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi xóa: " + e.getMessage());
        }
    }

    public void sua(String ma, SinhVien svMoi) {
        String sql = "UPDATE SinhVien SET maSV=?, hoTen=?, ngaySinh=?, nganh=?, dtb=?, lop=? WHERE maSV=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, svMoi.getMaSV());
            ps.setString(2, svMoi.getHoTen());
            ps.setDate(3, java.sql.Date.valueOf(svMoi.getNgaySinh()));
            ps.setString(4, svMoi.getNganh());
            ps.setDouble(5, svMoi.getDtb());
            ps.setString(6, svMoi.getLop());
            ps.setString(7, ma);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi sửa: " + e.getMessage());
        }
    }

    public void inTatCa() {
        inQuery("SELECT * FROM SinhVien");
    }

    public void inTheoLop(String lop) {
        String sql = "SELECT * FROM SinhVien WHERE lop=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lop);
            try (ResultSet rs = ps.executeQuery()) {
                inResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void inTheoNganh(String nganh) {
        String sql = "SELECT * FROM SinhVien WHERE nganh=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nganh);
            try (ResultSet rs = ps.executeQuery()) {
                inResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void inSapXepDtb() {
        inQuery("SELECT * FROM SinhVien ORDER BY dtb DESC");
    }

    public void inTheoThang(int thang) {
        String sql = "SELECT * FROM SinhVien WHERE MONTH(ngaySinh)=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang);
            try (ResultSet rs = ps.executeQuery()) {
                inResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void inQuery(String sql) {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            inResultSet(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void inResultSet(ResultSet rs) throws SQLException {
        while (rs.next()) {
            System.out.println(
                    rs.getString("maSV") + " | " +
                            rs.getString("hoTen") + " | " +
                            rs.getDate("ngaySinh") + " | " +
                            rs.getString("nganh") + " | " +
                            rs.getDouble("dtb") + " | " +
                            rs.getString("lop")
            );
        }
    }
}

public class Main {
    public static void main(String[] args) {
        SinhVienDAO dao = new SinhVienDAO();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Thêm SV");
            System.out.println("2. Xóa SV");
            System.out.println("3. Sửa SV");
            System.out.println("4. In tất cả SV");
            System.out.println("5. In SV theo lớp");
            System.out.println("6. In SV theo ngành");
            System.out.println("7. In SV sắp xếp theo điểm TB");
            System.out.println("8. In SV sinh trong tháng");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            int c = sc.nextInt(); sc.nextLine();

            try {
                switch (c) {
                    case 1 -> {
                        System.out.print("Mã SV: "); String ma = sc.nextLine();
                        System.out.print("Họ tên: "); String ten = sc.nextLine();
                        System.out.print("Ngày sinh (yyyy-MM-dd): "); LocalDate ns = LocalDate.parse(sc.nextLine());
                        System.out.print("Ngành (CNTT/KTPM): "); String nganh = sc.nextLine();
                        System.out.print("Điểm TB: "); double dtb = sc.nextDouble(); sc.nextLine();
                        System.out.print("Lớp: "); String lop = sc.nextLine();
                        dao.them(new SinhVien(ma, ten, ns, nganh, dtb, lop));
                    }
                    case 2 -> {
                        System.out.print("Nhập mã SV cần xóa: "); String ma = sc.nextLine();
                        dao.xoa(ma);
                    }
                    case 3 -> {
                        System.out.print("Nhập mã SV cần sửa: "); String ma = sc.nextLine();
                        System.out.print("Mã SV mới: "); String ma2 = sc.nextLine();
                        System.out.print("Họ tên: "); String ten = sc.nextLine();
                        System.out.print("Ngày sinh (yyyy-MM-dd): "); LocalDate ns = LocalDate.parse(sc.nextLine());
                        System.out.print("Ngành (CNTT/KTPM): "); String nganh = sc.nextLine();
                        System.out.print("Điểm TB: "); double dtb = sc.nextDouble(); sc.nextLine();
                        System.out.print("Lớp: "); String lop = sc.nextLine();
                        dao.sua(ma, new SinhVien(ma2, ten, ns, nganh, dtb, lop));
                    }
                    case 4 -> dao.inTatCa();
                    case 5 -> {
                        System.out.print("Nhập lớp: "); String lop = sc.nextLine();
                        dao.inTheoLop(lop);
                    }
                    case 6 -> {
                        System.out.print("Nhập ngành (CNTT/KTPM): "); String ng = sc.nextLine();
                        dao.inTheoNganh(ng);
                    }
                    case 7 -> dao.inSapXepDtb();
                    case 8 -> {
                        System.out.print("Nhập tháng (1-12): "); int thang = sc.nextInt();
                        dao.inTheoThang(thang);
                    }
                    case 0 -> System.exit(0);
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }
}

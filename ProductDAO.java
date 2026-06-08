import java.sql.*;
import java.time.LocalDate;
public class ProductDAO {
    private Connection getConn() throws SQLException {
        return DBConnection.getConnection();
    }

    // In bang san pham tu ResultSet
    private void printHeader() {
        System.out.println("\n" + "=".repeat(100));
        System.out.printf("%-5s %-22s %-10s %-25s %-12s %-15s %-6s%n",
                "ID", "Ten SP", "Gia", "Tieu de", "Ngay tao", "Danh muc", "TT");
        System.out.println("=".repeat(100));
    }

    private void printRow(ResultSet rs) throws SQLException {
        System.out.printf("%-5d %-22s %-10.2f %-25s %-12s %-15s %-6s%n",
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getFloat("product_price"),
                rs.getString("product_title"),
                rs.getDate("product_created"),
                rs.getString("product_catalog"),
                rs.getBoolean("product_status") ? "Con" : "Ngung");
    }

    // 1. Lay tat ca san pham
    public void getAllProducts() {
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM get_all_products()");
             ResultSet rs = ps.executeQuery()) {

            printHeader();
            boolean has = false;
            while (rs.next()) { has = true; printRow(rs); }
            if (!has) System.out.println("  (Chua co san pham nao)");
            System.out.println("=".repeat(100));

        } catch (SQLException e) {
            System.out.println("Loi: " + e.getMessage());
        }
    }

    // 2. Kiem tra danh muc ton tai
    public boolean checkCatalogExists(String catalog) {
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT check_catalog_exists(?)")) {
            ps.setString(1, catalog);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getBoolean(1);
        } catch (SQLException e) {
            System.out.println("Loi kiem tra danh muc: " + e.getMessage());
        }
        return false;
    }

    // 3. Them san pham
    public void addProduct(Product p) {
        // Kiem tra trung ten
        String checkSql = "SELECT COUNT(*) FROM Product WHERE Product_Name = ?";
        try (Connection conn = getConn()) {
            PreparedStatement ck = conn.prepareStatement(checkSql);
            ck.setString(1, p.getName());
            ResultSet rs = ck.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Ten san pham da ton tai!");
                return;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "CALL add_product(?, ?, ?, ?, ?, ?)");
            ps.setString(1, p.getName());
            ps.setFloat(2, p.getPrice());
            ps.setString(3, p.getTitle());
            ps.setDate(4, Date.valueOf(p.getCreated()));
            ps.setString(5, p.getCatalog());
            ps.setBoolean(6, p.getStatus());
            ps.execute();
            System.out.println("Them san pham thanh cong!");

        } catch (SQLException e) {
            System.out.println("Loi them san pham: " + e.getMessage());
        }
    }

    // 4. Cap nhat san pham
    public void updateProduct(int id, Product p) {
        // Kiem tra ton tai
        if (!productExists(id)) {
            System.out.println("Khong tim thay san pham ID=" + id);
            return;
        }
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(
                     "CALL update_product(?, ?, ?, ?, ?, ?, ?)")) {

            ps.setInt(1, id);
            ps.setString(2, p.getName());
            ps.setFloat(3, p.getPrice());
            ps.setString(4, p.getTitle());
            ps.setDate(5, Date.valueOf(p.getCreated()));
            ps.setString(6, p.getCatalog());
            ps.setBoolean(7, p.getStatus());
            ps.execute();
            System.out.println("Cap nhat san pham ID=" + id + " thanh cong!");

        } catch (SQLException e) {
            if (e.getMessage().contains("unique"))
                System.out.println("Loi: Ten san pham da ton tai!");
            else
                System.out.println("Loi cap nhat: " + e.getMessage());
        }
    }

    // 5. Xoa san pham

    public void deleteProduct(int id) {
        if (!productExists(id)) {
            System.out.println("Khong tim thay san pham ID=" + id);
            return;
        }
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement("CALL delete_product(?)")) {

            ps.setInt(1, id);
            ps.execute();
            System.out.println("Xoa san pham ID=" + id + " thanh cong!");

        } catch (SQLException e) {
            System.out.println("Loi xoa: " + e.getMessage());
        }
    }

    // 6. Tim kiem theo ten

    public void searchByName(String name) {
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM search_product_by_name(?)")) {

            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();

            printHeader();
            boolean has = false;
            while (rs.next()) { has = true; printRow(rs); }
            if (!has) System.out.println("  Khong tim thay san pham nao.");
            System.out.println("=".repeat(100));

        } catch (SQLException e) {
            System.out.println("Loi tim kiem: " + e.getMessage());
        }
    }

    // 7. Sap xep tang dan
    public void sortByPriceAsc() {
        String sql = "SELECT * FROM Product ORDER BY Product_Price ASC";
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            printHeader();
            while (rs.next()) printRow(rs);
            System.out.println("=".repeat(100));

        } catch (SQLException e) {
            System.out.println("Loi sap xep: " + e.getMessage());
        }
    }

    // 8. Thong ke
    public void statisticsByCatalog() {
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM statistics_by_catalog()");
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n" + "=".repeat(40));
            System.out.printf("%-20s %-10s%n", "Danh muc", "So luong");
            System.out.println("=".repeat(40));
            boolean has = false;
            while (rs.next()) {
                has = true;
                System.out.printf("%-20s %-10d%n",
                        rs.getString("catalog"),
                        rs.getLong("total"));
            }
            if (!has) System.out.println("  (Chua co du lieu)");
            System.out.println("=".repeat(40));

        } catch (SQLException e) {
            System.out.println("Loi thong ke: " + e.getMessage());
        }
    }

    // kiem tra san pham ton tai
    public boolean productExists(int id) {
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM Product WHERE Product_Id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}
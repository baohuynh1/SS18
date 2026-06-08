import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
public class Main {
    static ProductDAO dao = new ProductDAO();
    static Scanner    sc  = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            printMenu();
            System.out.print("Chon chuc nang: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so tu 1-8.");
                continue;
            }

            switch (choice) {
                case 1 -> dao.getAllProducts();
                case 2 -> handleAdd();
                case 3 -> handleUpdate();
                case 4 -> handleDelete();
                case 5 -> handleSearch();
                case 6 -> dao.sortByPriceAsc();
                case 7 -> dao.statisticsByCatalog();
                case 8 -> {
                    System.out.println("Tam biet!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Lua chon khong hop le (1-8).");
            }
        }
    }

    //  Them
    static void handleAdd() {
        System.out.println("\n-- THEM SAN PHAM --");
        String name = readNonEmpty("Ten san pham   : ");
        if (name == null) return;

        float price = readFloat("Gia san pham   : ");
        if (price == -1) return;

        String title = readNonEmpty("Tieu de        : ");
        if (title == null) return;

        LocalDate date = readDate("Ngay tao (yyyy-MM-dd): ");
        if (date == null) return;

        String catalog = readNonEmpty("Danh muc       : ");
        if (catalog == null) return;

        System.out.print("Trang thai (1=Con / 0=Ngung) [mac dinh 1]: ");
        String statusStr = sc.nextLine().trim();
        boolean status = !statusStr.equals("0");

        dao.addProduct(new Product(name, price, title, date, catalog, status));
    }

    // Cap nhat
    static void handleUpdate() {
        System.out.println("\n-- CAP NHAT SAN PHAM --");
        int id = readInt("Nhap ID san pham: ");
        if (id == -1) return;

        String name = readNonEmpty("Ten moi        : ");
        if (name == null) return;

        float price = readFloat("Gia moi        : ");
        if (price == -1) return;

        String title = readNonEmpty("Tieu de moi    : ");
        if (title == null) return;

        LocalDate date = readDate("Ngay tao (yyyy-MM-dd): ");
        if (date == null) return;

        String catalog = readNonEmpty("Danh muc moi   : ");
        if (catalog == null) return;

        System.out.print("Trang thai (1=Con / 0=Ngung): ");
        String statusStr = sc.nextLine().trim();
        boolean status = !statusStr.equals("0");

        dao.updateProduct(id, new Product(name, price, title, date, catalog, status));
    }

    //  Xoa san pham
    static void handleDelete() {
        int id = readInt("Nhap ID san pham can xoa: ");
        if (id == -1) return;
        dao.deleteProduct(id);
    }

    //  Tim kiem
    static void handleSearch() {
        System.out.print("Nhap ten can tim: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Ten tim kiem khong duoc bo trong.");
            return;
        }
        dao.searchByName(name);
    }

    //   doc chuoi khong rong
    static String readNonEmpty(String prompt) {
        System.out.print(prompt);
        String val = sc.nextLine().trim();
        if (val.isEmpty()) {
            System.out.println("Gia tri khong duoc bo trong.");
            return null;
        }
        return val;
    }

    // doc so nguyen
    static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Phai nhap so nguyen.");
            return -1;
        }
    }

    //   doc so thuc va kiem tra > 0
    static float readFloat(String prompt) {
        System.out.print(prompt);
        try {
            float val = Float.parseFloat(sc.nextLine().trim());
            if (val <= 0) {
                System.out.println("Gia phai lon hon 0.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            System.out.println("Phai nhap so (vi du: 99000.5).");
            return -1;
        }
    }

    // doc ngay yyyy-MM-dd
    static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        try {
            return LocalDate.parse(sc.nextLine().trim());
        } catch (DateTimeParseException e) {
            System.out.println("Sai dinh dang ngay. Vui long nhap yyyy-MM-dd.");
            return null;
        }
    }

    //  In menu
    static void printMenu() {
        System.out.println("\n********************PRODUCT MANAGEMENT****************");
        System.out.println("1. Danh sach san pham");
        System.out.println("2. Them moi san pham");
        System.out.println("3. Cap nhat san pham");
        System.out.println("4. Xoa san pham");
        System.out.println("5. Tim kiem san pham theo ten");
        System.out.println("6. Sap xep san pham theo gia tang dan");
        System.out.println("7. Thong ke so luong san pham theo danh muc");
        System.out.println("8. Thoat");
        System.out.println("******************************************************");
    }
}
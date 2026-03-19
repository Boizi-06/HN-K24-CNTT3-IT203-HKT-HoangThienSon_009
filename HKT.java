import java.util.*;
import java.util.stream.Collectors;

class Book {
    private String bookId;
    private String bookName;
    private String author;
    private int year;
    private String description;
    private boolean isAvailable;

    public Book() {}

    public String getBookId() { return bookId; }
    public String getBookName() { return bookName; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public boolean isAvailable() { return isAvailable; }

    public void setBookName(String bookName) { this.bookName = bookName; }
    public void setAuthor(String author) { this.author = author; }
    public void setYear(int year) { this.year = year; }
    public void setDescription(String description) { this.description = description; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public void inputData(Scanner sc) {
        while (true) {
            System.out.print("Nhập mã (Bxxx): ");
            String id = sc.nextLine();
            if (id.matches("B\\d{3}")) {
                this.bookId = id;
                break;
            } else System.out.println("Sai định dạng!");
        }

        while (true) {
            System.out.print("Tên: ");
            String name = sc.nextLine();
            if (name.length() >= 5) {
                this.bookName = name;
                break;
            } else System.out.println(">=5 ký tự!");
        }

        while (true) {
            System.out.print("Tác giả: ");
            String a = sc.nextLine();
            if (!a.isEmpty()) {
                this.author = a;
                break;
            } else System.out.println("Không được trống!");
        }

        while (true) {
            try {
                System.out.print("Năm: ");
                int y = Integer.parseInt(sc.nextLine());
                if (y > 1900 && y <= 2026) {
                    this.year = y;
                    break;
                } else System.out.println("Sai năm!");
            } catch (Exception e) {
                System.out.println("Phải nhập số!");
            }
        }

        System.out.print("Mô tả: ");
        this.description = sc.nextLine();

        System.out.print("Còn sách? (true/false): ");
        this.isAvailable = Boolean.parseBoolean(sc.nextLine());
    }

    public static void printHeader() {
        System.out.println("---------------------------------------------------------------------");
        System.out.printf("%-6s %-20s %-15s %-6s %-20s %-10s\n",
                "ID", "Tên", "Tác giả", "Năm", "Mô tả", "Trạng thái");
        System.out.println("---------------------------------------------------------------------");
    }

    public void displayData() {
        System.out.printf("%-6s %-20s %-15s %-6d %-20s %-10s\n",
                bookId, bookName, author, year, description,
                isAvailable ? "Còn" : "Mượn");
    }
}

class LibraryBusiness {
    private static LibraryBusiness instance;
    private List<Book> list = new ArrayList<>();

    private LibraryBusiness() {}

    public static LibraryBusiness getInstance() {
        if (instance == null) instance = new LibraryBusiness();
        return instance;
    }

    public boolean isDuplicate(String id) {
        return list.stream().anyMatch(b -> b.getBookId().equals(id));
    }

    public void add(Book b) {
        if (isDuplicate(b.getBookId())) {
            System.out.println("Mã đã tồn tại!");
            return;
        }
        list.add(b);
        System.out.println("Thêm thành công!");
    }

    public void displayAll() {
        if (list.isEmpty()) {
            System.out.println("Danh sách rỗng!");
            return;
        }
        Book.printHeader();
        list.forEach(Book::displayData);
    }

    public Book findById(String id) {
        return list.stream()
                .filter(b -> b.getBookId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void update(Scanner sc) {
        System.out.print("Nhập ID: ");
        String id = sc.nextLine();

        Book b = findById(id);
        if (b == null) {
            System.out.println("Mã sách không tồn tại!");
            return;
        }

        System.out.print("Tên mới: ");
        String name = sc.nextLine();
        if (!name.isEmpty() && name.length() >= 5) b.setBookName(name);

        System.out.print("Tác giả: ");
        String author = sc.nextLine();
        if (!author.isEmpty()) b.setAuthor(author);

        System.out.print("Năm: ");
        String year = sc.nextLine();
        if (!year.isEmpty()) {
            int y = Integer.parseInt(year);
            if (y > 1900 && y <= 2026) b.setYear(y);
        }

        System.out.print("Mô tả: ");
        String des = sc.nextLine();
        if (!des.isEmpty()) b.setDescription(des);

        System.out.print("Trạng thái: ");
        String st = sc.nextLine();
        if (!st.isEmpty()) b.setAvailable(Boolean.parseBoolean(st));

        System.out.println("Cập nhật xong!");
    }

    public void delete(String id) {
        Book b = findById(id);
        if (b == null) {
            System.out.println("Không tồn tại!");
            return;
        }

        if (!b.isAvailable()) {
            System.out.println("Đang mượn → không xóa!");
            return;
        }

        list.remove(b);
        System.out.println("Xóa thành công!");
    }

    public void search(String key) {
        List<Book> rs = list.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(key.toLowerCase()))
                .collect(Collectors.toList());

        if (rs.isEmpty()) {
            System.out.println("Không tìm thấy!");
            return;
        }

        System.out.println("Tìm thấy: " + rs.size());
        rs.forEach(Book::displayData);
    }

    public void sort() {
        list.sort((a, b) -> b.getYear() - a.getYear());
        System.out.println("Đã sắp xếp!");
    }

    public void statistic() {
        long available = list.stream().filter(Book::isAvailable).count();
        long borrowed = list.size() - available;

        System.out.println("Còn: " + available);
        System.out.println("Đang mượn: " + borrowed);
    }
}

public class LibraryManagement {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LibraryBusiness service = LibraryBusiness.getInstance();

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Hiển thị");
            System.out.println("2. Thêm");
            System.out.println("3. Cập nhật");
            System.out.println("4. Xóa");
            System.out.println("5. Tìm tác giả");
            System.out.println("6. Thống kê");
            System.out.println("7. Sắp xếp");
            System.out.println("8. Thoát");

            int choice;
            try {
                System.out.print("Chọn: ");
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Phải nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    service.displayAll();
                    break;
                case 2:
                    while (true) {
                        Book b = new Book();
                        b.inputData(sc);
                        service.add(b);

                        System.out.print("Tiếp tục? (Y/N): ");
                        if (!sc.nextLine().equalsIgnoreCase("Y")) break;
                    }
                    break;
                case 3:
                    service.update(sc);
                    break;
                case 4:
                    System.out.print("ID xóa: ");
                    service.delete(sc.nextLine());
                    break;
                case 5:
                    System.out.print("Nhập tác giả: ");
                    service.search(sc.nextLine());
                    break;
                case 6:
                    service.statistic();
                    break;
                case 7:
                    service.sort();
                    break;
                case 8:
                    System.exit(0);
                default:
                    System.out.println("Sai!");
            }
        }
    }
}

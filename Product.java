import java.time.LocalDate;

public class Product {
    private int       id;
    private String    name;
    private float     price;
    private String    title;
    private LocalDate created;
    private String    catalog;
    private boolean   status;

    // Constructor  co id
    public Product(String name, float price, String title,
                   LocalDate created, String catalog, boolean status) {
        this.name    = name;
        this.price   = price;
        this.title   = title;
        this.created = created;
        this.catalog = catalog;
        this.status  = status;
    }

    // Constructor day du
    public Product(int id, String name, float price, String title,
                   LocalDate created, String catalog, boolean status) {
        this.id      = id;
        this.name    = name;
        this.price   = price;
        this.title   = title;
        this.created = created;
        this.catalog = catalog;
        this.status  = status;
    }

    public int       getId()      { return id; }
    public String    getName()    { return name; }
    public float     getPrice()   { return price; }
    public String    getTitle()   { return title; }
    public LocalDate getCreated() { return created; }
    public String    getCatalog() { return catalog; }
    public boolean   getStatus()  { return status; }
}
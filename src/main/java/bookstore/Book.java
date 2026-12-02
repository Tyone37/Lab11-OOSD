package bookstore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import java.math.BigDecimal;

@Entity
public class Book extends Product {
    @Column(nullable = false, unique = true, length = 40)
    private String bookCode;

    @Column(nullable = false, length = 200)
    private String author;

    protected Book() {}

    public Book(String bookCode, String name, String author, BigDecimal price) {
        super(name, Money.of(price, "VND"));
        this.bookCode = bookCode;
        this.author = author;
    }

    public String getBookCode() { return bookCode; }
    public String getAuthor() { return author; }

    public void update(String bookCode, String name, String author, BigDecimal price) {
        this.bookCode = bookCode;
        this.author = author;
        setName(name);
        setPrice(Money.of(price, "VND"));
    }
}

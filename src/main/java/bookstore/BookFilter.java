package bookstore;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class BookFilter {
    @Size(max = 200, message = "Từ khóa tối đa 200 ký tự.")
    private String name = "";

    @Size(max = 200, message = "Từ khóa tối đa 200 ký tự.")
    private String author = "";

    @Size(max = 200, message = "Từ khóa tối đa 200 ký tự.")
    private String bookCode = "";

    @PositiveOrZero(message = "Giá trị lọc phải lớn hơn hoặc bằng 0.")
    private BigDecimal minPrice = null;

    @PositiveOrZero(message = "Giá trị lọc phải lớn hơn hoặc bằng 0.")
    private BigDecimal maxPrice = null;

    @PositiveOrZero(message = "Giá trị lọc phải lớn hơn hoặc bằng 0.")
    private Integer minQuantity = null;

    @PositiveOrZero(message = "Giá trị lọc phải lớn hơn hoặc bằng 0.")
    private Integer maxQuantity = null;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getBookCode() { return bookCode; }
    public void setBookCode(String bookCode) { this.bookCode = bookCode; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public Integer getMinQuantity() { return minQuantity; }
    public void setMinQuantity(Integer minQuantity) { this.minQuantity = minQuantity; }

    public Integer getMaxQuantity() { return maxQuantity; }
    public void setMaxQuantity(Integer maxQuantity) { this.maxQuantity = maxQuantity; }

}

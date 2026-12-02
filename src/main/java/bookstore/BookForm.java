package bookstore;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class BookForm {
    @NotBlank(message = "Vui lòng nhập mã sách.")
    @Size(max = 40, message = "Mã sách tối đa 40 ký tự.")
    private String bookCode = "";

    @NotBlank(message = "Vui lòng nhập tên sách.")
    @Size(max = 200, message = "Tên sách tối đa 200 ký tự.")
    private String name = "";

    @NotBlank(message = "Vui lòng nhập tác giả.")
    @Size(max = 200, message = "Tác giả tối đa 200 ký tự.")
    private String author = "";

    @NotNull(message = "Vui lòng nhập giá.")
    @DecimalMin(value = "1", message = "Giá phải lớn hơn 0.")
    @Digits(integer = 12, fraction = 0, message = "Giá là số nguyên VND, tối đa 12 chữ số.")
    private BigDecimal price = null;

    @NotNull(message = "Vui lòng nhập số lượng.")
    @Min(value = 0, message = "Số lượng không được âm.")
    @Max(value = 1000000000, message = "Số lượng tối đa 1 tỷ cuốn.")
    private Integer quantity = 0;

    public String getBookCode() { return bookCode; }
    public void setBookCode(String bookCode) { this.bookCode = bookCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

}

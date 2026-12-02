package bookstore;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final BookCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    public BookService(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
        this.catalog = catalog;
        this.inventory = inventory;
    }

    // Dữ liệu MVP nhỏ, lọc trên các bản ghi tồn đã nạp cùng sản phẩm.
    public List<BookRow> search(BookFilter filter) {
        return inventory.findAll().stream()
                .filter(item -> item.getProduct() instanceof Book)
                .map(item -> row((Book) item.getProduct(), item))
                .filter(book -> contains(book.name(), filter.getName()))
                .filter(book -> contains(book.author(), filter.getAuthor()))
                .filter(book -> filter.getBookCode().isBlank()
                        || book.bookCode().equalsIgnoreCase(filter.getBookCode().strip()))
                .filter(book -> filter.getMinPrice() == null || book.price().compareTo(filter.getMinPrice()) >= 0)
                .filter(book -> filter.getMaxPrice() == null || book.price().compareTo(filter.getMaxPrice()) <= 0)
                .filter(book -> filter.getMinQuantity() == null || book.quantity() >= filter.getMinQuantity())
                .filter(book -> filter.getMaxQuantity() == null || book.quantity() <= filter.getMaxQuantity())
                .sorted(Comparator.comparing(BookRow::bookCode))
                .toList();
    }

    public BookRow get(String id) {
        Book book = findBook(id);
        return row(book, stock(book));
    }

    @Transactional
    public void save(String id, BookForm form) {
        String code = form.getBookCode().strip().toUpperCase(Locale.ROOT);
        catalog.findByBookCode(code).ifPresent(existing -> {
            if (!existing.getId().toString().equals(id)) {
                throw new IllegalArgumentException("Mã sách đã tồn tại.");
            }
        });

        if (id == null) {
            Book book = catalog.save(new Book(code, form.getName().strip(),
                    form.getAuthor().strip(), form.getPrice()));
            inventory.save(new UniqueInventoryItem(book, Quantity.of(form.getQuantity())));
            return;
        }

        Book book = findBook(id);
        book.update(code, form.getName().strip(), form.getAuthor().strip(), form.getPrice());
        UniqueInventoryItem item = stock(book);
        Quantity target = Quantity.of(form.getQuantity());
        Quantity current = item.getQuantity();
        if (target.isGreaterThanOrEqualTo(current)) {
            item.increaseQuantity(target.subtract(current));
        } else {
            item.decreaseQuantity(current.subtract(target));
        }
        catalog.save(book);
        inventory.save(item);
    }

    @Transactional
    public void delete(String id) {
        Book book = findBook(id);
        inventory.delete(stock(book));
        catalog.delete(book);
    }

    private Book findBook(String id) {
        return catalog.findById(ProductIdentifier.of(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sách."));
    }

    private UniqueInventoryItem stock(Book book) {
        return inventory.findByProduct(book)
                .orElseThrow(() -> new IllegalStateException("Sách thiếu bản ghi tồn kho."));
    }

    private BookRow row(Book book, UniqueInventoryItem item) {
        BigDecimal price = book.getPrice().getNumber().numberValueExact(BigDecimal.class);
        int quantity = item.getQuantity().getAmount().intValueExact();
        return new BookRow(book.getId().toString(), book.getBookCode(), book.getName(),
                book.getAuthor(), price, quantity);
    }

    private boolean contains(String value, String keyword) {
        return value.toLowerCase(Locale.ROOT).contains(keyword.strip().toLowerCase(Locale.ROOT));
    }
}

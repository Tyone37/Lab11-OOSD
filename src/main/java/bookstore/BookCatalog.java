package bookstore;

import java.util.Optional;
import org.salespointframework.catalog.Catalog;

public interface BookCatalog extends Catalog<Book> {
    Optional<Book> findByBookCode(String bookCode);
}

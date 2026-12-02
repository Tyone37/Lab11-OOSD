package bookstore;

import java.math.BigDecimal;

public record BookRow(String id, String bookCode, String name, String author,
                      BigDecimal price, int quantity) {}

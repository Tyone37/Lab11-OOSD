package bookstore;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookstoreIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired BookCatalog catalog;
    @Autowired UniqueInventory<UniqueInventoryItem> inventory;
    @Autowired BookService service;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String file = "target/bookstore-test-" + UUID.randomUUID() + ".db";
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + file + "?foreign_keys=on&busy_timeout=5000");
    }

    @BeforeEach
    void reset() {
        inventory.deleteAll();
        catalog.deleteAll();
    }

    @Test
    void crudRendersPagesAndPersistsStockInSqlite() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/books"));
        mvc.perform(get("/books/new")).andExpect(status().isOk());
        create("bk01", "Mắt biếc", "Nguyễn Nhật Ánh", "85000", "12");
        Book book = catalog.findByBookCode("BK01").orElseThrow();
        String id = book.getId().toString();
        assertThat(service.get(id).quantity()).isEqualTo(12);
        assertThat(service.get(id).price()).isEqualByComparingTo("85000");
        mvc.perform(get("/books/" + id)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Mắt biếc")));
        mvc.perform(get("/books/" + id + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/books/" + id).with(csrf()).param("bookCode", "BK02")
                .param("name", "Sách sửa").param("author", "Tác giả mới")
                .param("price", "99000").param("quantity", "3"))
                .andExpect(redirectedUrl("/books"));
        assertThat(catalog.findByBookCode("BK01")).isEmpty();
        assertThat(service.get(id).quantity()).isEqualTo(3);
        assertThat(service.get(id).price()).isEqualByComparingTo("99000");
        mvc.perform(post("/books/" + id).with(csrf()).param("bookCode", "BK02")
                .param("name", "Sách sửa").param("author", "Tác giả mới")
                .param("price", "99000").param("quantity", "20"))
                .andExpect(redirectedUrl("/books"));
        assertThat(service.get(id).quantity()).isEqualTo(20);
        mvc.perform(get("/books/" + id + "/delete")).andExpect(status().isOk());
        assertThat(catalog.count()).isEqualTo(1);
        mvc.perform(post("/books/" + id + "/delete").with(csrf()))
                .andExpect(redirectedUrl("/books"));
        assertThat(catalog.count()).isZero();
        assertThat(inventory.count()).isZero();
        mvc.perform(get("/books/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void filtersCombineAllFiveFieldsAndIncludeRangeBoundaries() throws Exception {
        create("BK01", "Mắt biếc", "Nguyễn Nhật Ánh", "85000", "12");
        create("BK02", "Dế mèn", "Tô Hoài", "45000", "0");
        mvc.perform(get("/books").param("name", "MẮT").param("author", "nhật")
                .param("bookCode", "bk01").param("minPrice", "85000").param("maxPrice", "85000")
                .param("minQuantity", "12").param("maxQuantity", "12"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Mắt biếc")))
                .andExpect(content().string(not(containsString("Dế mèn"))));
        mvc.perform(get("/books").param("maxQuantity", "0"))
                .andExpect(content().string(containsString("Dế mèn")))
                .andExpect(content().string(not(containsString("Mắt biếc"))));
        mvc.perform(get("/books").param("minPrice", "100").param("maxPrice", "1"))
                .andExpect(status().isOk()).andExpect(model().attributeHasErrors("filter"));
        mvc.perform(get("/books").param("minQuantity", "abc"))
                .andExpect(status().isOk()).andExpect(model().attributeHasErrors("filter"));
    }

    @Test
    void invalidAndDuplicateFormsDoNotChangeDatabaseAndCsrfIsRequired() throws Exception {
        create("BK01", "Mắt biếc", "Nguyễn Nhật Ánh", "85000", "12");
        mvc.perform(post("/books").with(csrf()).param("bookCode", " bk01 ")
                .param("name", "Trùng mã").param("author", "A").param("price", "10").param("quantity", "0"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("bookForm", "bookCode"));
        mvc.perform(post("/books").with(csrf()).param("bookCode", "BK03")
                .param("name", " ").param("author", "A").param("price", "-10").param("quantity", "-1"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("bookForm", "name", "price", "quantity"));
        mvc.perform(post("/books").with(csrf()).param("bookCode", "BK04")
                .param("name", "Tên").param("author", "A").param("price", "abc").param("quantity", "1.5"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("bookForm", "price", "quantity"));
        mvc.perform(post("/books")).andExpect(status().isForbidden());
        assertThat(catalog.count()).isEqualTo(1);
        assertThat(inventory.count()).isEqualTo(1);
    }

    private void create(String code, String name, String author, String price, String quantity) throws Exception {
        mvc.perform(post("/books").with(csrf()).param("bookCode", code).param("name", name)
                .param("author", author).param("price", price).param("quantity", quantity))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/books"));
    }
}

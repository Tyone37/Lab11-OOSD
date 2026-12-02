package bookstore;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {
    private final BookService service;

    public BookController(BookService service) { this.service = service; }

    @GetMapping("/")
    public String home() { return "redirect:/books"; }

    @GetMapping("/books")
    public String list(@Valid @ModelAttribute("filter") BookFilter filter,
                       BindingResult errors, Model model) {
        if (!errors.hasErrors()) {
            if (filter.getMinPrice() != null && filter.getMaxPrice() != null
                    && filter.getMinPrice().compareTo(filter.getMaxPrice()) > 0) {
                errors.reject("range", "Khoảng giá không hợp lệ.");
            }
            if (filter.getMinQuantity() != null && filter.getMaxQuantity() != null
                    && filter.getMinQuantity() > filter.getMaxQuantity()) {
                errors.reject("range", "Khoảng số lượng không hợp lệ.");
            }
        }
        model.addAttribute("books", errors.hasErrors() ? List.of() : service.search(filter));
        return "books/list";
    }

    @GetMapping("/books/new")
    public String create(Model model) {
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("title", "Thêm sách");
        model.addAttribute("action", "/books");
        return "books/form";
    }

    @PostMapping("/books")
    public String create(@Valid @ModelAttribute("bookForm") BookForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        return save(null, form, errors, model, redirect);
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable String id, Model model) {
        model.addAttribute("book", service.get(id));
        return "books/detail";
    }

    @GetMapping("/books/{id}/edit")
    public String edit(@PathVariable String id, Model model) {
        BookRow book = service.get(id);
        BookForm form = new BookForm();
        form.setBookCode(book.bookCode());
        form.setName(book.name());
        form.setAuthor(book.author());
        form.setPrice(book.price());
        form.setQuantity(book.quantity());
        model.addAttribute("bookForm", form);
        model.addAttribute("title", "Sửa sách");
        model.addAttribute("action", "/books/" + id);
        return "books/form";
    }

    @PostMapping("/books/{id}")
    public String update(@PathVariable String id, @Valid @ModelAttribute("bookForm") BookForm form,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        return save(id, form, errors, model, redirect);
    }

    @GetMapping("/books/{id}/delete")
    public String confirmDelete(@PathVariable String id, Model model) {
        model.addAttribute("book", service.get(id));
        return "books/delete";
    }

    @PostMapping("/books/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirect) {
        service.delete(id);
        redirect.addFlashAttribute("message", "Đã xóa sách.");
        return "redirect:/books";
    }

    private String save(String id, BookForm form, BindingResult errors,
                        Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("message", "Đã lưu sách.");
                return "redirect:/books";
            } catch (IllegalArgumentException exception) {
                errors.rejectValue("bookCode", "duplicate", exception.getMessage());
            } catch (DataIntegrityViolationException exception) {
                errors.reject("conflict", "Dữ liệu bị trùng hoặc vừa thay đổi. Vui lòng kiểm tra lại.");
            }
        }
        model.addAttribute("title", id == null ? "Thêm sách" : "Sửa sách");
        model.addAttribute("action", id == null ? "/books" : "/books/" + id);
        return "books/form";
    }
}

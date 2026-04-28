package com.re.bookmanager.controller;

import com.re.bookmanager.model.Book;
import com.re.bookmanager.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    // ─── LIST ────────────────────────────────────────────────────────────────
    @GetMapping
    public String list(@RequestParam(name = "keyword",   defaultValue = "") String keyword,
                       @RequestParam(name = "sortField", defaultValue = "") String sortField,
                       @RequestParam(name = "sortDir",   defaultValue = "asc") String sortDir,
                       Model model) {

        model.addAttribute("books",     bookService.getAll(keyword, sortField, sortDir));
        model.addAttribute("keyword",   keyword);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir",   sortDir);
        return "book/list";
    }

    // ─── SHOW ADD FORM ───────────────────────────────────────────────────────
    @GetMapping("/add")
    public String showAddForm() {
        return "book/add";
    }

    // ─── PROCESS ADD ────────────────────────────────────────────────────────
    @PostMapping("/add")
    public String add(@RequestParam(name = "title")           String title,
                      @RequestParam(name = "author")          String author,
                      @RequestParam(name = "isbn")            String isbn,
                      @RequestParam(name = "publicationYear") String publicationYear,
                      @RequestParam(name = "price")           String price,
                      Model model) {

        Map<String, String> errors = new HashMap<>();

        if (title == null || title.isBlank()) {
            errors.put("title", "Tiêu đề không được để trống");
        } else if (title.length() < 5 || title.length() > 150) {
            errors.put("title", "Tiêu đề phải từ 5 đến 150 ký tự");
        }

        if (author == null || author.isBlank()) {
            errors.put("author", "Tác giả không được để trống");
        } else if (author.length() < 2 || author.length() > 100) {
            errors.put("author", "Tác giả phải từ 2 đến 100 ký tự");
        }

        if (isbn == null || isbn.isBlank()) {
            errors.put("isbn", "ISBN không được để trống");
        } else if (!isbn.matches("\\d{13}")) {
            errors.put("isbn", "ISBN phải đúng 13 chữ số, không có dấu gạch");
        } else if (bookService.isIsbnExists(isbn, null)) {
            errors.put("isbn", "ISBN này đã tồn tại trong hệ thống");
        }

        int year = 0;
        try {
            year = Integer.parseInt(publicationYear);
            if (year < 1900 || year > 2026) {
                errors.put("publicationYear", "Năm xuất bản phải từ 1900 đến 2026");
            }
        } catch (NumberFormatException e) {
            errors.put("publicationYear", "Năm xuất bản phải là số");
        }

        double bookPrice = 0;
        try {
            bookPrice = Double.parseDouble(price);
            if (bookPrice < 1000 || bookPrice > 1000000) {
                errors.put("price", "Giá phải từ 1.000 đến 1.000.000 VNĐ");
            }
        } catch (NumberFormatException e) {
            errors.put("price", "Giá phải là một con số");
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors",          errors);
            model.addAttribute("title",           title);
            model.addAttribute("author",          author);
            model.addAttribute("isbn",            isbn);
            model.addAttribute("publicationYear", publicationYear);
            model.addAttribute("price",           price);
            return "book/add";
        }

        bookService.save(new Book(null, title, author, isbn, year, bookPrice));
        return "redirect:/books";
    }

    // ─── SHOW EDIT FORM ─────────────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable(name = "id")                          Long id,
                               @RequestParam(name = "keyword",   defaultValue = "") String keyword,
                               @RequestParam(name = "sortField", defaultValue = "") String sortField,
                               @RequestParam(name = "sortDir",   defaultValue = "asc") String sortDir,
                               Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách id = " + id));

        model.addAttribute("book",      book);
        model.addAttribute("keyword",   keyword);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir",   sortDir);
        return "book/edit";
    }

    // ─── PROCESS EDIT ───────────────────────────────────────────────────────
    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id")                              Long id,
                       @RequestParam(name = "title")                           String title,
                       @RequestParam(name = "author")                          String author,
                       @RequestParam(name = "isbn")                            String isbn,
                       @RequestParam(name = "publicationYear")                 String publicationYear,
                       @RequestParam(name = "price")                           String price,
                       @RequestParam(name = "keyword",   defaultValue = "")    String keyword,
                       @RequestParam(name = "sortField", defaultValue = "")    String sortField,
                       @RequestParam(name = "sortDir",   defaultValue = "asc") String sortDir,
                       Model model) {

        Map<String, String> errors = new HashMap<>();

        if (title == null || title.isBlank()) {
            errors.put("title", "Tiêu đề không được để trống");
        } else if (title.length() < 5 || title.length() > 150) {
            errors.put("title", "Tiêu đề phải từ 5 đến 150 ký tự");
        }

        if (author == null || author.isBlank()) {
            errors.put("author", "Tác giả không được để trống");
        } else if (author.length() < 2 || author.length() > 100) {
            errors.put("author", "Tác giả phải từ 2 đến 100 ký tự");
        }

        if (isbn == null || isbn.isBlank()) {
            errors.put("isbn", "ISBN không được để trống");
        } else if (!isbn.matches("\\d{13}")) {
            errors.put("isbn", "ISBN phải đúng 13 chữ số, không có dấu gạch");
        } else if (bookService.isIsbnExists(isbn, id)) {
            errors.put("isbn", "ISBN này đã tồn tại trong hệ thống");
        }

        int year = 0;
        try {
            year = Integer.parseInt(publicationYear);
            if (year < 1900 || year > 2026) {
                errors.put("publicationYear", "Năm xuất bản phải từ 1900 đến 2026");
            }
        } catch (NumberFormatException e) {
            errors.put("publicationYear", "Năm xuất bản phải là số");
        }

        double bookPrice = 0;
        try {
            bookPrice = Double.parseDouble(price);
            if (bookPrice < 1000 || bookPrice > 1000000) {
                errors.put("price", "Giá phải từ 1.000 đến 1.000.000 VNĐ");
            }
        } catch (NumberFormatException e) {
            errors.put("price", "Giá phải là một con số");
        }

        if (!errors.isEmpty()) {
            int finalYear     = year;
            double finalPrice = bookPrice;
            Book fallback     = bookService.findById(id)
                    .orElse(new Book(id, title, author, isbn, finalYear, finalPrice));
            model.addAttribute("errors",          errors);
            model.addAttribute("book",            fallback);
            model.addAttribute("title",           title);
            model.addAttribute("author",          author);
            model.addAttribute("isbn",            isbn);
            model.addAttribute("publicationYear", publicationYear);
            model.addAttribute("price",           price);
            model.addAttribute("keyword",         keyword);
            model.addAttribute("sortField",       sortField);
            model.addAttribute("sortDir",         sortDir);
            return "book/edit";
        }

        bookService.update(new Book(id, title, author, isbn, year, bookPrice));
        return "redirect:/books?keyword=" + keyword + "&sortField=" + sortField + "&sortDir=" + sortDir;
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id")                              Long id,
                         @RequestParam(name = "keyword",   defaultValue = "")    String keyword,
                         @RequestParam(name = "sortField", defaultValue = "")    String sortField,
                         @RequestParam(name = "sortDir",   defaultValue = "asc") String sortDir) {

        bookService.deleteById(id);
        return "redirect:/books?keyword=" + keyword + "&sortField=" + sortField + "&sortDir=" + sortDir;
    }
}
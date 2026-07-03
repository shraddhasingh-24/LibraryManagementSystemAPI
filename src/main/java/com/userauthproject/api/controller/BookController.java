package com.userauthproject.api.controller;

import com.userauthproject.api.entity.Book;
import  com.userauthproject.api.service.BookService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    private BookService bookService;
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    @PostMapping("/add/{userId}")
    public Book addBook(@RequestBody Book book,
                        @PathVariable Long userId) {
        return bookService.addBook(book , userId);
    }
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }
}
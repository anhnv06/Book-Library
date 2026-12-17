package com.library;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LibraryDemo {
    private static final Logger log = LoggerFactory.getLogger(LibraryDemo.class);

    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook(new Book("978-1", "Java Core", Genre.JAVA, 2));
        lib.addBook(new Book("978-2", "Spring Boot", Genre.SPRING, 1));
        lib.addBook(new Book("978-3", "Docker cơ bản", Genre.DEVOPS, 1));

        Member alice = new Member(1, "Alice");
        Member bob = new Member(2, "Bob");

        lib.borrow(alice, "978-1");
        lib.borrow(bob, "978-1");
        lib.borrow(alice, "978-1"); // đã mượn
        lib.borrow(bob, "978-2");
        lib.borrow(alice, "978-2"); // hết bản Spring

        lib.searchTitle("java");

        log.info("by genre={}", lib.countByGenre());
        log.info("available={}", lib.availableBooks().stream().map(Book::title).toList());
        log.info("return alice 978-1={}", lib.returnBook(1, "978-1"));
        log.info("available after return={}", lib.availableBooks().stream().map(Book::title).toList());

        lib.borrow(alice, "978-2");
    }
}
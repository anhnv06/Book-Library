package com.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryTest {

    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.addBook(new Book("978-1", "Java Core", Genre.JAVA, 2));
    }

    @Test
    void borrowSucceedsWhenCopyAvailable() {
        BorrowResult result = library.borrow(new Member(1, "Alice"), "978-1");

        BorrowOk ok = assertInstanceOf(BorrowOk.class, result);
        assertEquals(1, ok.loan().memberId());
        assertEquals("978-1", ok.loan().isbn());
    }

    @Test
    void borrowDeniedWhenNoCopiesLeft() {
        library.addBook(new Book("978-2", "Spring Boot", Genre.SPRING, 1));
        assertInstanceOf(BorrowOk.class, library.borrow(new Member(1, "Alice"), "978-2"));

        BorrowResult second = library.borrow(new Member(2, "Bob"), "978-2");

        BorrowDenied denied = assertInstanceOf(BorrowDenied.class, second);
        assertTrue(denied.reason().contains("Hết bản"));
    }

    @Test
    void borrowDeniedWhenAlreadyBorrowedSameIsbn() {
        Member alice = new Member(1, "Alice");
        library.borrow(alice, "978-1");

        BorrowResult again = library.borrow(alice, "978-1");

        BorrowDenied denied = assertInstanceOf(BorrowDenied.class, again);
        assertEquals("Đã mượn cuốn này", denied.reason());
    }

    @Test
    void returnBookMakesCopyAvailableAgain() {
        library.addBook(new Book("978-2", "Spring Boot", Genre.SPRING, 1));
        library.borrow(new Member(1, "Alice"), "978-2");

        assertTrue(library.returnBook(1, "978-2"));
        assertInstanceOf(BorrowOk.class, library.borrow(new Member(2, "Bob"), "978-2"));
    }

    @Test
    void addBookRejectsDuplicateIsbn() {
        library.addBook(new Book("978-2", "Spring Boot", Genre.SPRING, 1));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> library.addBook(new Book("978-2", "Other", Genre.OTHER, 1)));

        assertTrue(ex.getMessage().contains("978-2"));
    }

    @Test
    void searchTitleFindsIgnoreCase() {
        var found = library.searchTitle("java");
        assertEquals(1, found.size());
        assertEquals("Java Core", found.getFirst().title());
    }
}
package com.library;

public class LibraryDemo {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook(new Book("978-1", "Java Core", Genre.JAVA, 2));
        lib.addBook(new Book("978-2", "Spring Boot", Genre.SPRING, 1));
        lib.addBook(new Book("978-3", "Docker cơ bản", Genre.DEVOPS, 1));

        Member alice = new Member(1, "Alice");
        Member bob = new Member(2, "Bob");

        System.out.println(lib.describe(lib.borrow(alice, "978-1")));
        System.out.println(lib.describe(lib.borrow(bob, "978-1")));
        System.out.println(lib.describe(lib.borrow(alice, "978-1")));
        System.out.println(lib.describe(lib.borrow(bob, "978-2")));
        System.out.println(lib.describe(lib.borrow(alice, "978-2")));

        System.out.println("search java: " + lib.searchTitle("java"));
        System.out.println("by genre: " + lib.countByGenre());
        System.out.println(
                "available: "
                        + lib.availableBooks().stream().map(Book::title).toList());

        System.out.println("return alice 978-1: " + lib.returnBook(1, "978-1"));
        System.out.println(
                "available after return: "
                        + lib.availableBooks().stream().map(Book::title).toList());
        System.out.println(lib.describe(lib.borrow(alice, "978-2")));
    }
}

package com.library;

public record Book(String isbn, String title, Genre genre, int totalCopies) {
    public Book {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("isbn");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title");
        }
        if (genre == null) {
            throw new IllegalArgumentException("genre");
        }
        if (totalCopies < 0) {
            throw new IllegalArgumentException("copies");
        }
        title = title.strip();
    }
}

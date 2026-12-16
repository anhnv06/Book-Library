package com.library;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class Library {
    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Integer> available = new HashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        if (books.containsKey(book.isbn())) {
            throw new IllegalArgumentException("Trùng ISBN " + book.isbn());
        }
        books.put(book.isbn(), book);
        available.put(book.isbn(), book.totalCopies());
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public BorrowResult borrow(Member member, String isbn) {
        return findByIsbn(isbn)
                .<BorrowResult>map(book -> {
                    boolean already = loans.stream()
                            .anyMatch(l -> l.memberId() == member.id() && l.isbn().equals(isbn));
                    if (already) {
                        return new BorrowDenied("Đã mượn cuốn này");
                    }
                    int left = available.getOrDefault(isbn, 0);
                    if (left <= 0) {
                        return new BorrowDenied("Hết bản: " + book.title());
                    }
                    available.put(isbn, left - 1);
                    Loan loan = new Loan(member.id(), isbn);
                    loans.add(loan);
                    return new BorrowOk(loan);
                })
                .orElseGet(() -> new BorrowDenied("Không có sách " + isbn));
    }

    public boolean returnBook(long memberId, String isbn) {
        boolean removed = loans.removeIf(
                l -> l.memberId() == memberId && l.isbn().equals(isbn));
        if (removed) {
            available.merge(isbn, 1, Integer::sum);
        }
        return removed;
    }

    public List<Book> searchTitle(String keyword) {
        String q = keyword.toLowerCase(Locale.ROOT);
        return books.values().stream()
                .filter(b -> b.title().toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.comparing(Book::title))
                .toList();
    }

    public Map<Genre, Long> countByGenre() {
        return books.values().stream()
                .collect(Collectors.groupingBy(
                        Book::genre,
                        () -> new EnumMap<>(Genre.class),
                        Collectors.counting()));
    }

    public List<Book> availableBooks() {
        return books.values().stream()
                .filter(b -> available.getOrDefault(b.isbn(), 0) > 0)
                .sorted(Comparator.comparing(Book::title))
                .toList();
    }

    public String describe(BorrowResult r) {
        return switch (r) {
            case BorrowOk(Loan loan) ->
                    "OK member=" + loan.memberId() + " isbn=" + loan.isbn();
            case BorrowDenied(String reason) -> "DENIED: " + reason;
        };
    }
}

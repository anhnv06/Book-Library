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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Library {
    private static final Logger log = LoggerFactory.getLogger(Library.class);

    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Integer> available = new HashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        if (books.containsKey(book.isbn())) {
            throw new IllegalArgumentException("Trùng ISBN " + book.isbn());
        }
        books.put(book.isbn(), book);
        available.put(book.isbn(), book.totalCopies());
        log.info("book added isbn={}", book.isbn());
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public BorrowResult borrow(Member member, String isbn) {
        BorrowResult result = borrowInternal(member, isbn);
        switch (result) {
            case BorrowOk(Loan loan) ->
                    log.info("borrow ok memberId={} isbn={}", loan.memberId(), loan.isbn());
            case BorrowDenied(String reason) ->
                    log.info("borrow denied memberId={} isbn={} reason={}", member.id(), isbn, reason);
        }
        return result;
    }

    private BorrowResult borrowInternal(Member member, String isbn) {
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
        } else {
            log.debug("return ignored memberId={} isbn={}", memberId, isbn);
        }
        return removed;
    }

    public List<Book> searchTitle(String keyword) {
        String q = keyword.toLowerCase(Locale.ROOT);
        List<Book> hits = books.values().stream()
                .filter(b -> b.title().toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.comparing(Book::title))
                .toList();
        log.debug("searchTitle keyword={} hits={}", keyword, hits.size());
        return hits;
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
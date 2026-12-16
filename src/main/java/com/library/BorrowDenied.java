package com.library;

public record BorrowDenied(String reason) implements BorrowResult {
}

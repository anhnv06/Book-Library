package com.library;

public sealed interface BorrowResult permits BorrowOk, BorrowDenied {
}

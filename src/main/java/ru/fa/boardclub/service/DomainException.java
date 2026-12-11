package ru.fa.boardclub.service;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}

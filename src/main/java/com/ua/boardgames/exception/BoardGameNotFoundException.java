package com.ua.boardgames.exception;

public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long id) {
        super("Настільну гру з id=" + id + " не знайдено");
    }
}

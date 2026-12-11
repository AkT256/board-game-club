package ru.fa.boardclub.domain;

public enum Role {
    USER("Пользователь"), ORGANIZER("Организатор"), ADMIN("Администратор");
    private final String label;
    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

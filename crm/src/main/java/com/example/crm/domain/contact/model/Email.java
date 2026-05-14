package com.example.crm.domain.contact.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * VALUE OBJECT: El email no es un String — tiene reglas propias.
 * Si usamos String, cualquier "hola" pasaría como email válido.
 */
public final class Email {

    private static final Pattern PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    private final String value;

    private Email(String value) {
        if (value == null || !PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Email inválido: " + value);
        }
        this.value = value.trim().toLowerCase();
    }

    public static Email of(String value) { return new Email(value); }

    public String getValue() { return value; }
    public String getDomain() { return value.substring(value.indexOf('@') + 1); }

    @Override public boolean equals(Object o) {
        if (!(o instanceof Email e)) return false;
        return value.equals(e.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}

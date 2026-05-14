package com.example.crm.domain.contact.model;

import java.util.Objects;

public final class Phone {
    private final String countryCode;
    private final String number;

    private Phone(String countryCode, String number) {
        if (number == null || number.isBlank()) throw new IllegalArgumentException("Número requerido");
        this.countryCode = countryCode != null ? countryCode : "+1";
        this.number = number.replaceAll("[^0-9]", "");
    }

    public static Phone of(String countryCode, String number) { return new Phone(countryCode, number); }
    public static Phone of(String fullNumber) {
        if (fullNumber.startsWith("+")) {
            int spaceIdx = fullNumber.indexOf(' ');
            if (spaceIdx > 0) return new Phone(fullNumber.substring(0, spaceIdx), fullNumber.substring(spaceIdx + 1));
        }
        return new Phone("+1", fullNumber);
    }

    public String getCountryCode() { return countryCode; }
    public String getNumber() { return number; }
    public String getFullNumber() { return countryCode + " " + number; }

    @Override public boolean equals(Object o) {
        if (!(o instanceof Phone p)) return false;
        return countryCode.equals(p.countryCode) && number.equals(p.number);
    }
    @Override public int hashCode() { return Objects.hash(countryCode, number); }
    @Override public String toString() { return getFullNumber(); }
}

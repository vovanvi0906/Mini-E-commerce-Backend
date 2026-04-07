package com.vovanvi.ecommerce.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class RoleConverter implements AttributeConverter<Role, String> {

    @Override
    public String convertToDatabaseColumn(Role role) {
        if (role == null) {
            return null;
        }

        return switch (role) {
            case USER -> "CUSTOMER";
            case ADMIN -> "ADMIN";
        };
    }

    @Override
    public Role convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) {
            return null;
        }

        if ("ADMIN".equalsIgnoreCase(dbValue)) {
            return Role.ADMIN;
        }

        if ("CUSTOMER".equalsIgnoreCase(dbValue) || "USER".equalsIgnoreCase(dbValue)) {
            return Role.USER;
        }

        throw new IllegalArgumentException("Unknown role value: " + dbValue);
    }
}

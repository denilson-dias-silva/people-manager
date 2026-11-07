package com.peoplemanager.peopleapi.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MessagingStatus {

    PENDING(1, "Pendente"),
    READ(2, "Lida");

    private final int id;
    private final String description;

    public static MessagingStatus findById(int id) {
        for (MessagingStatus status : MessagingStatus.values()) {
            if (status.getId() == id) {
                return status;
            }
        }
        throw new IllegalArgumentException("ID de severidade inválido: " + id);
    }
}

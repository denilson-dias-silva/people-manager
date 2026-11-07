package com.peoplemanager.peopleapi.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MessageSeverity {

    LOW(1, "Baixa"),
    MEDIUM(2, "Media"),
    HIGH(3, "Alta"),
    URGENT(4, "Urgente");

    private final int id;
    private final String description;

    public static MessageSeverity findById(int id) {
        for (MessageSeverity severity : MessageSeverity.values()) {
            if (severity.getId() == id) {
                return severity;
            }
        }
        throw new IllegalArgumentException("ID de severidade inválido: " + id);
    }
}

package com.peoplemanager.peopleapi.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationType {

    GLOBAL_MESSAGE(1, "Mensagem Global");

    private final int id;
    private final String description;

    public static NotificationType findById(int id) {
        for (NotificationType type : NotificationType.values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("ID de tipo de notificação inválido: " + id);
    }
}

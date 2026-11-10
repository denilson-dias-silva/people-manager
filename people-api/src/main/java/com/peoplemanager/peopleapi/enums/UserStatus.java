package com.peoplemanager.peopleapi.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserStatus {

    PENDING(1, "Pendente"),
    ACTIVE(2, "Ativo"),
    SUSPENDED(3, "Suspenso"),
    EXCLUDED(4, "Excluído");

    private final int id;
    private final String description;

    public static UserStatus findById(int id) {
        for (UserStatus status : UserStatus.values()) {
            if (status.getId() == id) {
                return status;
            }
        }
        throw new IllegalArgumentException("ID de status inválido: " + id);
    }
}

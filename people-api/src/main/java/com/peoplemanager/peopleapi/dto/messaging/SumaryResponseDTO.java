package com.peoplemanager.peopleapi.dto.messaging;

import lombok.*;
import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SumaryResponseDTO {

    private List<MessageDTO> messages;
    private List<NotificationDTO> notifications;
}

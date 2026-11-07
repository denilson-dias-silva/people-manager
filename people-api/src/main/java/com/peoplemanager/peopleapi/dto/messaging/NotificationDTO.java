package com.peoplemanager.peopleapi.dto.messaging;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {

    @Builder.Default
    private List<NotificationsItemDTO> items = new ArrayList<>();
    private Integer unreadCount;
    private Integer totalCount;
    private Integer pageLimit;
    private Integer pageOffset;

}

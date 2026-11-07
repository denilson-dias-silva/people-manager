package com.peoplemanager.peopleapi.dto.messaging;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationsItemDTO {

	private String type;
	private String title;
	private String detail;
	private String status;
	private LocalDateTime dateTimeNotification;
    
}

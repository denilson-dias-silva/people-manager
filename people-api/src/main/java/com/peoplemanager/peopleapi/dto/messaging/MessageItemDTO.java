package com.peoplemanager.peopleapi.dto.messaging;

import com.peoplemanager.peopleapi.dto.user.UserDTO;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageItemDTO {

	private UserDTO sender;
	private String title;
	private String message;
	private String severity;
	private String status;
	private LocalDateTime dateTimeMessage;
    
}

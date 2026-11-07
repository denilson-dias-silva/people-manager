package com.peoplemanager.peopleapi.service;

import com.peoplemanager.peopleapi.dto.messaging.*;
import com.peoplemanager.peopleapi.dto.user.UserDTO;
import com.peoplemanager.peopleapi.entity.User;
import com.peoplemanager.peopleapi.enums.MessageSeverity;
import com.peoplemanager.peopleapi.enums.MessagingStatus;
import com.peoplemanager.peopleapi.enums.NotificationType;
import com.peoplemanager.peopleapi.mapper.UserMapper;
import com.peoplemanager.peopleapi.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessagingService {
    private final UserRepository userRepository;
    private final UserMapper mapper;

    public MessagingService(UserRepository userRepository, UserMapper mapper) {
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    public SumaryResponseDTO getSummary(String username) {
        User user = userRepository.findByUsername("user_default").orElseThrow(() -> new RuntimeException("User not found"));

        UserDTO userDTO =  mapper.toDTO(user);

        return mockSumaryResponseDTO(userDTO);
    }

    private SumaryResponseDTO mockSumaryResponseDTO(UserDTO userDTO) {

        MessageItemDTO messageItem1 = new MessageItemDTO(userDTO, "Title 1", "Message 1", MessageSeverity.findById(1).name(), MessagingStatus.findById(1).name(),LocalDateTime.now());
        MessageItemDTO messageItem2 = new MessageItemDTO(userDTO, "Title 2", "Message 2", MessageSeverity.findById(2).name(), MessagingStatus.findById(1).name(),LocalDateTime.now().plusHours(4));
        MessageItemDTO messageItem3 = new MessageItemDTO(userDTO, "Title 3", "Message 3", MessageSeverity.findById(3).name(), MessagingStatus.findById(1).name(),LocalDateTime.now().plusDays(2));
        MessageDTO message = new MessageDTO();

        message.getItems().add(messageItem1);
        message.getItems().add(messageItem2);
        message.getItems().add(messageItem3);

        message.setTotalCount(4);
        message.setUnreadCount(message.getItems().size());
        message.setPageLimit(3);
        message.setPageOffset(1);

        //----------------------------------------------------------------------------------------
        NotificationsItemDTO notificationsItem1 = new NotificationsItemDTO(NotificationType.findById(1).name(), "Title 1", "Detail 1", MessagingStatus.findById(1).name(),LocalDateTime.now());
        NotificationsItemDTO notificationsItem2 = new NotificationsItemDTO(NotificationType.findById(1).name(), "Title 2", "Detail 2", MessagingStatus.findById(1).name(),LocalDateTime.now().plusHours(4));
        NotificationsItemDTO notificationsItem3 = new NotificationsItemDTO(NotificationType.findById(1).name(), "Title 3", "Detail 3", MessagingStatus.findById(1).name(),LocalDateTime.now().plusDays(2));
        NotificationsItemDTO notificationsItem4 = new NotificationsItemDTO(NotificationType.findById(1).name(), "Title 4", "Detail 4", MessagingStatus.findById(1).name(),LocalDateTime.now().plusDays(3));
        NotificationDTO notification = new NotificationDTO();

        notification.getItems().add(notificationsItem1);
        notification.getItems().add(notificationsItem2);
        notification.getItems().add(notificationsItem3);

        notification.setTotalCount(15);
        notification.setUnreadCount(notification.getItems().size());
        notification.setPageLimit(3);
        notification.setPageOffset(1);

        return SumaryResponseDTO.builder()
                .messages(List.of(message))
                .notifications(List.of(notification))
                .build();
    }
}

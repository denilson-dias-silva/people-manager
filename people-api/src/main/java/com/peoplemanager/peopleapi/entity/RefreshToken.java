package com.peoplemanager.peopleapi.entity;

import jakarta.persistence.*;
import java.util.Date;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    private Date expiration;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
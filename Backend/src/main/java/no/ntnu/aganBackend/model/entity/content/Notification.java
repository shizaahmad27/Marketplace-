package no.ntnu.aganBackend.model.entity.content;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import no.ntnu.aganBackend.model.entity.user.User;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type; // message, bookmark, reserve, system

    @Column(nullable = false)
    private LocalDateTime time;

    @Column(nullable = false)
    private boolean clickable;

    @Column(nullable = false)
    private boolean unread;

    @Column(columnDefinition = "TEXT")
    private String data; // JSON string with additional data

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // User who receives the notification
}
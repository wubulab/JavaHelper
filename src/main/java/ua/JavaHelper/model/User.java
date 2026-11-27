package ua.JavaHelper.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    private Long chatId;

    private String firstName;

    private LocalDateTime registeredAt;
}

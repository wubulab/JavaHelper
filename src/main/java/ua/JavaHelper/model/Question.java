package ua.JavaHelper.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "questions")
@Data
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String text;

    private String correctAnswer;

    private String optionA;

    private String optionB;

    private String optionC;

    private String optionD;

    @ManyToOne
    @JoinColumn(name = "topic_id")
    private Topic topic;
}

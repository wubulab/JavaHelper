package ua.JavaHelper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.JavaHelper.model.Topic;
import ua.JavaHelper.model.User;
import ua.JavaHelper.model.UserTopicState;
import ua.JavaHelper.repository.UserTopicStateRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BKTService {

    private final UserTopicStateRepository userTopicStateRepository;

    private static final double P_L0 = 0.1;
    private static final double P_T = 0.1;
    private static final double P_G = 0.25;
    private static final double P_S = 0.1;

    @Transactional
    public void updateKnowledge(User user, Topic topic, boolean isCorrect) {
        UserTopicState state = userTopicStateRepository
                .findByUserAndTopic(user, topic)
                .orElse(createInitialState(user, topic));

        double prevL = state.getProbability();
        double posterior;

        if (isCorrect) {
            double numerator = prevL * (1 - P_S);
            double denominator = numerator + (1 - prevL) * P_G;
            posterior = numerator / denominator;
        } else {
            double numerator = prevL * P_S;
            double denominator = numerator + (1 - prevL) * (1 - P_G);
            posterior = numerator / denominator;
        }

        double newProbability = posterior + (1 - posterior) * P_T;

        state.setProbability(newProbability);
        state.setLastUpdated(LocalDateTime.now());

        userTopicStateRepository.save(state);

        log.info("BKT Update: User {} | Topic {} | Answer: {} | Prev P(L): {} | New P(L): {}",
                user.getChatId(),
                topic.getName(),
                isCorrect ? "Correct" : "Incorrect",
                String.format("%.3f", prevL),
                String.format("%.3f", newProbability));
    }

    private UserTopicState createInitialState(User user, Topic topic) {
        UserTopicState state = new UserTopicState();
        state.setUser(user);
        state.setTopic(topic);
        state.setProbability(P_L0);
        state.setLastUpdated(LocalDateTime.now());
        return state;
    }
}

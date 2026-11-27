package ua.JavaHelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.JavaHelper.model.User;
import ua.JavaHelper.model.Topic;
import ua.JavaHelper.model.UserTopicState;

import java.util.Optional;

@Repository
public interface UserTopicStateRepository extends JpaRepository<UserTopicState, Long> {
    Optional<UserTopicState> findByUserAndTopic(User user, Topic topic);
}

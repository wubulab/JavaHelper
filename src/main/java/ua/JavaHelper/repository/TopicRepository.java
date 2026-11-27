package ua.JavaHelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.JavaHelper.model.Topic;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
}

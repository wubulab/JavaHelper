package ua.JavaHelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.JavaHelper.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}

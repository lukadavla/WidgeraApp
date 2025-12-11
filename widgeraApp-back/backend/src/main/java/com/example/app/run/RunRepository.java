package com.example.app.run;

import com.example.app.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RunRepository extends JpaRepository<Run, Long> {
    @EntityGraph(attributePaths = {"image"})
    List<Run> findTop20ByUserOrderByCreatedAtDesc(User user);
}


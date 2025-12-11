package com.example.app.run;

import com.example.app.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RunRepository extends JpaRepository<Run, Long> {
    List<Run> findTop20ByUserOrderByCreatedAtDesc(User user);
}


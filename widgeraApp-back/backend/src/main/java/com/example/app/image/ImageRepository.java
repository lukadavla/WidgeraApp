package com.example.app.image;

import com.example.app.user.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {
    Optional<Image> findByUserAndHash(User user, String hash);
    Optional<Image> findByUserAndStorageUrl(User user, String storageUrl);
}


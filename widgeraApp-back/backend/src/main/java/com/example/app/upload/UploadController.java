package com.example.app.upload;

import com.example.app.common.CurrentUserService;
import com.example.app.image.Image;
import com.example.app.image.ImageRepository;
import com.example.app.user.User;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {

    private final ImageRepository imageRepository;
    private final CurrentUserService currentUserService;
    private final String bucket;

    public UploadController(ImageRepository imageRepository,
                            CurrentUserService currentUserService,
                            @Value("${app.storage.bucket:llm-app-bucket}") String bucket) {
        this.imageRepository = imageRepository;
        this.currentUserService = currentUserService;
        this.bucket = bucket;
    }

    @PostMapping("/sign")
    public ResponseEntity<UploadSignResponse> signUpload(@Valid @RequestBody UploadSignRequest request) {
        User user = currentUserService.getCurrentUser();

        return imageRepository.findByUserAndHash(user, request.getHash())
                .map(existing -> ResponseEntity.ok(
                        new UploadSignResponse(existing.getStorageUrl(), existing.getStorageUrl(), true)))
                .orElseGet(() -> {
                    // For now, simulate a pre-signed URL by constructing a deterministic URL.
                    String finalUrl = String.format(
                            "https://storage.mock/%s/%s/%s", user.getId(), request.getHash(), request.getFilename());
                    Image img = new Image();
                    img.setUser(user);
                    img.setHash(request.getHash());
                    img.setStorageUrl(finalUrl);
                    imageRepository.save(img);
                    return ResponseEntity.ok(new UploadSignResponse(finalUrl, finalUrl, false));
                });
    }
}


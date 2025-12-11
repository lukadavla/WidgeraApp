package com.example.app.run;

import com.example.app.common.CurrentUserService;
import com.example.app.image.Image;
import com.example.app.image.ImageRepository;
import com.example.app.user.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RunService {
    private final RunRepository runRepository;
    private final ImageRepository imageRepository;
    private final CurrentUserService currentUserService;
    private final LlmService llmService;
    private final ObjectMapper mapper;
    private final boolean cacheEnabled;
    private final long cacheTtlSeconds;
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public RunService(RunRepository runRepository,
                      ImageRepository imageRepository,
                      CurrentUserService currentUserService,
                      LlmService llmService,
                      ObjectMapper mapper,
                      @Value("${app.cache.enabled:true}") boolean cacheEnabled,
                      @Value("${app.cache.ttl-seconds:600}") long cacheTtlSeconds) {
        this.runRepository = runRepository;
        this.imageRepository = imageRepository;
        this.currentUserService = currentUserService;
        this.llmService = llmService;
        this.mapper = mapper;
        this.cacheEnabled = cacheEnabled;
        this.cacheTtlSeconds = cacheTtlSeconds;
    }

    @Transactional
    public RunResponse createRun(RunRequest request) {
        User user = currentUserService.getCurrentUser();
        Image image = null;
        if (request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
            image = imageRepository.findByUserAndStorageUrl(user, request.getImageUrl())
                    .orElse(null);
        }

        Run run = new Run();
        run.setUser(user);
        run.setPrompt(request.getPrompt());
        run.setSchemaJson(writeValue(request.getFields()));
        run.setImage(image);
        run.setStatus("PENDING");
        runRepository.save(run);

        try {
            Map<String, Object> output = maybeFromCache(request);
            if (output == null) {
                output = llmService.generateStructuredOutput(request.getPrompt(), request.getFields(), request.getImageUrl());
                saveToCache(request, output);
            }
            run.setStatus("SUCCESS");
            run.setOutputJson(writeValue(output));
            runRepository.save(run);
            return toResponse(run, output);
        } catch (Exception ex) {
            run.setStatus("ERROR");
            run.setErrorText(ex.getMessage());
            runRepository.save(run);
            throw ex;
        }
    }

    public List<RunResponse> listRuns() {
        User user = currentUserService.getCurrentUser();
        return runRepository.findTop20ByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponseSafely)
                .toList();
    }

    private RunResponse toResponseSafely(Run run) {
        Map<String, Object> out = null;
        if (run.getOutputJson() != null) {
            try {
                out = mapper.readValue(run.getOutputJson(), Map.class);
            } catch (Exception ignored) {
            }
        }
        return toResponse(run, out);
    }

    private RunResponse toResponse(Run run, Map<String, Object> output) {
        RunResponse resp = new RunResponse();
        resp.setId(run.getId());
        resp.setPrompt(run.getPrompt());
        resp.setImageUrl(run.getImage() != null ? run.getImage().getStorageUrl() : null);
        resp.setOutput(output);
        resp.setStatus(run.getStatus());
        resp.setError(run.getErrorText());
        resp.setCreatedAt(run.getCreatedAt());
        return resp;
    }

    private String writeValue(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize JSON", e);
        }
    }

    private Map<String, Object> maybeFromCache(RunRequest request) {
        if (!cacheEnabled) return null;
        String key = cacheKey(request);
        CacheEntry entry = cache.get(key);
        if (entry == null) return null;
        if (entry.expiresAt < Instant.now().getEpochSecond()) {
            cache.remove(key);
            return null;
        }
        return entry.payload;
    }

    private void saveToCache(RunRequest request, Map<String, Object> output) {
        if (!cacheEnabled) return;
        String key = cacheKey(request);
        cache.put(key, new CacheEntry(output, Instant.now().getEpochSecond() + cacheTtlSeconds));
    }

    private String cacheKey(RunRequest request) {
        String schema = writeValue(request.getFields());
        String img = request.getImageUrl() == null ? "" : request.getImageUrl();
        return request.getPrompt() + "||" + schema + "||" + img;
    }

    private record CacheEntry(Map<String, Object> payload, long expiresAt) {}
}


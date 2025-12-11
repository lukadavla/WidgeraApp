package com.example.app.run;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/runs")
public class RunController {

    private final RunService runService;

    public RunController(RunService runService) {
        this.runService = runService;
    }

    @PostMapping
    public ResponseEntity<RunResponse> create(@Valid @RequestBody RunRequest request) {
        return ResponseEntity.ok(runService.createRun(request));
    }

    @GetMapping
    public ResponseEntity<List<RunResponse>> list() {
        return ResponseEntity.ok(runService.listRuns());
    }
}


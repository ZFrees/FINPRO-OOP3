package com.Vanguard.backend.controller;

import com.Vanguard.backend.model.Score;
import com.Vanguard.backend.repository.ScoreRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// CORS dibuka untuk semua origin supaya mudah dites.
// Saat sudah publish, ganti "*" dengan domain game kalian.
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class ScoreController {

    public record ScoreRequest(
        @NotBlank @Size(max = 20) String playerName,
        @Min(0) @Max(10_000_000) int score
    ) {
    }

    private final ScoreRepository repository;

    public ScoreController(ScoreRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/scores")
    @ResponseStatus(HttpStatus.CREATED)
    public Score submitScore(@Valid @RequestBody ScoreRequest request) {
        return repository.save(
            new Score(request.playerName().trim(), request.score())
        );
    }

    @GetMapping("/leaderboard")
    public List<Score> leaderboard(
        @RequestParam(defaultValue = "10") int limit
    ) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return repository.findAllByOrderByScoreDescCreatedAtAsc(
            PageRequest.of(0, safeLimit)
        );
    }
}

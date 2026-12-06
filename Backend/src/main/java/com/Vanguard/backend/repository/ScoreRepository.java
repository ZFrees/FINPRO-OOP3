package com.Vanguard.backend.repository;

import com.Vanguard.backend.model.Score;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    // Skor tertinggi dulu; kalau sama, yang lebih dulu masuk di atas
    List<Score> findAllByOrderByScoreDescCreatedAtAsc(Pageable pageable);
}

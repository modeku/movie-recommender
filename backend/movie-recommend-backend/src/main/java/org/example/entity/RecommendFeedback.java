package org.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RecommendFeedback {
    private Long id;
    private Long userId;
    private Long movieId;
    private String action;   // click 或 ignore
    private String recommendType; // for_you / similar / favorite / hot
    private Double matchScore;
    private LocalDateTime createTime;
}
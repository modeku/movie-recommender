package org.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserBrowseHistory {
    private Integer id;
    private Integer userId;
    private Integer movieId;
    private LocalDateTime browseTime;
}
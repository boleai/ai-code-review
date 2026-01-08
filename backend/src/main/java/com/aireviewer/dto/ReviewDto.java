package com.aireviewer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class ReviewDto {
    
    @Data
    public static class ReviewRequest {
        @NotBlank(message = "代码内容不能为空")
        private String code;
        
        @NotBlank(message = "编程语言不能为空")
        private String language;
        
        // AI Provider 选择：qwen 或 ollama，可选，默认使用配置文件中的设置
        private String provider;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewResponse {
        private Long id;
        private String language;
        private String code;
        private Integer score;
        private String summary;
        private List<ReviewIssue> issues;
        private String optimizedCode;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewIssue {
        private Integer lineStart;
        private Integer lineEnd;
        private String severity;  // critical, high, medium, low, info
        private String category;  // bug, security, performance, style, best_practice
        private String message;
        private String suggestion;
        private String fixCode;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewResult {
        private Integer score;
        private String summary;
        private List<ReviewIssue> issues;
        private String optimizedCode;
    }
}

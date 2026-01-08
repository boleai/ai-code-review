package com.aireviewer.service;

import com.aireviewer.dto.ReviewDto;
import com.aireviewer.model.Review;
import com.aireviewer.model.ReviewRepository;
import com.aireviewer.model.User;
import com.aireviewer.model.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final AIReviewService aiReviewService;
    private final ObjectMapper objectMapper;
    
    public ReviewDto.ReviewResponse createReview(ReviewDto.ReviewRequest request, String userEmail) {
        User user = null;
        if (userEmail != null) {
            // 使用 email 查找用户（Supabase 使用 email 作为标识）
            user = userRepository.findByEmail(userEmail).orElse(null);
        }
        
        Review review = Review.builder()
                .user(user)
                .code(request.getCode())
                .language(request.getLanguage())
                .status(Review.ReviewStatus.PROCESSING)
                .build();
        
        review = reviewRepository.save(review);
        
        // 调用 AI 服务进行审查（传递请求中的provider参数）
        final Review savedReview = review;
        ReviewDto.ReviewResult result = aiReviewService.reviewCode(
                request.getCode(), 
                request.getLanguage(),
                request.getProvider()  // 传递前端选择的Provider
        ).block();
        
        // 更新审查结果
        savedReview.setScore(result.getScore());
        savedReview.setSummary(result.getSummary());
        savedReview.setStatus(Review.ReviewStatus.COMPLETED);
        savedReview.setCompletedAt(LocalDateTime.now());
        
        try {
            savedReview.setResult(objectMapper.writeValueAsString(result.getIssues()));
        } catch (JsonProcessingException e) {
            log.error("序列化审查结果失败", e);
        }
        
        reviewRepository.save(savedReview);
        
        return toResponse(savedReview, result.getIssues(), result.getOptimizedCode());
    }
    
    public ReviewDto.ReviewResponse quickReview(ReviewDto.ReviewRequest request) {
        return createReview(request, null);
    }
    
    public ReviewDto.ReviewResponse getReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("审查记录不存在"));
        
        List<ReviewDto.ReviewIssue> issues = parseIssues(review.getResult());
        return toResponse(review, issues);
    }
    
    public List<ReviewDto.ReviewResponse> getUserReviews(String userEmail) {
        if (userEmail == null) {
            throw new RuntimeException("用户未登录");
        }
        
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(review -> toResponse(review, parseIssues(review.getResult())))
                .toList();
    }
    
    private ReviewDto.ReviewResponse toResponse(Review review, List<ReviewDto.ReviewIssue> issues, String optimizedCode) {
        return ReviewDto.ReviewResponse.builder()
                .id(review.getId())
                .language(review.getLanguage())
                .code(review.getCode())
                .score(review.getScore())
                .summary(review.getSummary())
                .issues(issues)
                .optimizedCode(optimizedCode)
                .status(review.getStatus().name())
                .createdAt(review.getCreatedAt())
                .completedAt(review.getCompletedAt())
                .build();
    }
    
    private ReviewDto.ReviewResponse toResponse(Review review, List<ReviewDto.ReviewIssue> issues) {
        return toResponse(review, issues, null);
    }
    
    private List<ReviewDto.ReviewIssue> parseIssues(String result) {
        if (result == null || result.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(result,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ReviewDto.ReviewIssue.class));
        } catch (JsonProcessingException e) {
            log.error("解析审查问题失败", e);
            return new ArrayList<>();
        }
    }
}

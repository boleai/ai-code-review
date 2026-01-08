package com.aireviewer.controller;

import com.aireviewer.dto.ReviewDto;
import com.aireviewer.security.SupabaseUser;
import com.aireviewer.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {
    
    private final ReviewService reviewService;
    
    /**
     * 快速审查（无需登录）
     */
    @PostMapping("/quick")
    public ResponseEntity<ReviewDto.ReviewResponse> quickReview(@Valid @RequestBody ReviewDto.ReviewRequest request) {
        return ResponseEntity.ok(reviewService.quickReview(request));
    }
    
    /**
     * 创建审查（需登录）
     */
    @PostMapping
    public ResponseEntity<ReviewDto.ReviewResponse> createReview(
            @Valid @RequestBody ReviewDto.ReviewRequest request,
            @AuthenticationPrincipal SupabaseUser user) {
        String userEmail = user != null ? user.getEmail() : null;
        return ResponseEntity.ok(reviewService.createReview(request, userEmail));
    }
    
    /**
     * 获取审查详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReviewDto.ReviewResponse> getReview(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReview(id));
    }
    
    /**
     * 获取用户的审查历史
     */
    @GetMapping("/history")
    public ResponseEntity<List<ReviewDto.ReviewResponse>> getUserReviews(
            @AuthenticationPrincipal SupabaseUser user) {
        String userEmail = user != null ? user.getEmail() : null;
        return ResponseEntity.ok(reviewService.getUserReviews(userEmail));
    }
}

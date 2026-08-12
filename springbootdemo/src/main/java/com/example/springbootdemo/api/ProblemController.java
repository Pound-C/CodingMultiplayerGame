package com.example.springbootdemo.api;

import com.example.springbootdemo.dto.request.ProblemCreateRequest;
import com.example.springbootdemo.dto.response.ProblemAdminDto;
import com.example.springbootdemo.dto.response.ProblemDetailDto;
import com.example.springbootdemo.dto.response.ProblemSummaryDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.ProblemService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;

    @GetMapping
    public List<ProblemSummaryDto> listAll() {
        return problemService.listAll();
    }

    @GetMapping("/{slug}")
    public ProblemDetailDto getBySlug(@PathVariable String slug) {
        return problemService.getBySlug(slug);
    }

    @GetMapping("/by-id/{id}")
    public ProblemDetailDto getById(@PathVariable Long id) {
        return problemService.getById(id);
    }

    /** Public submission path: goes into the review queue as PENDING, not published until an admin approves it. */
    @PostMapping
    public ResponseEntity<ProblemAdminDto> submitForReview(
            @AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody ProblemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(problemService.submitForReview(user, request));
    }
}

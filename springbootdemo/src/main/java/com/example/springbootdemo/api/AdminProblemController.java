package com.example.springbootdemo.api;

import com.example.springbootdemo.dto.request.ProblemCreateRequest;
import com.example.springbootdemo.dto.request.ProblemRejectRequest;
import com.example.springbootdemo.dto.response.ProblemAdminDto;
import com.example.springbootdemo.dto.response.ProblemSummaryDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.ProblemService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Admin-only problem management: direct publishing, plus the review queue for public submissions. */
@RestController
@RequestMapping("/api/admin/problems")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProblemController {

    private final ProblemService problemService;

    @PostMapping
    public ResponseEntity<ProblemSummaryDto> create(
            @AuthenticationPrincipal AuthenticatedUser admin, @Valid @RequestBody ProblemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(problemService.createByAdmin(admin, request));
    }

    @GetMapping("/pending")
    public List<ProblemAdminDto> listPending() {
        return problemService.listPending();
    }

    @PostMapping("/{id}/approve")
    public ProblemAdminDto approve(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        return problemService.approve(admin, id);
    }

    @PostMapping("/{id}/reject")
    public ProblemAdminDto reject(
            @AuthenticationPrincipal AuthenticatedUser admin,
            @PathVariable Long id,
            @Valid @RequestBody ProblemRejectRequest request) {
        return problemService.reject(admin, id, request.note());
    }
}

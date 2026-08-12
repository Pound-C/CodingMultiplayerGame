package com.example.springbootdemo.service;

import com.example.springbootdemo.dto.request.ProblemCreateRequest;
import com.example.springbootdemo.dto.response.ProblemAdminDto;
import com.example.springbootdemo.dto.response.ProblemDetailDto;
import com.example.springbootdemo.dto.response.ProblemSummaryDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import java.util.List;

public interface ProblemService {

    List<ProblemSummaryDto> listAll();

    ProblemDetailDto getBySlug(String slug);

    ProblemDetailDto getById(Long id);

    /** Admin authoring path: published immediately. */
    ProblemSummaryDto createByAdmin(AuthenticatedUser admin, ProblemCreateRequest request);

    /** Public authoring path: goes to the review queue as PENDING, not visible in the catalog yet. */
    ProblemAdminDto submitForReview(AuthenticatedUser user, ProblemCreateRequest request);

    List<ProblemAdminDto> listPending();

    ProblemAdminDto approve(AuthenticatedUser admin, Long problemId);

    ProblemAdminDto reject(AuthenticatedUser admin, Long problemId, String note);
}

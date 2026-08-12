package com.example.springbootdemo.service;

import com.example.springbootdemo.dto.request.SubmissionCreateRequest;
import com.example.springbootdemo.dto.response.SubmissionResultDto;
import com.example.springbootdemo.security.AuthenticatedUser;

public interface SubmissionService {

    SubmissionResultDto submit(AuthenticatedUser user, SubmissionCreateRequest request);

    SubmissionResultDto getResult(AuthenticatedUser user, Long submissionId);
}

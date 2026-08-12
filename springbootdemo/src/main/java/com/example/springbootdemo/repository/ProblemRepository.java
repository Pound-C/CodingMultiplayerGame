package com.example.springbootdemo.repository;

import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.enums.ProblemStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, Long> {
    Optional<Problem> findBySlug(String slug);

    List<Problem> findAllByOrderByIdAsc();

    List<Problem> findByStatusOrderByIdAsc(ProblemStatus status);

    List<Problem> findByStatusOrderByCreatedAtAsc(ProblemStatus status);
}

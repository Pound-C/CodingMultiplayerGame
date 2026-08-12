package com.example.springbootdemo.repository;

import com.example.springbootdemo.domain.TestCase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByProblemIdOrderByOrderIndexAsc(Long problemId);

    List<TestCase> findByProblemIdAndIsSampleTrueOrderByOrderIndexAsc(Long problemId);

    List<TestCase> findByProblemIdAndIsSampleFalseOrderByOrderIndexAsc(Long problemId);
}

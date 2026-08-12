package com.example.springbootdemo.domain;

import com.example.springbootdemo.domain.enums.Difficulty;
import com.example.springbootdemo.domain.enums.ProblemStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * paramsJson describes the function signature the harness must generate, e.g.
 * {@code [{"name":"nums","type":"int[]"},{"name":"target","type":"int"}]}.
 * Supported types: int, boolean, string, int[], string[].
 */
@Entity
@Table(name = "problems")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String slug;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(name = "statement_markdown", nullable = false, columnDefinition = "text")
    private String statementMarkdown;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Difficulty difficulty;

    @Column(name = "function_name", nullable = false, length = 64)
    private String functionName;

    @Column(name = "params_json", nullable = false, columnDefinition = "text")
    private String paramsJson;

    @Column(name = "return_type", nullable = false, length = 16)
    private String returnType;

    @Column(name = "java_stub", nullable = false, columnDefinition = "text")
    private String javaStub;

    @Column(name = "python_stub", nullable = false, columnDefinition = "text")
    private String pythonStub;

    @Column(name = "js_stub", nullable = false, columnDefinition = "text")
    private String jsStub;

    @Column(name = "time_limit_ms", nullable = false)
    @Builder.Default
    private Integer timeLimitMs = 2000;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    @Builder.Default
    private ProblemStatus status = ProblemStatus.APPROVED;

    /** Plain FK, not a relation (same pattern as Match.hostUserId) — null for admin-authored problems. */
    @Column(name = "submitted_by_user_id")
    private Long submittedByUserId;

    @Column(name = "reviewed_by_user_id")
    private Long reviewedByUserId;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_note", columnDefinition = "text")
    private String reviewNote;

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    @Builder.Default
    private List<TestCase> testCases = new ArrayList<>();
}

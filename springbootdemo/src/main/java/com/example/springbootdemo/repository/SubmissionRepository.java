package com.example.springbootdemo.repository;

import com.example.springbootdemo.domain.Submission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUserIdOrderBySubmittedAtDesc(Long userId);

    List<Submission> findByMatchIdAndUserIdOrderBySubmittedAtDesc(Long matchId, Long userId);

    List<Submission> findByParticipantIdOrderBySubmittedAtDesc(Long participantId);

    /** Eagerly fetches everything the judge pipeline needs in one round trip, avoiding lazy-loading issues once outside the query's own transaction. */
    @Query(
            "SELECT s FROM Submission s "
                    + "JOIN FETCH s.problem "
                    + "JOIN FETCH s.user "
                    + "LEFT JOIN FETCH s.participant p "
                    + "LEFT JOIN FETCH p.match "
                    + "WHERE s.id = :id")
    Optional<Submission> findByIdWithJudgeContext(@Param("id") Long id);
}

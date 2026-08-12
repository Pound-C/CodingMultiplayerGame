package com.example.springbootdemo.repository;

import com.example.springbootdemo.domain.MatchParticipant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchParticipantRepository extends JpaRepository<MatchParticipant, Long> {
    List<MatchParticipant> findByMatchId(Long matchId);

    Optional<MatchParticipant> findByMatchIdAndUserId(Long matchId, Long userId);

    List<MatchParticipant> findByUserIdOrderByJoinedAtDesc(Long userId);

    @Query(
            "SELECT mp FROM MatchParticipant mp "
                    + "JOIN FETCH mp.match m "
                    + "LEFT JOIN FETCH m.problem "
                    + "WHERE mp.user.id = :userId "
                    + "ORDER BY mp.joinedAt DESC")
    List<MatchParticipant> findByUserIdWithMatchOrderByJoinedAtDesc(@Param("userId") Long userId);
}

package com.example.springbootdemo.repository;

import com.example.springbootdemo.domain.Match;
import com.example.springbootdemo.domain.enums.MatchMode;
import com.example.springbootdemo.domain.enums.MatchStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchRepository extends JpaRepository<Match, Long> {
    Optional<Match> findByRoomCode(String roomCode);

    boolean existsByRoomCode(String roomCode);

    @Query(
            "SELECT DISTINCT m FROM Match m "
                    + "LEFT JOIN FETCH m.participants p "
                    + "LEFT JOIN FETCH p.user "
                    + "LEFT JOIN FETCH m.problem "
                    + "WHERE m.id = :id")
    Optional<Match> findByIdWithDetails(@Param("id") Long id);

    List<Match> findByStatusAndModeIn(MatchStatus status, List<MatchMode> modes);
}

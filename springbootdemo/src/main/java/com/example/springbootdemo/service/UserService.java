package com.example.springbootdemo.service;

import com.example.springbootdemo.dto.response.LeaderboardEntryDto;
import com.example.springbootdemo.dto.response.ProfileStatsDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import java.util.List;

public interface UserService {
    List<LeaderboardEntryDto> getLeaderboard();

    ProfileStatsDto getProfile(AuthenticatedUser authUser);
}

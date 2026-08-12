package com.example.springbootdemo.api;

import com.example.springbootdemo.dto.response.LeaderboardEntryDto;
import com.example.springbootdemo.dto.response.ProfileStatsDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/leaderboard")
    public List<LeaderboardEntryDto> getLeaderboard() {
        return userService.getLeaderboard();
    }

    @GetMapping("/profile")
    public ProfileStatsDto getProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return userService.getProfile(user);
    }
}

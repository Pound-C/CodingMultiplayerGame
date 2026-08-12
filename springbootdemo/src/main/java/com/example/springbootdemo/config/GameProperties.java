package com.example.springbootdemo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "game")
public class GameProperties {
    private int matchDurationSeconds;
    /** Widens over time while a player waits in the duel queue; this is the starting gap. */
    private int duelMinRatingGap;
}

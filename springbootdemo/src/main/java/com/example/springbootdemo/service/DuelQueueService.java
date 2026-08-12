package com.example.springbootdemo.service;

import com.example.springbootdemo.security.AuthenticatedUser;

public interface DuelQueueService {

    void joinQueue(AuthenticatedUser user);

    void leaveQueue(Long userId);
}

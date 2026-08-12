package com.example.springbootdemo.dto.request;

/** No fields today (problem is picked randomly when the host starts the match); a real request
 * body keeps the endpoint free to grow (e.g. difficulty filter) without becoming a bare POST. */
public record LobbyCreateRequest() {}

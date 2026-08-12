package com.example.springbootdemo.judge;

public record CaseOutcome(int caseNumber, CaseStatus status, long elapsedMs, String actual, String error) {}

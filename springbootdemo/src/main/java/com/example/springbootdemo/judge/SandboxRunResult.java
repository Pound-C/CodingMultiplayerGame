package com.example.springbootdemo.judge;

public record SandboxRunResult(int exitCode, String stdout, String stderr, boolean timedOut, String infraError) {

    public static SandboxRunResult ofTimeout() {
        return new SandboxRunResult(-1, "", "", true, null);
    }

    public static SandboxRunResult infraError(String message) {
        return new SandboxRunResult(-1, "", "", false, message);
    }

    public boolean isInfraFailure() {
        return timedOut || infraError != null;
    }
}

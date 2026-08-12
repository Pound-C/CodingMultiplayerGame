package com.example.springbootdemo.judge;

import com.example.springbootdemo.config.JudgeProperties;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Runs one judge submission in a locked-down, disposable Docker container: no network, capped
 * memory/CPU/PIDs, all capabilities dropped, read-only root filesystem (only /tmp is writable,
 * for the Java image's compiled classes), and the submission's source mounted read-only.
 */
@Component
@RequiredArgsConstructor
public class DockerSandboxRunner {

    private final ILogger logger = new LoggerWrapper(getClass());
    private final JudgeProperties judgeProperties;

    public SandboxRunResult run(Path hostWorkDir, String image, int timeoutSeconds) {
        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("run");
        command.add("--rm");
        command.add("--network");
        command.add("none");
        command.add("--memory");
        command.add(judgeProperties.getMemoryLimit());
        command.add("--cpus");
        command.add(judgeProperties.getCpus());
        command.add("--pids-limit");
        command.add(String.valueOf(judgeProperties.getPidsLimit()));
        command.add("--cap-drop");
        command.add("ALL");
        command.add("--security-opt");
        command.add("no-new-privileges");
        command.add("--read-only");
        command.add("--tmpfs");
        command.add("/tmp:rw,size=64m");
        command.add("-v");
        command.add(hostWorkDir.toAbsolutePath() + ":/box:ro");
        command.add(image);

        logger.debug("Running sandbox: image={}, workDir={}", image, hostWorkDir);
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        try {
            Process process = processBuilder.start();
            CompletableFuture<String> stdoutFuture =
                    CompletableFuture.supplyAsync(() -> readAll(process.getInputStream()));
            CompletableFuture<String> stderrFuture =
                    CompletableFuture.supplyAsync(() -> readAll(process.getErrorStream()));

            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                logger.warn("Sandbox run timed out after {}s: image={}", timeoutSeconds, image);
                return SandboxRunResult.ofTimeout();
            }

            String stdout = stdoutFuture.join();
            String stderr = stderrFuture.join();
            return new SandboxRunResult(process.exitValue(), stdout, stderr, false, null);
        } catch (IOException e) {
            logger.error("Failed to start docker sandbox (is Docker Desktop running?)", e);
            return SandboxRunResult.infraError(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return SandboxRunResult.infraError("Interrupted while waiting for sandbox");
        }
    }

    private String readAll(InputStream in) {
        try {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }
}

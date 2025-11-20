package com.eventregistry.generator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class GradleBuildService {
    
    public String buildAndPublish(String sdkDirectory) {
        log.info("Building and publishing SDK at: {}", sdkDirectory);
        
        try {
            Path sdkPath = Paths.get(sdkDirectory);
            
            // Generate gradle wrapper
            generateGradleWrapper(sdkPath);
            
            // Build the project
            executeBuild(sdkPath);
            
            // Publish to Maven local
            publishToMavenLocal(sdkPath);
            
            // Read Maven coordinates from build.gradle
            String mavenCoordinates = extractMavenCoordinates(sdkPath);
            
            log.info("SDK published successfully: {}", mavenCoordinates);
            return mavenCoordinates;
            
        } catch (Exception e) {
            log.error("Failed to build and publish SDK", e);
            throw new RuntimeException("Failed to build and publish SDK: " + e.getMessage(), e);
        }
    }
    
    private void generateGradleWrapper(Path sdkPath) throws IOException, InterruptedException {
        log.info("Generating Gradle wrapper");
        
        ProcessBuilder pb = new ProcessBuilder("gradle", "wrapper", "--gradle-version=8.11");
        pb.directory(sdkPath.toFile());
        pb.redirectErrorStream(true);
        
        Process process = pb.start();
        logProcessOutput(process);
        
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("Gradle wrapper generation failed with exit code: " + exitCode);
        }
    }
    
    private void executeBuild(Path sdkPath) throws IOException, InterruptedException {
        log.info("Executing Gradle build");
        
        String gradlewCommand = isWindows() ? "gradlew.bat" : "./gradlew";
        
        ProcessBuilder pb = new ProcessBuilder(gradlewCommand, "build", "--no-daemon");
        pb.directory(sdkPath.toFile());
        pb.redirectErrorStream(true);
        
        Process process = pb.start();
        logProcessOutput(process);
        
        boolean finished = process.waitFor(5, TimeUnit.MINUTES);
        if (!finished) {
            process.destroy();
            throw new RuntimeException("Gradle build timed out after 5 minutes");
        }
        
        int exitCode = process.exitValue();
        if (exitCode != 0) {
            throw new RuntimeException("Gradle build failed with exit code: " + exitCode);
        }
    }
    
    private void publishToMavenLocal(Path sdkPath) throws IOException, InterruptedException {
        log.info("Publishing to Maven local repository");
        
        String gradlewCommand = isWindows() ? "gradlew.bat" : "./gradlew";
        
        ProcessBuilder pb = new ProcessBuilder(gradlewCommand, "publishToMavenLocal", "--no-daemon");
        pb.directory(sdkPath.toFile());
        pb.redirectErrorStream(true);
        
        Process process = pb.start();
        logProcessOutput(process);
        
        boolean finished = process.waitFor(3, TimeUnit.MINUTES);
        if (!finished) {
            process.destroy();
            throw new RuntimeException("Maven publish timed out after 3 minutes");
        }
        
        int exitCode = process.exitValue();
        if (exitCode != 0) {
            throw new RuntimeException("Maven publish failed with exit code: " + exitCode);
        }
    }
    
    private String extractMavenCoordinates(Path sdkPath) throws IOException {
        Path buildGradle = sdkPath.resolve("build.gradle");
        String content = Files.readString(buildGradle);
        
        String groupId = extractValue(content, "group = '", "'");
        String version = extractValue(content, "version = '", "'");
        
        // Read artifact ID from settings.gradle
        Path settingsGradle = sdkPath.resolve("settings.gradle");
        String settingsContent = Files.readString(settingsGradle);
        String artifactId = extractValue(settingsContent, "rootProject.name = '", "'");
        
        return groupId + ":" + artifactId + ":" + version;
    }
    
    private String extractValue(String content, String prefix, String suffix) {
        int start = content.indexOf(prefix);
        if (start == -1) {
            throw new RuntimeException("Could not find: " + prefix);
        }
        start += prefix.length();
        int end = content.indexOf(suffix, start);
        if (end == -1) {
            throw new RuntimeException("Could not find closing: " + suffix);
        }
        return content.substring(start, end);
    }
    
    private void logProcessOutput(Process process) {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.info("[Gradle] {}", line);
                }
            } catch (IOException e) {
                log.error("Error reading process output", e);
            }
        }).start();
    }
    
    private boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}


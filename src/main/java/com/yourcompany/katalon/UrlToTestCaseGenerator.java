package com.yourcompany.katalon;

import com.kms.katalon.core.configuration.RunConfiguration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;

public class UrlToTestCaseGenerator {

    public void generateFromUrl(String url) throws Exception {
        String scenarioText = fetchScenario(url);
        String groovyScript = callAgentToGenerateGroovy(url, scenarioText);

        String testCaseName = slugify("TC_" + Math.abs(url.hashCode()));
        String projectDir = RunConfiguration.getProjectDir();

        // Write .tc metadata
        Path tcPath = Paths.get(projectDir, "Test Cases", testCaseName + ".tc");
        Files.createDirectories(tcPath.getParent());
        Files.writeString(tcPath, buildTcXml(testCaseName), StandardCharsets.UTF_8);

        // Write Groovy script under Scripts/<TestCaseName>/Script<timestamp>.groovy
        Path scriptsDir = Paths.get(projectDir, "Scripts", testCaseName);
        Files.createDirectories(scriptsDir);
        Path scriptFile = scriptsDir.resolve("Script" + System.currentTimeMillis() + ".groovy");
        Files.writeString(scriptFile, groovyScript, StandardCharsets.UTF_8);
    }

    private String buildTcXml(String name) {
        String guid = UUID.randomUUID().toString();
        return """
        <?xml version="1.0" encoding="UTF-8"?>
        <TestCaseEntity>
           <description></description>
           <name>%s</name>
           <tag></tag>
           <comment></comment>
           <testCaseGuid>%s</testCaseGuid>
        </TestCaseEntity>
        """.formatted(name, guid);
    }

    private String fetchScenario(String url) throws IOException {
        return java.net.http.HttpClient.newHttpClient()
                .send(java.net.http.HttpRequest.newBuilder(java.net.URI.create(url)).GET().build(),
                        java.net.http.HttpResponse.BodyHandlers.ofString())
                .body();
    }

    private String callAgentToGenerateGroovy(String url, String scenarioText) throws IOException, InterruptedException {
        String endpoint = System.getProperty("katalon.agent.endpoint", "http://localhost:5000/generate");
        String payload = """
        {"url": "%s", "scenario": %s}
        """.formatted(url, jsonEscape(scenarioText));

        var req = java.net.http.HttpRequest.newBuilder(java.net.URI.create(endpoint))
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(payload))
                .header("Content-Type", "application/json")
                .build();

        var resp = java.net.http.HttpClient.newHttpClient()
                .send(req, java.net.http.HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() >= 300) {
            throw new IOException("Agent service failed: " + resp.statusCode());
        }

        return resp.body();
    }

    private String slugify(String input) {
        return input.replaceAll("[^a-zA-Z0-9_\\- ]", "").trim().replace(" ", "_");
    }

    private String jsonEscape(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}
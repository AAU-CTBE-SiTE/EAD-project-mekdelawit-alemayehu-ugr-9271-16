package com.site.ketero.configserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Starts the real server against a temporary Git repository, so no network is needed. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ConfigServerIntegrationTest {

    @TempDir
    static Path configRepo;

    @Value("${local.server.port}")
    int port;

    @DynamicPropertySource
    static void useTemporaryRepository(DynamicPropertyRegistry registry) throws Exception {
        Files.writeString(configRepo.resolve("demo-service.yml"), "greeting: default\nshared: kept\n");
        Files.writeString(configRepo.resolve("demo-service-dev.yml"), "greeting: from-dev\n");
        try (Git git = Git.init().setDirectory(configRepo.toFile()).setInitialBranch("main").call()) {
            git.add().addFilepattern(".").call();
            git.commit().setMessage("test config").setAuthor("test", "test@example.com")
                    .setCommitter("test", "test@example.com").setSign(false).call();
        }
        // The Config Server rejects symbolic links, and the macOS temp folder is behind one.
        String uri = configRepo.toRealPath().toUri().toString();
        registry.add("spring.cloud.config.server.git.uri", () -> uri);
    }

    @Test
    void profileFileOverridesDefaultFile() throws Exception {
        String body = get("/demo-service-dev.properties");

        assertThat(body).contains("greeting: from-dev").contains("shared: kept");
    }

    @Test
    void healthIsUp() throws Exception {
        assertThat(get("/actuator/health")).contains("\"status\":\"UP\"");
    }

    private String get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).isEqualTo(200);
            return response.body();
        }
    }
}

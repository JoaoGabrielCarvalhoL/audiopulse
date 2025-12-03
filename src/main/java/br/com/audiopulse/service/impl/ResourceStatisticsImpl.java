package br.com.audiopulse.service.impl;

import br.com.audiopulse.config.ApplicationConfig;
import br.com.audiopulse.domain.ResourceDetails;
import br.com.audiopulse.exception.BusinessException;
import br.com.audiopulse.payload.LinkRequest;
import br.com.audiopulse.service.ResourceStatisticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

@Service
public class ResourceStatisticsImpl  implements ResourceStatisticsService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public ResourceDetails getResourceDetails(LinkRequest link) {
        logger.info("Getting information's of video: {}", link.url());

        ProcessBuilder processBuilder = new ProcessBuilder(
                ApplicationConfig.YTDLP_PATH,
                "--skip-download",
                "--no-warnings",
                "--print-json",
                "--dump-single-json",
                "--extractor-args", "youtube:player_client=default",
                link.url()
        );

        processBuilder.redirectErrorStream(false);

        try {
            Process process = processBuilder.start();

            StringBuilder jsonOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonOutput.append(line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new BusinessException("yt-dlp exited with code: " + exitCode);
            }

            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(jsonOutput.toString(), ResourceDetails.class);

        } catch (IOException e) {
            throw new BusinessException("IO error while executing yt-dlp", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("Interrupted while getting resource details", e);
        }
    }

    @Override
    public String getTitle(LinkRequest request) {
        logger.info("Retrieving title of {}", request);
        ProcessBuilder processBuilder = new ProcessBuilder(ApplicationConfig.YTDLP_PATH,
                "--get-title",
                request.url());
        processBuilder.redirectErrorStream(false);
        try {
            Process process = processBuilder.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String title = reader.readLine();
                int exitCode = process.waitFor();

                if (exitCode != 0 || title == null || title.isBlank()) {
                    throw new BusinessException("The video title could not be obtained.");
                }
                return sanitize(title);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BusinessException("Thread interrupted while retrieving video title.", e);
            }
        } catch (IOException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("Error retrieving video title.", e);
        }
    }

    private String sanitize(String filename) {
        return Normalizer.normalize(filename, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-zA-Z0-9.]", "_");
                //replaceAll("[^a-zA-Z0-9 ._-]", "_");
    }

}

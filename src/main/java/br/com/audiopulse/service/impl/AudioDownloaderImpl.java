package br.com.audiopulse.service.impl;

import br.com.audiopulse.config.ApplicationConfig;
import br.com.audiopulse.exception.BusinessException;
import br.com.audiopulse.payload.LinkRequest;
import br.com.audiopulse.service.AudioDownloaderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class AudioDownloaderImpl implements AudioDownloaderService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final Object YTDLP_LOCK = new Object();

    @Override
    public Path download(LinkRequest link) {
        logger.info("Starting download of audio: {}", link.url());

        synchronized (YTDLP_LOCK) {
            Path temporaryFile;
            try {
                temporaryFile = Files.createTempFile(UUID.randomUUID().toString(), ".mp3");

                List<String> command = List.of(
                        ApplicationConfig.YTDLP_PATH,
                        "--force-overwrites",
                        "--no-warnings",
                        "-f", "ba/b",
                        "--extract-audio",
                        "--audio-format", "mp3",
                        "--audio-quality", "0",
                        "--http-chunk-size", "10M",
                        "--extractor-args", "youtube:player-client=android",
                        "-o", temporaryFile.toAbsolutePath().toString(),
                        link.url()
                );

                ProcessBuilder processBuilder = new ProcessBuilder(command);

                processBuilder.redirectErrorStream(true);
                Process process = processBuilder.start();

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logger.info("[yt-dlp] {}", line);
                    }
                }

                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    throw new BusinessException("Failed to download audio. Exit code: " + exitCode);
                }

                logger.info("Download successful: {}", temporaryFile);
                return temporaryFile;

            } catch (IOException e) {
                throw new BusinessException("IO failure while executing yt-dlp", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BusinessException("Error while downloading audio.", e);
            }
        }
    }
}


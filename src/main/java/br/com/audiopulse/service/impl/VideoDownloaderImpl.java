package br.com.audiopulse.service.impl;

import br.com.audiopulse.config.ApplicationConfig;
import br.com.audiopulse.exception.BusinessException;
import br.com.audiopulse.payload.LinkRequest;
import br.com.audiopulse.service.VideoDownloaderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;


@Service
public class VideoDownloaderImpl implements VideoDownloaderService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final Object YTDLP_LOCK = new Object();

    @Override
    public Path download(LinkRequest link) {
        logger.info("Starting download of video: {}", link.url());

        synchronized (YTDLP_LOCK) {
            Path temporaryFile;
            try {
                temporaryFile = Files.createTempFile(UUID.randomUUID().toString(), ".mp4");

                List<String> command = List.of(
                        ApplicationConfig.YTDLP_PATH,
                        "--force-overwrites",
                        "--no-warnings",
                        "-f", "bv*[ext=mp4][height<=1080]+ba[ext=m4a]/b[ext=mp4]",
                        "--extractor-args", "youtube:player_client=android",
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
                    throw new BusinessException("Failed to download video. Exit code: " + exitCode);
                }

                logger.info("Download successful: {}", temporaryFile);
                return temporaryFile;

            } catch (IOException e) {
                throw new BusinessException("IO failure while executing yt-dlp", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BusinessException("Error while downloading video.", e);
            }
        }


    }
}

package br.com.audiopulse.controller.impl;

import br.com.audiopulse.controller.VideoDownloaderController;
import br.com.audiopulse.payload.LinkRequest;
import br.com.audiopulse.service.VideoDownloaderService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/video")
public class VideoDownloaderControllerImpl implements VideoDownloaderController {

    private final VideoDownloaderService videoDownloaderService;

    public VideoDownloaderControllerImpl(VideoDownloaderService videoDownloaderService) {
        this.videoDownloaderService = videoDownloaderService;
    }

    @Override
    public ResponseEntity<StreamingResponseBody> download(LinkRequest link) {
        final String genericFilename = "video.mp4";
        Path file = this.videoDownloaderService.download(link);

        StreamingResponseBody streaming = outputStream -> {
            try (InputStream inputStream = Files.newInputStream(file)) {
                inputStream.transferTo(outputStream);
                outputStream.flush();
            } finally {
                Files.deleteIfExists(file);
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + genericFilename + "\"")
                .body(streaming);
    }
}

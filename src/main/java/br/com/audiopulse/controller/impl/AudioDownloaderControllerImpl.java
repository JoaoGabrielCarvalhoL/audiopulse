package br.com.audiopulse.controller.impl;

import br.com.audiopulse.controller.AudioDownloaderController;
import br.com.audiopulse.payload.LinkRequest;
import br.com.audiopulse.service.AudioDownloaderService;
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
@RequestMapping("/audio")
public class AudioDownloaderControllerImpl implements AudioDownloaderController {

    private final AudioDownloaderService audioDownloaderService;

    public AudioDownloaderControllerImpl(AudioDownloaderService audioDownloaderService) {
        this.audioDownloaderService = audioDownloaderService;
    }

    @Override
    public ResponseEntity<StreamingResponseBody> download(LinkRequest link) {
        final String genericFilename = "audio.mp3";
        Path file = this.audioDownloaderService.download(link);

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

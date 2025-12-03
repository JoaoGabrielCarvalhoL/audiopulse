package br.com.audiopulse.controller;

import br.com.audiopulse.payload.LinkRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Tag(name = "AudioDownloader Controller", description = "Endpoint to download videos from YouTube on mp3.")
public interface AudioDownloaderController {

    @Operation(summary = "Download audio from YouTube",
            description = "Download a YouTube audio from movie by providing url.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Audio downloaded successfully."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "Video not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @PostMapping("/download")
    ResponseEntity<StreamingResponseBody> download(@RequestBody @Valid LinkRequest link);

}

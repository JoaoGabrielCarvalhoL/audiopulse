package br.com.audiopulse.controller;

import br.com.audiopulse.domain.ResourceDetails;
import br.com.audiopulse.payload.LinkRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@Tag(name = "ResourceStatistics Controller", description = "Endpoint to retrieve information's from Videos on Youtube.")
public interface ResourceStatisticsController {

    @Operation(summary = "Retrieve information of resource on Youtube.",
            description = "Fetch detailed information about a single YouTube video using its URL, including title, description, duration, uploader, and thumbnail.")
    @ApiResponses(value = { @ApiResponse(responseCode = "200", description = "OK.", content =
            { @Content(schema = @Schema(implementation = ResourceDetails.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request."),
            @ApiResponse(responseCode = "404", description = "Not Found."),
            @ApiResponse(responseCode = "500", description = "Internal Server Error.")})
    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    ResponseEntity<ResourceDetails> getResourceInformationsFromUrl(@RequestBody @Valid LinkRequest request);
}

package br.com.audiopulse.controller.impl;

import br.com.audiopulse.controller.ResourceStatisticsController;
import br.com.audiopulse.domain.ResourceDetails;
import br.com.audiopulse.payload.LinkRequest;
import br.com.audiopulse.service.ResourceStatisticsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics")
public class ResourceStatisticsControllerImpl implements ResourceStatisticsController {

    private final ResourceStatisticsService resourceStatisticsService;

    public ResourceStatisticsControllerImpl(ResourceStatisticsService resourceStatisticsService) {
        this.resourceStatisticsService = resourceStatisticsService;
    }

    @Override
    public ResponseEntity<ResourceDetails> getResourceInformationsFromUrl(LinkRequest request) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.resourceStatisticsService.getResourceDetails(request));
    }
}

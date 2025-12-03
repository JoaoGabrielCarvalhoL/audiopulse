package br.com.audiopulse.service;

import br.com.audiopulse.domain.ResourceDetails;
import br.com.audiopulse.payload.LinkRequest;

public interface ResourceStatisticsService {

    ResourceDetails getResourceDetails(final LinkRequest request);

    String getTitle(final LinkRequest request);
}

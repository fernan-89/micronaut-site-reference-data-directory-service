package com.thinklab.application.usecase;

import com.thinklab.application.dto.request.CreateSiteRequest;
import com.thinklab.application.dto.response.SiteResponse;
import com.thinklab.application.mapper.SiteMapper;
import com.thinklab.domain.repository.SiteRepository;
import com.thinklab.kit.domain.HashServicePort;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Orchestrates the business flow for Site creation (BIAN Behavior Qualifier: {@code initiate}).
 */
@Singleton
public class InitiateSiteUseCase {

    private static final Logger log = LoggerFactory.getLogger(InitiateSiteUseCase.class);

    private final HashServicePort hashServicePort;
    private final SiteRepository siteRepository;

    public InitiateSiteUseCase(HashServicePort hashServicePort, SiteRepository siteRepository) {
        this.hashServicePort = hashServicePort;
        this.siteRepository = siteRepository;
    }

    /** The site belongs to {@code organisationId}, the caller's: a request that names another organisation is refused (ADR-033). */
    public Mono<SiteResponse> execute(UUID organisationId, CreateSiteRequest request) {
        if (!request.organisationId().equals(organisationId)) {
            return Mono.error(new IllegalArgumentException("The organisation in the body is not the one that makes the request."));
        }
        log.info("[USE CASE] Initiating site creation for organisation: {}", organisationId);

        return hashServicePort.generateSovereignId("site-creation")
                .map(sovereignId -> SiteMapper.toDomain(request, sovereignId))
                .flatMap(siteRepository::create)
                .map(saved -> {
                    log.info("[USE CASE] Site successfully created with ID: {}", saved.getId());
                    return SiteMapper.toResponse(saved);
                });
    }
}

package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.thinklab.kit.data.DeclaredIndexes;
import jakarta.inject.Singleton;

import java.util.List;

/**
 * The indexes of the collection, which the kit creates at startup (kit ADR-012). One serves the search by distance and the other the sites
 * of an organisation. A site without a location stays out of the first.
 */
@Singleton
public class SiteIndexes implements DeclaredIndexes {

    @Override
    public String collection() {
        return SiteMongoRepositoryAdapter.COLLECTION_NAME;
    }

    @Override
    public List<IndexModel> indexes() {
        return List.of(
                new IndexModel(Indexes.geo2dsphere("location"), new IndexOptions().name("location_2dsphere").sparse(true)),
                new IndexModel(Indexes.ascending("organisationId", "status"), new IndexOptions().name("organisationId_1_status_1")));
    }
}

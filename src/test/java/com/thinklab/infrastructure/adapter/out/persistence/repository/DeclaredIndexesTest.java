package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.thinklab.kit.data.DeclaredIndexes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Which indexes the service asks the kit for. That MongoDB creates and obeys them is proved in the integration suite. */
class DeclaredIndexesTest {

    private static List<String> names(DeclaredIndexes declared, Predicate<IndexModel> which) {
        return declared.indexes().stream().filter(which).map(index -> index.getOptions().getName()).toList();
    }

    @Test
    @DisplayName("site: every index keeps the name it has in the databases that already exist")
    void siteIndexes() {
        SiteIndexes declared = new SiteIndexes();

        assertEquals(SiteMongoRepositoryAdapter.COLLECTION_NAME, declared.collection());
        assertEquals(List.of("location_2dsphere", "organisationId_1_status_1"), names(declared, index -> true));
        assertEquals(List.of(), names(declared, index -> index.getOptions().isUnique()));
    }
}

package com.meilisearch.sdk.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import com.meilisearch.sdk.json.GsonJsonHandler;
import com.meilisearch.sdk.json.JacksonJsonHandler;
import com.meilisearch.sdk.json.JsonHandler;
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.Test;

class FacetingTest {
    private final List<JsonHandler> handlers =
            List.of(new GsonJsonHandler(), new JacksonJsonHandler());

    @Test
    void serializesOnlySetFields() {
        Faceting faceting = new Faceting();
        HashMap<String, FacetSortValue> sortFacetValuesBy = new HashMap<>();
        sortFacetValuesBy.put("*", FacetSortValue.COUNT);
        faceting.setSortFacetValuesBy(sortFacetValuesBy);

        for (JsonHandler handler : handlers) {
            assertThat(
                    handler.encode(faceting),
                    is(equalTo("{\"sortFacetValuesBy\":{\"*\":\"count\"}}")));
        }
    }

    @Test
    void deserializesFaceting() {
        String response = "{\"maxValuesPerFacet\":100,\"sortFacetValuesBy\":{\"*\":\"alpha\"}}";

        for (JsonHandler handler : handlers) {
            Faceting faceting = handler.decode(response, Faceting.class);
            assertThat(faceting.getMaxValuesPerFacet(), is(equalTo(100)));
            assertThat(faceting.getSortFacetValuesBy().get("*"), is(FacetSortValue.ALPHA));
        }
    }
}

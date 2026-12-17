package com.meilisearch.sdk.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import com.meilisearch.sdk.json.GsonJsonHandler;
import com.meilisearch.sdk.json.JacksonJsonHandler;
import com.meilisearch.sdk.json.JsonHandler;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class DynamicSearchRuleTest {
    private final GsonJsonHandler jsonHandler = new GsonJsonHandler();

    @Test
    void serializesFilterConditionValues() {
        Map<String, Object> conditions =
                Map.of(
                        "filter",
                        Map.of(
                                "values",
                                Map.of(
                                        "color", "red",
                                        "category", "shirt")));
        Map<String, Object> actions =
                Map.of("pin", List.of(Map.of("indexUid", "products", "id", "123", "position", 1)));

        DynamicSearchRule rule =
                new DynamicSearchRule("test-filter", "Filter rule", 1, true, conditions, actions);

        JSONObject json = new JSONObject(jsonHandler.encode(rule));
        JSONObject values =
                json.getJSONObject("conditions").getJSONObject("filter").getJSONObject("values");

        assertThat(values.getString("color"), is(equalTo("red")));
        assertThat(values.getString("category"), is(equalTo("shirt")));
    }

    @Test
    void deserializesLastUpdatedAt() {
        String lastUpdatedAt = "2026-07-28T08:30:00Z";
        String response =
                "{\"uid\":\"test-filter\",\"description\":\"Filter rule\","
                        + "\"precedence\":1,\"active\":true,\"conditions\":{},\"actions\":{},"
                        + "\"lastUpdatedAt\":\""
                        + lastUpdatedAt
                        + "\"}";

        DynamicSearchRule rule = jsonHandler.decode(response, DynamicSearchRule.class);

        assertThat(rule.getPrecedence(), is(equalTo(1)));
        assertThat(rule.getLastUpdatedAt(), is(equalTo(lastUpdatedAt)));
    }

    @Test
    void deserializesPinAndScaleActions() {
        String response =
                "{\"uid\":\"r1\",\"active\":true,"
                        + "\"conditions\":{\"query\":{\"words\":\"shoe\"},"
                        + "\"time\":{\"start\":\"2026-01-01T00:00:00Z\",\"end\":\"2027-01-01T00:00:00Z\"}},"
                        + "\"actions\":{\"pin\":[{\"indexUid\":\"products\",\"id\":\"1\",\"position\":0}],"
                        + "\"scale\":[{\"indexUid\":\"products\",\"filter\":\"color = red\",\"weight\":2.5}]}}";

        for (JsonHandler handler : List.of(jsonHandler, new JacksonJsonHandler())) {
            DynamicSearchRule rule = handler.decode(response, DynamicSearchRule.class);
            JSONObject actions = new JSONObject(jsonHandler.encode(rule.getActions()));

            assertThat(rule.getPrecedence(), is(nullValue()));
            assertThat(
                    actions.getJSONArray("pin").getJSONObject(0).getString("id"), is(equalTo("1")));
            assertThat(
                    actions.getJSONArray("scale").getJSONObject(0).getDouble("weight"),
                    is(equalTo(2.5)));
        }
    }

    @Test
    void serializesOnlySetFields() {
        DynamicSearchRule rule = new DynamicSearchRule();
        rule.setActive(false);

        for (JsonHandler handler : List.of(jsonHandler, new JacksonJsonHandler())) {
            assertThat(handler.encode(rule), is(equalTo("{\"active\":false}")));
        }
    }
}

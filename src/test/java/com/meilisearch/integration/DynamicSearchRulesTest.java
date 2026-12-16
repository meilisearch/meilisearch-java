package com.meilisearch.integration;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import com.meilisearch.integration.classes.AbstractIT;
import com.meilisearch.sdk.exceptions.MeilisearchException;
import com.meilisearch.sdk.json.GsonJsonHandler;
import com.meilisearch.sdk.model.DynamicSearchRule;
import com.meilisearch.sdk.model.DynamicSearchRulesQuery;
import com.meilisearch.sdk.model.Results;
import com.meilisearch.sdk.model.TaskInfo;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class DynamicSearchRulesTest extends AbstractIT {

    @BeforeEach
    public void initialize() throws MeilisearchException {
        this.setUp();
        Map<String, Boolean> features =
                client.experimentalFeatures(Collections.singletonMap("dynamicSearchRules", true));
        assertThat(features.get("dynamicSearchRules"), equalTo(true));
    }

    @AfterAll
    static void cleanMeilisearch() {
        cleanup();
    }

    private DynamicSearchRule buildTestRule(String uid) {
        Map<String, Object> conditions =
                Map.of(
                        "query",
                        Map.of("words", "shoe"),
                        "time",
                        Map.of("start", "2026-01-01T00:00:00Z", "end", "2027-01-01T00:00:00Z"));
        Map<String, Object> actions =
                Map.of(
                        "pin",
                        List.of(Map.of("indexUid", "products", "id", "1", "position", 0)),
                        "scale",
                        List.of(
                                Map.of(
                                        "indexUid",
                                        "products",
                                        "filter",
                                        "color = red",
                                        "weight",
                                        2.5)));

        return new DynamicSearchRule(uid, "Test rule", 5, true, conditions, actions);
    }

    private Map<String, Object> buildFilterCondition(String color) {
        return Map.of("filter", Map.of("values", Map.of("color", color, "category", "shirt")));
    }

    @Test
    public void testUpdateDynamicSearchRule() throws MeilisearchException {
        DynamicSearchRule rule = buildTestRule("test-rule");

        TaskInfo task = client.updateDynamicSearchRule("test-rule", rule);
        client.waitForTask(task.getTaskUid());

        DynamicSearchRule fetched = client.getDynamicSearchRule("test-rule");
        assertThat(fetched.getUid(), equalTo("test-rule"));
        assertThat(fetched.getDescription(), equalTo("Test rule"));
        assertThat(fetched.getPrecedence(), equalTo(5));
        assertThat(fetched.getActive(), equalTo(true));
        assertThat(fetched.getLastUpdatedAt(), notNullValue());

        JSONObject conditions =
                new JSONObject(new GsonJsonHandler().encode(fetched.getConditions()));
        assertThat(conditions.getJSONObject("query").getString("words"), equalTo("shoe"));
        assertThat(
                conditions.getJSONObject("time").getString("end"), equalTo("2027-01-01T00:00:00Z"));

        JSONObject actions = new JSONObject(new GsonJsonHandler().encode(fetched.getActions()));
        JSONObject pin = actions.getJSONArray("pin").getJSONObject(0);
        assertThat(pin.getString("indexUid"), equalTo("products"));
        assertThat(pin.getString("id"), equalTo("1"));
        assertThat(pin.getInt("position"), equalTo(0));
        JSONObject scale = actions.getJSONArray("scale").getJSONObject(0);
        assertThat(scale.getString("filter"), equalTo("color = red"));
        assertThat(scale.getDouble("weight"), equalTo(2.5));
    }

    @Test
    public void testPartialUpdateDynamicSearchRule() throws MeilisearchException {
        TaskInfo createTask =
                client.updateDynamicSearchRule("test-partial", buildTestRule("test-partial"));
        client.waitForTask(createTask.getTaskUid());

        DynamicSearchRule patch = new DynamicSearchRule();
        patch.setActive(false);
        TaskInfo updateTask = client.updateDynamicSearchRule("test-partial", patch);
        client.waitForTask(updateTask.getTaskUid());

        DynamicSearchRule updated = client.getDynamicSearchRule("test-partial");
        assertThat(updated.getActive(), equalTo(false));
        assertThat(updated.getDescription(), equalTo("Test rule"));
        assertThat(updated.getPrecedence(), equalTo(5));
        assertThat(updated.getActions(), notNullValue());
    }

    @Test
    public void testCreateAndUpdateDynamicSearchRuleWithFilterCondition()
            throws MeilisearchException {
        DynamicSearchRule rule = buildTestRule("test-filter");
        rule.setConditions(buildFilterCondition("red"));

        TaskInfo createTask = client.updateDynamicSearchRule("test-filter", rule);
        client.waitForTask(createTask.getTaskUid());

        DynamicSearchRule created = client.getDynamicSearchRule("test-filter");
        JSONObject createdConditions =
                new JSONObject(new GsonJsonHandler().encode(created.getConditions()));
        assertThat(
                createdConditions
                        .getJSONObject("filter")
                        .getJSONObject("values")
                        .getString("color"),
                equalTo("red"));

        rule.setConditions(buildFilterCondition("blue"));
        TaskInfo updateTask = client.updateDynamicSearchRule("test-filter", rule);
        client.waitForTask(updateTask.getTaskUid());

        DynamicSearchRule updated = client.getDynamicSearchRule("test-filter");
        JSONObject updatedConditions =
                new JSONObject(new GsonJsonHandler().encode(updated.getConditions()));
        assertThat(
                updatedConditions
                        .getJSONObject("filter")
                        .getJSONObject("values")
                        .getString("color"),
                equalTo("blue"));
        assertThat(updated.getLastUpdatedAt(), notNullValue());
    }

    @Test
    public void testGetDynamicSearchRule() throws MeilisearchException {
        DynamicSearchRule rule = buildTestRule("test-rule-get");
        TaskInfo task = client.updateDynamicSearchRule("test-rule-get", rule);
        client.waitForTask(task.getTaskUid());

        DynamicSearchRule fetched = client.getDynamicSearchRule("test-rule-get");
        assertThat(fetched, notNullValue());
        assertThat(fetched.getUid(), equalTo("test-rule-get"));
    }

    @Test
    public void testListDynamicSearchRules() throws MeilisearchException {
        TaskInfo task1 = client.updateDynamicSearchRule("rule-one", buildTestRule("rule-one"));
        client.waitForTask(task1.getTaskUid());
        TaskInfo task2 = client.updateDynamicSearchRule("rule-two", buildTestRule("rule-two"));
        client.waitForTask(task2.getTaskUid());

        Results<DynamicSearchRule> results =
                client.listDynamicSearchRules(new DynamicSearchRulesQuery());

        assertThat(results.getResults().length >= 2, equalTo(true));
        assertThat(results.getResults()[0].getLastUpdatedAt(), notNullValue());
        assertThat(results.getResults()[0].getActions(), notNullValue());

        Results<DynamicSearchRule> page =
                client.listDynamicSearchRules(
                        new DynamicSearchRulesQuery()
                                .setOffset(1)
                                .setLimit(1)
                                .setFilter(Map.of("active", true)));
        assertThat(page.getResults().length, equalTo(1));
        assertThat(page.getOffset(), equalTo(1));
        assertThat(page.getLimit(), equalTo(1));
    }

    @Test
    public void testDeleteDynamicSearchRule() throws MeilisearchException {
        DynamicSearchRule rule = buildTestRule("test-rule-delete");
        TaskInfo createTask = client.updateDynamicSearchRule("test-rule-delete", rule);
        client.waitForTask(createTask.getTaskUid());

        TaskInfo deleteTask = client.deleteDynamicSearchRule("test-rule-delete");
        client.waitForTask(deleteTask.getTaskUid());

        MeilisearchException exception =
                org.junit.jupiter.api.Assertions.assertThrows(
                        MeilisearchException.class,
                        () -> client.getDynamicSearchRule("test-rule-delete"));
        assertThat(exception, notNullValue());
    }
}

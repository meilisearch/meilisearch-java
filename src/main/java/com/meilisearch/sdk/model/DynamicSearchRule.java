package com.meilisearch.sdk.model;

import java.io.Serializable;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

/**
 * Meilisearch Dynamic Search Rule.
 *
 * <p>Fields left to {@code null} are not sent, so an update only changes the fields that are set.
 *
 * @see <a href="https://www.meilisearch.com/docs/capabilities/search_rules/overview">API
 *     specification</a>
 */
@Getter
@Setter
public class DynamicSearchRule implements Serializable {
    protected String uid;
    protected String description;
    protected Integer precedence;
    protected Boolean active;
    /**
     * Conditions, e.g. {@code {"query": {"words": "shoe"}, "time": {"start": "...", "end": "..."}}}
     */
    protected Map<String, Object> conditions;
    /**
     * Actions by kind, e.g. {@code {"pin": [{"indexUid": "products", "id": "1", "position": 0}],
     * "scale": [{"indexUid": "products", "filter": "color = red", "weight": 2.0}]}}
     */
    protected Map<String, Object> actions;

    protected String lastUpdatedAt;

    public DynamicSearchRule() {}

    public DynamicSearchRule(
            String uid,
            String description,
            Integer precedence,
            Boolean active,
            Map<String, Object> conditions,
            Map<String, Object> actions) {
        this.uid = uid;
        this.description = description;
        this.precedence = precedence;
        this.active = active;
        this.conditions = conditions;
        this.actions = actions;
    }
}

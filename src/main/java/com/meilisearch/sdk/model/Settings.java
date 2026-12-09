package com.meilisearch.sdk.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.HashMap;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * Meilisearch settings data structure
 *
 * @see <a href="https://www.meilisearch.com/docs/reference/api/settings">API specification</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class Settings {

    protected HashMap<String, String[]> synonyms;
    protected String[] stopWords;
    protected String[] rankingRules;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    protected FilterableAttributesConfig[] filterableAttributes;

    protected String distinctAttribute;
    protected String[] searchableAttributes;
    protected String[] displayedAttributes;
    protected String[] sortableAttributes;
    protected TypoTolerance typoTolerance;
    protected Pagination pagination;
    protected Faceting faceting;
    protected WordPosition wordPosition;
    protected String[] dictionary;
    protected String proximityPrecision;
    protected Integer searchCutoffMs;
    protected String[] separatorTokens;
    protected String[] nonSeparatorTokens;
    protected HashMap<String, Embedder> embedders;
    protected LocalizedAttribute[] localizedAttributes;

    public Settings() {}

    /** Granular filterable attributes accessor. */
    @JsonProperty("filterableAttributes")
    public FilterableAttributesConfig[] getFilterableAttributesConfig() {
        return filterableAttributes;
    }

    @JsonProperty("filterableAttributes")
    public Settings setFilterableAttributesConfig(FilterableAttributesConfig[] configs) {
        this.filterableAttributes = configs;
        return this;
    }

    /** Legacy String[] view of filterable attributes. */
    @JsonIgnore
    public String[] getFilterableAttributes() {
        return FilterableAttributesLegacyAdapter.toLegacyNamesOrThrow(filterableAttributes);
    }

    @JsonIgnore
    public Settings setFilterableAttributes(String[] filterableAttributes) {
        this.filterableAttributes =
                FilterableAttributesLegacyAdapter.fromLegacyNames(filterableAttributes);
        return this;
    }
}

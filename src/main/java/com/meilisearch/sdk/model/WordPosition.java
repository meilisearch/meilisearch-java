package com.meilisearch.sdk.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WordPosition {
    protected Boolean enabled;

    public WordPosition() {}

    public WordPosition(Boolean enabled) {
        this.enabled = enabled;
    }
}

package com.example.paging.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * GitHub Search API response wrapper.
 * The API returns: { "total_count": N, "items": [ ...repos ] }
 */
public class RepoSearchResponse {

    @SerializedName("total_count")
    private int totalCount;

    @SerializedName("incomplete_results")
    private boolean incompleteResults;

    @SerializedName("items")
    private List<Repo> items;

    public int getTotalCount() { return totalCount; }
    public boolean isIncompleteResults() { return incompleteResults; }
    public List<Repo> getItems() { return items; }
}

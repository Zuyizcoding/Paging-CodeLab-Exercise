package com.example.paging.api;

import com.example.paging.model.RepoSearchResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * GitHub REST API v3 — Search Repositories endpoint.
 * Docs: https://developer.github.com/v3/search/#search-repositories
 */
public interface GithubService {

    /**
     * Search GitHub repositories sorted by stars descending.
     *
     * @param query       Search query string (name/description), e.g. "Android+in:name,description"
     * @param page        1‑based page index
     * @param itemsPerPage Number of items per page (max 100)
     */
    @GET("search/repositories?sort=stars")
    Call<RepoSearchResponse> searchRepos(
            @Query(value = "q", encoded = true) String query,
            @Query("page")     int    page,
            @Query("per_page") int    itemsPerPage
    );
}

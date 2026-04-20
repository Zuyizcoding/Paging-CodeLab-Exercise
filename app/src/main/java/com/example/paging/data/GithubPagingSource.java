package com.example.paging.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.paging.ListenableFuturePagingSource;
import androidx.paging.PagingState;

import com.example.paging.api.GithubService;
import com.example.paging.model.Repo;
import com.example.paging.model.RepoSearchResponse;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Response;

/**
 * Paging 3 — Java implementation using {@link ListenableFuturePagingSource}.
 *
 * <p>Key   : {@link Integer} — 1‑based page index (GitHub API is 1-indexed)
 * <p>Value : {@link Repo}    — one GitHub repository
 *
 * <p>We use Retrofit's synchronous {@code .execute()} inside a background thread
 * managed by a {@link ListenableFutureTask}, which is the canonical Java approach
 * documented at developer.android.com/topic/libraries/architecture/paging/v3-paged-data.
 */
public class GithubPagingSource extends ListenableFuturePagingSource<Integer, Repo> {

    // GitHub Search API is 1-based
    static final int GITHUB_STARTING_PAGE_INDEX = 1;

    // Qualifier appended to the search query
    private static final String IN_QUALIFIER = "+in:name,description";

    // Single-thread executor for blocking network calls
    private static final Executor networkExecutor = Executors.newSingleThreadExecutor();

    // Approximate page size used to compute nextKey offset
    static final int NETWORK_PAGE_SIZE = 30;

    private final GithubService service;
    private final String query;

    public GithubPagingSource(@NonNull GithubService service, @NonNull String query) {
        this.service = service;
        this.query   = query;
    }

    // ── loadFuture() — called by Paging library ──────────────────────────────

    @NonNull
    @Override
    public ListenableFuture<LoadResult<Integer, Repo>> loadFuture(
            @NonNull LoadParams<Integer> params) {

        // Determine which page to load (null key means first load)
        final int page = params.getKey() != null ? params.getKey() : GITHUB_STARTING_PAGE_INDEX;

        ListenableFutureTask<LoadResult<Integer, Repo>> futureTask =
                ListenableFutureTask.create(() -> {
                    String apiQuery = query + IN_QUALIFIER;
                    try {
                        Response<RepoSearchResponse> response =
                                service.searchRepos(apiQuery, page, params.getLoadSize())
                                       .execute();

                        if (response.isSuccessful() && response.body() != null) {
                            List<Repo> repos = response.body().getItems();
                            if (repos == null) repos = Collections.emptyList();

                            // prevKey: null on first page, otherwise page - 1
                            Integer prevKey = (page == GITHUB_STARTING_PAGE_INDEX) ? null : page - 1;

                            // nextKey: null when list is empty, else advance by loadSize / pageSize pages
                            // (initial load size = 3 * NETWORK_PAGE_SIZE, so first nextKey = 1+3 = 4
                            //  but subsequent loads use page+1 because loadSize == NETWORK_PAGE_SIZE)
                            Integer nextKey = repos.isEmpty() ? null
                                    : page + (params.getLoadSize() / NETWORK_PAGE_SIZE);

                            return new LoadResult.Page<>(
                                    repos,
                                    prevKey,
                                    nextKey);
                        } else {
                            // HTTP error (e.g. 403 rate-limit)
                            String errorBody = response.errorBody() != null
                                    ? response.errorBody().string() : "Unknown error";
                            return new LoadResult.Error<>(
                                    new IOException("HTTP " + response.code() + ": " + errorBody));
                        }

                    } catch (IOException e) {
                        return new LoadResult.Error<>(e);
                    } catch (Exception e) {
                        return new LoadResult.Error<>(e);
                    }
                });

        networkExecutor.execute(futureTask);
        return futureTask;
    }

    // ── getRefreshKey() ──────────────────────────────────────────────────────

    /**
     * For subsequent refreshes, return the key of the page closest to the
     * last visible item (anchorPosition) so the list restores its position.
     */
    @Nullable
    @Override
    public Integer getRefreshKey(@NonNull PagingState<Integer, Repo> state) {
        Integer anchorPosition = state.getAnchorPosition();
        if (anchorPosition == null) return null;

        LoadResult.Page<Integer, Repo> closestPage =
                state.closestPageToPosition(anchorPosition);
        if (closestPage == null) return null;

        Integer prevKey = closestPage.getPrevKey();
        if (prevKey != null) return prevKey + 1;

        Integer nextKey = closestPage.getNextKey();
        if (nextKey != null) return nextKey - 1;

        return null;
    }
}

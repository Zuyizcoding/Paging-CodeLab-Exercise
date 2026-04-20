package com.example.paging.data;

import androidx.lifecycle.LiveData;
import androidx.paging.Pager;
import androidx.paging.PagingConfig;
import androidx.paging.PagingData;
import androidx.paging.PagingLiveData;

import com.example.paging.api.GithubService;
import com.example.paging.model.Repo;

/**
 * Repository layer — single source of truth for paginated GitHub repository data.
 *
 * <p>Creates a {@link Pager} backed by {@link GithubPagingSource} and exposes
 * the result as {@link LiveData}{@code <}{@link PagingData}{@code <}{@link Repo}{@code >>}
 * so the ViewModel can cache it with {@code cachedIn()}.
 */
public class GithubRepository {

    // Number of items to request per page from the GitHub API
    static final int NETWORK_PAGE_SIZE = 30;

    private final GithubService service;

    public GithubRepository(GithubService service) {
        this.service = service;
    }

    /**
     * Returns a stream of {@link PagingData} for the given search query.
     *
     * <p>Each new call constructs a fresh {@link Pager} which produces a new
     * {@link GithubPagingSource} for every refresh / invalidation, mirroring
     * the pattern used in the official Kotlin codelab.
     *
     * @param query  search keyword to pass to the GitHub Search API
     * @return LiveData stream of PagingData pages
     */
    public LiveData<PagingData<Repo>> getSearchResultStream(String query) {
        Pager<Integer, Repo> pager = new Pager<>(
                new PagingConfig(
                        /* pageSize            */ NETWORK_PAGE_SIZE,
                        /* prefetchDistance    */ NETWORK_PAGE_SIZE,
                        /* enablePlaceholders  */ false
                ),
                () -> new GithubPagingSource(service, query)
        );

        // PagingLiveData.getLiveData() is the Java equivalent of the Kotlin
        // extension property  pager.liveData
        return PagingLiveData.getLiveData(pager);
    }
}

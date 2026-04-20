package com.example.paging.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import androidx.paging.PagingData;
import androidx.paging.PagingLiveData;

import com.example.paging.api.RetrofitClient;
import com.example.paging.data.GithubRepository;
import com.example.paging.model.Repo;

/**
 * ViewModel for {@link MainActivity}.
 *
 * <p>Requests data from the {@link GithubRepository} and caches the resulting
 * {@link LiveData} stream with {@link PagingLiveData#cachedIn} so that it
 * survives configuration changes without re-fetching.
 *
 * <p>In pure Kotlin you would write {@code liveData.cachedIn(viewModelScope)}.
 * From Java, the equivalent is:
 * <pre>{@code
 *   PagingLiveData.cachedIn(liveData, ViewModelKt.getViewModelScope(this));
 * }</pre>
 */
public class SearchRepositoriesViewModel extends ViewModel {

    private final GithubRepository repository;

    // Cache the current query → result mapping so we don't rebuild on every
    // Observer re-subscription (e.g., after rotating the screen).
    private String currentQuery = null;
    private LiveData<PagingData<Repo>> currentResult = null;

    public SearchRepositoriesViewModel() {
        repository = new GithubRepository(
                RetrofitClient.getInstance().getGithubService()
        );
    }

    /**
     * Search GitHub repositories for the given {@code queryString}.
     *
     * <p>If the same query is issued twice in a row, the cached LiveData is returned
     * so the UI doesn't flicker / lose scroll position.
     *
     * @param queryString keyword to search (e.g. "Android")
     * @return LiveData emitting pages of {@link Repo} items
     */
    public LiveData<PagingData<Repo>> searchRepos(String queryString) {
        if (queryString.equals(currentQuery) && currentResult != null) {
            return currentResult;
        }
        currentQuery = queryString;

        LiveData<PagingData<Repo>> newResult =
                PagingLiveData.cachedIn(
                        repository.getSearchResultStream(queryString),
                        // ViewModelKt.getViewModelScope(this) returns the CoroutineScope
                        // that Paging uses for caching; it is cancelled when the ViewModel
                        // is cleared, preventing memory leaks.
                        androidx.lifecycle.ViewModelKt.getViewModelScope(this)
                );

        currentResult = newResult;
        return currentResult;
    }
}

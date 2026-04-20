package com.example.paging.ui;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.LoadState;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.paging.databinding.ActivityMainBinding;

/**
 * Main (and only) screen of the app.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Builds the search UI and wires the search action to the ViewModel.
 *   <li>Observes {@code LiveData<PagingData<Repo>>} and forwards it to
 *       {@link ReposAdapter#submitData}.
 *   <li>Listens to {@link ReposAdapter#addLoadStateListener} to show / hide
 *       the progress bar, empty state, and retry button.
 * </ul>
 */
public class MainActivity extends AppCompatActivity {

    private static final String DEFAULT_QUERY = "Android";

    private ActivityMainBinding binding;
    private SearchRepositoriesViewModel viewModel;
    private ReposAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        // ── ViewModel ─────────────────────────────────────────────────────────
        viewModel = new ViewModelProvider(this).get(SearchRepositoriesViewModel.class);

        // ── Adapter setup ─────────────────────────────────────────────────────
        adapter = new ReposAdapter();

        // Footer shows a spinner while the next page loads, or a retry button on error
        ReposLoadStateAdapter footerAdapter =
                new ReposLoadStateAdapter(v -> adapter.retry());

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter.withLoadStateFooter(footerAdapter));
        binding.recyclerView.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        // ── Load-state listener — drive UI visibility ─────────────────────────
        adapter.addLoadStateListener(loadStates -> {
            // Determine states
            LoadState refreshState = loadStates.getRefresh();
            boolean isLoading = refreshState instanceof LoadState.Loading;
            boolean isError   = refreshState instanceof LoadState.Error;
            boolean isEmpty   = !isLoading && adapter.getItemCount() == 0;

            // Full-screen progress bar (only on initial load while list is empty)
            binding.progressBar.setVisibility(
                    isLoading && adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);

            // RecyclerView visible only when there are items
            binding.recyclerView.setVisibility(
                    adapter.getItemCount() > 0 ? View.VISIBLE : View.GONE);

            // Empty / error state panel
            binding.emptyState.setVisibility(
                    (!isLoading && adapter.getItemCount() == 0) ? View.VISIBLE : View.GONE);

            if (isError) {
                LoadState.Error errorState = (LoadState.Error) refreshState;
                binding.emptyText.setText(
                        getString(com.example.paging.R.string.network_error)
                                + "\n\n" + errorState.getError().getLocalizedMessage());
                binding.retryButton.setVisibility(View.VISIBLE);
            } else if (isEmpty) {
                binding.emptyText.setText(getString(com.example.paging.R.string.empty_state));
                binding.retryButton.setVisibility(View.GONE);
            }

            // Return is needed because Kotlin lambda returns Unit; Java uses void,
            // so the compiler expects nothing — this is fine.
            return kotlin.Unit.INSTANCE;
        });

        // Retry button triggers a fresh load from PagingSource
        binding.retryButton.setOnClickListener(v -> adapter.retry());

        // ── Search input handling ──────────────────────────────────────────────
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
        binding.searchEditText.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN
                    && keyCode == KeyEvent.KEYCODE_ENTER) {
                performSearch();
                return true;
            }
            return false;
        });
        binding.searchButton.setOnClickListener(v -> performSearch());

        // ── Load the default search on startup ────────────────────────────────
        binding.searchEditText.setText(DEFAULT_QUERY);
        loadQuery(DEFAULT_QUERY);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Read the search field, hide the keyboard, and issue a new search. */
    private void performSearch() {
        String query = binding.searchEditText.getText() != null
                ? binding.searchEditText.getText().toString().trim()
                : "";
        if (query.isEmpty()) query = DEFAULT_QUERY;

        hideKeyboard();
        loadQuery(query);
    }

    /**
     * Observe the ViewModel's paginated stream for {@code query} and submit
     * each new {@link androidx.paging.PagingData} to the adapter.
     */
    private void loadQuery(String query) {
        // Remove previous observer if query changes (observer is per-LiveData)
        viewModel.searchRepos(query).observe(this, pagingData ->
                adapter.submitData(getLifecycle(), pagingData));

        // Scroll back to top when a new search starts
        adapter.registerAdapterDataObserver(new androidx.recyclerview.widget.RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                if (positionStart == 0) {
                    binding.recyclerView.scrollToPosition(0);
                }
            }
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}

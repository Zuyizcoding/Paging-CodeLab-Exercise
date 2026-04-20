package com.example.paging.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.paging.LoadState;
import androidx.paging.LoadStateAdapter;

import com.example.paging.databinding.LoadStateItemBinding;

/**
 * LoadStateAdapter shown at the bottom of the list to display loading / retry / error states.
 *
 * <p>Paging 3 automatically calls this adapter when the next page is being fetched
 * or when a load error occurs. The user can tap "Retry" to re-trigger the failed load.
 */
public class ReposLoadStateAdapter extends LoadStateAdapter<ReposLoadStateAdapter.LoadStateViewHolder> {

    private final View.OnClickListener retryCallback;

    public ReposLoadStateAdapter(View.OnClickListener retryCallback) {
        this.retryCallback = retryCallback;
    }

    // ── LoadStateAdapter overrides ────────────────────────────────────────────

    @NonNull
    @Override
    public LoadStateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, @NonNull LoadState loadState) {
        LoadStateItemBinding binding = LoadStateItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LoadStateViewHolder(binding, retryCallback);
    }

    @Override
    public void onBindViewHolder(@NonNull LoadStateViewHolder holder, @NonNull LoadState loadState) {
        holder.bind(loadState);
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    static class LoadStateViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {

        private final LoadStateItemBinding binding;

        LoadStateViewHolder(@NonNull LoadStateItemBinding binding,
                            @NonNull View.OnClickListener retryCallback) {
            super(binding.getRoot());
            this.binding = binding;
            binding.retryButton.setOnClickListener(retryCallback);
        }

        void bind(LoadState loadState) {
            // Show progress bar while loading
            binding.progressBar.setVisibility(
                    loadState instanceof LoadState.Loading ? View.VISIBLE : View.GONE);

            // Show retry button and error message on error
            boolean isError = loadState instanceof LoadState.Error;
            binding.retryButton.setVisibility(isError ? View.VISIBLE : View.GONE);
            binding.errorMsg.setVisibility(isError ? View.VISIBLE : View.GONE);

            if (isError) {
                LoadState.Error errorState = (LoadState.Error) loadState;
                binding.errorMsg.setText(errorState.getError().getLocalizedMessage());
            }
        }
    }
}

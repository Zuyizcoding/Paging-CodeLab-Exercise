package com.example.paging.ui;

import android.content.Intent;
import android.net.Uri;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.paging.R;
import com.example.paging.databinding.RepoViewItemBinding;
import com.example.paging.model.Repo;

/**
 * ViewHolder for a single {@link Repo} row.
 *
 * <p>Uses View Binding to avoid findViewById calls and potential NPEs.
 */
public class RepoViewHolder extends RecyclerView.ViewHolder {

    private final RepoViewItemBinding binding;

    public RepoViewHolder(@NonNull RepoViewItemBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    /** Bind a {@link Repo} object to this row's views. */
    public void bind(@NonNull Repo repo) {
        // ── Name ──────────────────────────────────────────────────────────────
        binding.repoName.setText(repo.getFullName());

        // ── Description ───────────────────────────────────────────────────────
        if (repo.getDescription() != null && !repo.getDescription().isEmpty()) {
            binding.repoDescription.setVisibility(View.VISIBLE);
            binding.repoDescription.setText(repo.getDescription());
        } else {
            binding.repoDescription.setVisibility(View.GONE);
        }

        // ── Stars ─────────────────────────────────────────────────────────────
        binding.repoStars.setText(
                binding.getRoot().getContext().getString(
                        R.string.stars, formatCount(repo.getStargazersCount())));

        // ── Forks ─────────────────────────────────────────────────────────────
        binding.repoForks.setText(
                binding.getRoot().getContext().getString(
                        R.string.forks, formatCount(repo.getForksCount())));

        // ── Language ──────────────────────────────────────────────────────────
        if (repo.getLanguage() != null && !repo.getLanguage().isEmpty()) {
            binding.repoLanguage.setVisibility(View.VISIBLE);
            binding.repoLanguage.setText(repo.getLanguage());
        } else {
            binding.repoLanguage.setVisibility(View.GONE);
        }

        // ── Click → open in browser ───────────────────────────────────────────
        binding.getRoot().setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(repo.getHtmlUrl()));
            v.getContext().startActivity(intent);
        });
    }

    /** Format large numbers like 1234 → "1.2k", 12345678 → "12.3m". */
    private static String formatCount(int count) {
        if (count >= 1_000_000) {
            return String.format("%.1fm", count / 1_000_000.0);
        } else if (count >= 1_000) {
            return String.format("%.1fk", count / 1_000.0);
        } else {
            return String.valueOf(count);
        }
    }
}

package com.example.paging.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.paging.PagingDataAdapter;
import androidx.recyclerview.widget.DiffUtil;

import com.example.paging.databinding.RepoViewItemBinding;
import com.example.paging.model.Repo;

/**
 * {@link PagingDataAdapter} for displaying paginated {@link Repo} items in a RecyclerView.
 *
 * <p>PagingDataAdapter handles the DiffUtil comparisons on a background thread
 * and calls {@code notifyItem*} accordingly — no boilerplate needed.
 */
public class ReposAdapter extends PagingDataAdapter<Repo, RepoViewHolder> {

    // ── DiffUtil.ItemCallback ─────────────────────────────────────────────────

    /**
     * Callback that tells Paging 3 how to compare two Repo objects.
     * <ul>
     *   <li>{@code areItemsTheSame}    — checks whether two objects represent the same entity
     *   <li>{@code areContentsTheSame} — checks whether the visual content has changed
     * </ul>
     */
    static final DiffUtil.ItemCallback<Repo> REPO_COMPARATOR =
            new DiffUtil.ItemCallback<Repo>() {

                /** Two repos are the "same item" when they share the same GitHub id. */
                @Override
                public boolean areItemsTheSame(@NonNull Repo oldItem, @NonNull Repo newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                /**
                 * Contents are the same when every field is equal.
                 * We rely on {@link Repo#equals} which was overridden to compare all fields.
                 */
                @Override
                public boolean areContentsTheSame(@NonNull Repo oldItem, @NonNull Repo newItem) {
                    return oldItem.equals(newItem);
                }
            };

    // ── Constructor ───────────────────────────────────────────────────────────

    public ReposAdapter() {
        super(REPO_COMPARATOR);
    }

    // ── RecyclerView.Adapter methods ──────────────────────────────────────────

    @NonNull
    @Override
    public RepoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RepoViewItemBinding binding = RepoViewItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RepoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RepoViewHolder holder, int position) {
        // getItem() may return null if Paging hasn't loaded this position yet;
        // the adapter will show a placeholder until the real data arrives.
        Repo repo = getItem(position);
        if (repo != null) {
            holder.bind(repo);
        }
    }
}

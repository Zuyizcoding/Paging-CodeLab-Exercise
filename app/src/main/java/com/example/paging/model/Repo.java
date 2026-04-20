package com.example.paging.model;

import com.google.gson.annotations.SerializedName;

import java.util.Objects;

/**
 * Data class representing a GitHub Repository item returned by the Search API.
 */
public class Repo {

    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("description")
    private String description;

    @SerializedName("html_url")
    private String htmlUrl;

    @SerializedName("stargazers_count")
    private int stargazersCount;

    @SerializedName("forks_count")
    private int forksCount;

    @SerializedName("language")
    private String language;

    // ── Getters ──────────────────────────────────────────────────────────────

    public long getId() { return id; }
    public String getName() { return name; }
    public String getFullName() { return fullName; }
    public String getDescription() { return description; }
    public String getHtmlUrl() { return htmlUrl; }
    public int getStargazersCount() { return stargazersCount; }
    public int getForksCount() { return forksCount; }
    public String getLanguage() { return language; }

    // ── equals / hashCode (required for DiffUtil) ─────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Repo repo = (Repo) o;
        return id == repo.id
                && stargazersCount == repo.stargazersCount
                && forksCount == repo.forksCount
                && Objects.equals(name, repo.name)
                && Objects.equals(fullName, repo.fullName)
                && Objects.equals(description, repo.description)
                && Objects.equals(htmlUrl, repo.htmlUrl)
                && Objects.equals(language, repo.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, fullName, description, htmlUrl,
                stargazersCount, forksCount, language);
    }

    @Override
    public String toString() {
        return "Repo{id=" + id + ", name='" + name + "', stars=" + stargazersCount + "}";
    }
}

package com.example.githubaccessreport;

import java.util.Map;

public class RepoAccess {
    private String repoName;
    private Map<String, Boolean> permissions;

    // Constructor
    public RepoAccess(String repoName, Map<String, Boolean> permissions) {
        this.repoName = repoName;
        this.permissions = permissions;
    }

    // Getters
    public String getRepoName() {
        return repoName;
    }

    public Map<String, Boolean> getPermissions() {
        return permissions;
    }
}
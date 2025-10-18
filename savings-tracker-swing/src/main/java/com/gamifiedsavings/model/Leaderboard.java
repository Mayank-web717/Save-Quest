package com.gamifiedsavings.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Leaderboard {
    private List<LeaderboardEntry> entries;
    private LeaderboardType type;

    public Leaderboard(LeaderboardType type) {
        this.type = type;
        this.entries = new ArrayList<>();
    }

    public enum LeaderboardType {
        TOTAL_SAVINGS("Total Savings"),
        COMPLETED_GOALS("Completed Goals"),
        ACHIEVEMENTS("Achievements"),
        LEVEL("Level");

        private final String displayName;

        LeaderboardType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public static class LeaderboardEntry implements Comparable<LeaderboardEntry> {
        private String userId;
        private String displayName;
        private String avatarPath;
        private double value;
        private int rank;

        public LeaderboardEntry(String userId, String displayName, String avatarPath, double value) {
            this.userId = userId;
            this.displayName = displayName;
            this.avatarPath = avatarPath;
            this.value = value;
        }

        // Getters and Setters
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }

        public String getAvatarPath() { return avatarPath; }
        public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

        public double getValue() { return value; }
        public void setValue(double value) { this.value = value; }

        public int getRank() { return rank; }
        public void setRank(int rank) { this.rank = rank; }

        @Override
        public int compareTo(LeaderboardEntry other) {
            return Double.compare(other.value, this.value); // Sort in descending order
        }
    }

    // Add an entry to the leaderboard
    public void addEntry(String userId, String displayName, String avatarPath, double value) {
        entries.add(new LeaderboardEntry(userId, displayName, avatarPath, value));
        updateRankings();
    }

    // Update rankings for all entries
    private void updateRankings() {
        Collections.sort(entries);
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }
    }

    // Get top N entries
    public List<LeaderboardEntry> getTopEntries(int count) {
        updateRankings();
        return entries.subList(0, Math.min(count, entries.size()));
    }

    // Get rank for a specific user
    public int getUserRank(String userId) {
        for (LeaderboardEntry entry : entries) {
            if (entry.getUserId().equals(userId)) {
                return entry.getRank();
            }
        }
        return -1; // User not found
    }

    // Get all entries
    public List<LeaderboardEntry> getAllEntries() {
        updateRankings();
        return Collections.unmodifiableList(entries);
    }

    // Get leaderboard type
    public LeaderboardType getType() {
        return type;
    }

    // Clear all entries
    public void clearEntries() {
        entries.clear();
    }
}
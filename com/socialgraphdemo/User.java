package com.socialgraphdemo;

import java.util.Objects;

/**
 * Represents a user (node) in the social network graph.
 * 
 * Each user has a unique identifier, a username for display,
 * and an optional bio field for profile information.
 * 
 * In the graph representation:
 * - Users are VERTICES (nodes)
 * - Friendships are EDGES (connections between nodes)
 * 
 * @author University Student
 * @version 1.0
 */
public class User {
    
    /** Unique identifier for this user (auto-incremented) */
    private final int userId;
    
    /** Display name for this user */
    private final String username;
    
    /** Optional biography/description */
    private String bio;
    
    /**
     * Creates a new user with a unique ID and username.
     * 
     * @param userId   Unique identifier for this user
     * @param username Display name (e.g., "john_doe")
     */
    public User(int userId, String username) {
        this.userId = userId;
        this.username = username;
        this.bio = "";
    }
    
    /**
     * Creates a new user with ID, username, and bio.
     * 
     * @param userId   Unique identifier for this user
     * @param username Display name
     * @param bio      Profile biography
     */
    public User(int userId, String username, String bio) {
        this.userId = userId;
        this.username = username;
        this.bio = bio;
    }
    
    // ========== Getters and Setters ==========
    
    /**
     * @return The unique user ID
     */
    public int getUserId() { return userId; }
    
    /**
     * @return The username string
     */
    public String getUsername() { return username; }
    
    /**
     * @return The user's biography
     */
    public String getBio() { return bio; }
    
    /**
     * Sets the user's biography.
     * @param bio New biography text
     */
    public void setBio(String bio) { this.bio = bio; }
    
    // ========== Equality and Hashing ==========
    
    /**
     * Users are equal if they have the same userId.
     * This ensures a user can only appear once in the graph.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User other = (User) obj;
        return userId == other.userId;
    }
    
    /**
     * Hash code based on userId for use in HashMap/HashSet.
     */
    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
    
    /**
     * Returns string representation: "User[id=1, username=john]"
     */
    @Override
    public String toString() {
        return String.format("User[id=%d, username=%s]", userId, username);
    }
    
    /**
     * Returns just the username for display in UI components.
     */
    public String getDisplayName() {
        return username;
    }
}

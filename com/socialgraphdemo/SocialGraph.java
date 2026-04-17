package com.socialgraphdemo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ============================================================================
 * SOCIAL GRAPH DATA STRUCTURE
 * ============================================================================
 * 
 * This class implements a graph data structure specifically designed for
 * a social network simulation. It uses an ADJACENCY LIST representation
 * with two separate maps:
 * 
 * 1. FRIENDSHIPS (accepted friendships):
 *    - Key: User (the person)
 *    - Value: List of User (their friends)
 *    - These are UNDIRECTED edges (A is friends with B means B is friends with A)
 *    - When A accepts B's request, we add A to B's list AND B to A's list
 * 
 * 2. PENDING REQUESTS (friend requests):
 *    - Key: User (the person who RECEIVED the request)
 *    - Value: List of User (people who want to be friends)
 *    - These are DIRECTED edges (A wants to be friends with B)
 *    - Only the recipient sees the request; the sender doesn't
 * 
 * ADJACENCY LIST vs ADJACENCY MATRIX:
 * - Adjacency List: O(V + E) space, O(1) average for neighbor lookup
 * - Adjacency Matrix: O(V²) space, O(1) for edge existence check
 * 
 * For a sparse social network (most users have few friends), adjacency list
 * is much more space-efficient than a matrix.
 * 
 * ============================================================================
 * SOCIAL NETWORK GRAPH MODEL:
 * ============================================================================
 * 
 * Vertices (V): Users in the network
 * Edges (E): Friend relationships
 * 
 * FRIENDSHIP EDGE (undirected):
 *   A ─── B  means A is friends with B AND B is friends with A
 *   This is stored as: friendships.get(A) contains B
 *                      friendships.get(B) contains A
 * 
 * FRIEND REQUEST EDGE (directed):
 *   A ──→ B  means A has sent a friend request to B
 *   This is stored as: pendingRequests.get(B) contains A
 *   B has NOT yet accepted, so B does NOT contain A
 * 
 * ============================================================================
 * 
 * @author University Student
 * @version 1.0
 */
public class SocialGraph {
    
    /**
     * Adjacency list for ACCEPTED friendships (undirected edges).
     * Key: User A → Value: List of Users who are A's friends
     * If A and B are friends, B is in friendships.get(A) AND A is in friendships.get(B)
     */
    private final Map<User, List<User>> friendships;
    
    /**
     * Adjacency list for PENDING friend requests (directed edges).
     * Key: User B (recipient) → Value: List of Users who sent requests TO B
     * 
     * These are one-way directed edges:
     * If A sent request to B, then pendingRequests.get(B) contains A
     * But pendingRequests.get(A) does NOT contain B (until B accepts)
     */
    private final Map<User, List<User>> pendingRequests;
    
    /** Counter for auto-generating unique user IDs */
    private int nextUserId;
    
    /** List of all users in the network */
    private final List<User> allUsers;
    
    /**
     * Creates a new empty social graph.
     */
    public SocialGraph() {
        this.friendships = new HashMap<>();
        this.pendingRequests = new HashMap<>();
        this.allUsers = new ArrayList<>();
        this.nextUserId = 1;
    }
    
    // =========================================================================
    // USER MANAGEMENT (Vertex Operations)
    // =========================================================================
    
    /**
     * Adds a new user to the social network.
     * This adds a new VERTEX to the graph.
     * 
     * @param username The display name for the new user
     * @param bio      Optional biography (can be empty string)
     * @return The newly created User object
     */
    public User addUser(String username, String bio) {
        User newUser = new User(nextUserId++, username, bio);
        allUsers.add(newUser);
        
        // Initialize empty adjacency lists for this user
        // (user has no friends or pending requests yet)
        friendships.putIfAbsent(newUser, new ArrayList<>());
        pendingRequests.putIfAbsent(newUser, new ArrayList<>());
        
        return newUser;
    }
    
    /**
     * Adds a new user with just a username (empty bio).
     * Convenience method for simple user creation.
     * 
     * @param username The display name
     * @return The newly created User
     */
    public User addUser(String username) {
        return addUser(username, "");
    }
    
    /**
     * Removes a user from the network.
     * This removes the VERTEX and all associated EDGES.
     * 
     * Operations:
     * 1. Remove from allUsers list
     * 2. Remove from everyone's friends list
     * 3. Remove from everyone's pending requests list
     * 4. Remove their pending requests to others
     * 
     * @param user The user to remove
     * @return true if user was found and removed
     */
    public boolean removeUser(User user) {
        if (!allUsers.contains(user)) {
            return false;
        }
        
        // Remove from allUsers
        allUsers.remove(user);
        
        // Remove from everyone's friendships list
        for (List<User> friends : friendships.values()) {
            friends.remove(user);
        }
        
        // Remove from everyone's pending requests (as sender)
        for (List<User> requests : pendingRequests.values()) {
            requests.remove(user);
        }
        
        // Remove user's entries from both maps
        friendships.remove(user);
        pendingRequests.remove(user);
        
        return true;
    }
    
    /**
     * Gets a user by their unique ID.
     * 
     * @param userId The user ID to search for
     * @return The User object, or null if not found
     */
    public User getUserById(int userId) {
        for (User user : allUsers) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }
    
    /**
     * Gets a user by their username.
     * 
     * @param username The username to search for
     * @return The User object, or null if not found
     */
    public User getUserByUsername(String username) {
        for (User user : allUsers) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
    
    /**
     * @return All users in the network (the vertex set V)
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(allUsers);
    }
    
    /**
     * @return Total number of users (|V| - cardinality of vertex set)
     */
    public int getUserCount() {
        return allUsers.size();
    }
    
    // =========================================================================
    // FRIEND REQUEST OPERATIONS (Directed Edges)
    // =========================================================================
    
    /**
     * Sends a friend request from one user to another.
     * This creates a DIRECTED EDGE in the pendingRequests map.
     * 
     * GRAPH REPRESENTATION:
     * If A sends request to B, we add: pendingRequests.get(B).add(A)
     * This represents: A ──→ B (directed edge)
     * 
     * @param sender    The user sending the request
     * @param recipient The user receiving the request
     * @return true if request was sent successfully
     */
    public boolean sendFriendRequest(User sender, User recipient) {
        // Validation: can't send to yourself
        if (sender.equals(recipient)) {
            return false;
        }
        
        // Validation: users must exist
        if (!allUsers.contains(sender) || !allUsers.contains(recipient)) {
            return false;
        }
        
        // Validation: must not already be friends
        if (areFriends(sender, recipient)) {
            return false;
        }
        
        // Validation: must not already have a pending request
        if (hasPendingRequest(recipient, sender)) {
            return false;
        }
        
        // Add sender to recipient's pending requests list
        // This creates the directed edge: sender → recipient
        pendingRequests.get(recipient).add(sender);
        
        return true;
    }
    
    /**
     * Checks if there's a pending friend request from sender to recipient.
     * 
     * @param recipient The user who received the request
     * @param sender    The user who sent the request
     * @return true if request exists
     */
    public boolean hasPendingRequest(User recipient, User sender) {
        List<User> requests = pendingRequests.get(recipient);
        return requests != null && requests.contains(sender);
    }
    
    /**
     * Gets all pending friend requests FOR a user (requests they received).
     * 
     * @param user The recipient to check
     * @return List of users who want to be friends with user
     */
    public List<User> getPendingRequests(User user) {
        List<User> requests = pendingRequests.get(user);
        return requests != null ? new ArrayList<>(requests) : new ArrayList<>();
    }
    
    // =========================================================================
    // FRIENDSHIP OPERATIONS (Undirected Edges)
    // =========================================================================
    
    /**
     * Accepts a pending friend request.
     * This converts the DIRECTED edge to an UNDIRECTED friendship edge.
     * 
     * GRAPH REPRESENTATION:
     * Before: sender ──→ recipient (directed, one-way request)
     * After:  sender ─── recipient (undirected, mutual friendship)
     * 
     * We add BOTH directions:
     * friendships.get(sender).add(recipient)
     * friendships.get(recipient).add(sender)
     * 
     * @param recipient The user who accepts the request (they received it)
     * @param sender    The user who sent the request
     * @return true if request was found and accepted
     */
    public boolean acceptFriendRequest(User recipient, User sender) {
        // Must have a pending request to accept
        if (!hasPendingRequest(recipient, sender)) {
            return false;
        }
        
        // Remove from pending requests
        pendingRequests.get(recipient).remove(sender);
        
        // Add BOTH directions for undirected friendship
        friendships.get(sender).add(recipient);
        friendships.get(recipient).add(sender);
        
        return true;
    }
    
    /**
     * Declines a pending friend request.
     * Simply removes the directed edge without creating a friendship.
     * 
     * @param recipient The user who received the request
     * @param sender    The user who sent the request
     * @return true if request was found and declined
     */
    public boolean declineFriendRequest(User recipient, User sender) {
        if (!hasPendingRequest(recipient, sender)) {
            return false;
        }
        
        // Just remove from pending, no friendship created
        pendingRequests.get(recipient).remove(sender);
        return true;
    }
    
    /**
     * Removes a friendship between two users.
     * Removes the UNDIRECTED edge from both directions.
     * 
     * @param user1 First user
     * @param user2 Second user
     * @return true if friendship existed and was removed
     */
    public boolean removeFriendship(User user1, User user2) {
        boolean removed1 = friendships.get(user1).remove(user2);
        boolean removed2 = friendships.get(user2).remove(user1);
        return removed1 || removed2;
    }
    
    /**
     * Checks if two users are friends (undirected edge exists both ways).
     * 
     * @param user1 First user
     * @param user2 Second user
     * @return true if they are mutual friends
     */
    public boolean areFriends(User user1, User user2) {
        List<User> friends1 = friendships.get(user1);
        List<User> friends2 = friendships.get(user2);
        
        if (friends1 == null || friends2 == null) {
            return false;
        }
        
        // Must be in both adjacency lists (undirected = both directions)
        return friends1.contains(user2) && friends2.contains(user1);
    }
    
    /**
     * Gets all friends (direct connections) of a user.
     * 
     * @param user The user to query
     * @return List of user's friends
     */
    public List<User> getFriends(User user) {
        List<User> friends = friendships.get(user);
        return friends != null ? new ArrayList<>(friends) : new ArrayList<>();
    }
    
    // =========================================================================
    // GETTERS FOR VISUALIZATION
    // =========================================================================
    
    /**
     * Gets the friendships adjacency map for visualization.
     * Returns a defensive copy to prevent external modification.
     * 
     * @return Map of user to their accepted friends
     */
    public Map<User, List<User>> getFriendshipsMap() {
        // Return a deep copy with new lists but same user references
        Map<User, List<User>> copy = new HashMap<>();
        for (Map.Entry<User, List<User>> entry : friendships.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }
    
    /**
     * Gets the pending requests adjacency map for visualization.
     * 
     * @return Map of user to their pending request senders
     */
    public Map<User, List<User>> getPendingRequestsMap() {
        Map<User, List<User>> copy = new HashMap<>();
        for (Map.Entry<User, List<User>> entry : pendingRequests.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }
    
    /**
     * @return Total number of friendship edges (each friendship counted once)
     */
    public int getFriendshipCount() {
        int total = 0;
        for (List<User> friends : friendships.values()) {
            total += friends.size();
        }
        return total / 2; // Divide by 2 because each friendship is stored twice
    }
    
    /**
     * @return Total number of pending request edges (directed)
     */
    public int getPendingRequestCount() {
        int total = 0;
        for (List<User> requests : pendingRequests.values()) {
            total += requests.size();
        }
        return total;
    }
    
    /**
     * Returns a string representation of the graph.
     * Shows all users, their friends, and pending requests.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║              SOCIAL GRAPH STATE                           ║\n");
        sb.append("╠══════════════════════════════════════════════════════════╣\n");
        sb.append(String.format("║ Users: %d | Friendships: %d | Pending Requests: %d       ║\n",
                getUserCount(), getFriendshipCount(), getPendingRequestCount()));
        sb.append("╚══════════════════════════════════════════════════════════╝\n\n");
        
        for (User user : allUsers) {
            sb.append(String.format("[%d] %s\n", user.getUserId(), user.getUsername()));
            
            List<User> friends = friendships.get(user);
            if (friends != null && !friends.isEmpty()) {
                String friendNames = friends.stream()
                    .map(u -> u.getUsername())
                    .collect(Collectors.joining(", "));
                sb.append("    Friends: " + friendNames + "\n");
            } else {
                sb.append("    Friends: (none)\n");
            }
            
            List<User> requests = pendingRequests.get(user);
            if (requests != null && !requests.isEmpty()) {
                String requestNames = requests.stream()
                    .map(u -> u.getUsername())
                    .collect(Collectors.joining(", "));
                sb.append("    Pending from: " + requestNames + "\n");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}

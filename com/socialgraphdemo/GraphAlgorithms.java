package com.socialgraphdemo;

import java.util.*;

/**
 * ============================================================================
 * GRAPH ALGORITHMS FOR THE SOCIAL NETWORK
 * ============================================================================
 * 
 * This class implements classic graph traversal and analysis algorithms
 * adapted for the social network context:
 * 
 * 1. BFS (Breadth-First Search):
 *    - Finds all users at distance N from a starting user
 *    - Use case: "Friend of friend" suggestions at each degree
 * 
 * 2. SHORTEST PATH (BFS-based):
 *    - Finds minimum number of hops between two users
 *    - Use case: "Degrees of separation" / LinkedIn connection path
 * 
 * 3. DEGREE CENTRALITY:
 *    - Measures how connected each user is
 *    - Use case: Finding the most "popular" users
 * 
 * ============================================================================
 * TIME COMPLEXITY NOTES:
 * ============================================================================
 * 
 * For a graph with V vertices and E edges:
 * - BFS: O(V + E) time, O(V) space
 * - Shortest Path: O(V + E) time, O(V) space  
 * - Degree Centrality: O(V + E) time, O(V) space
 * 
 * Using adjacency list, iterating over neighbors is O(degree(v)) for each v,
 * and the sum of all degrees = 2E (handshake lemma for undirected graphs).
 * So total neighbor iteration across all vertices is O(E).
 * 
 * ============================================================================
 * 
 * @author University Student
 * @version 1.0
 */
public class GraphAlgorithms {
    
    /** Reference to the social graph */
    private final SocialGraph graph;
    
    /**
     * Creates an algorithms instance operating on the given graph.
     * 
     * @param graph The social graph to analyze
     */
    public GraphAlgorithms(SocialGraph graph) {
        this.graph = graph;
    }
    
    // =========================================================================
    // BREADTH-FIRST SEARCH (BFS)
    // =========================================================================
    
    /**
     * Performs Breadth-First Search starting from a user.
     * 
     * BFS EXPLORATION ORDER:
     * - Layer 0: The starting user (distance 0 from themselves)
     * - Layer 1: All direct friends (distance 1)
     * - Layer 2: Friends of friends (distance 2)
     * - Layer 3: And so on...
     * 
     * ALGORITHM:
     * 1. Start with the source in a queue
     * 2. Dequeue a user, enqueue all their unvisited friends
     * 3. Repeat until queue is empty
     * 
     * SOCIAL NETWORK USE CASES:
     * - "People you may know" suggestions (users at distance 2)
     * - Finding all users within N degrees of separation
     * - Level-order traversal for display purposes
     * 
     * @param startUser The user to start BFS from
     * @return List of users in BFS order (discovery order)
     */
    public List<User> bfs(User startUser) {
        List<User> result = new ArrayList<>();
        Queue<User> queue = new LinkedList<>();
        Set<User> visited = new HashSet<>();
        
        // Initialize with starting user
        queue.offer(startUser);
        visited.add(startUser);
        
        while (!queue.isEmpty()) {
            User current = queue.poll();
            result.add(current);
            
            // Explore all neighbors (friends) of current user
            for (User friend : graph.getFriends(current)) {
                if (!visited.contains(friend)) {
                    visited.add(friend);
                    queue.offer(friend);
                }
            }
        }
        
        return result;
    }
    
    /**
     * Performs BFS and returns users grouped by their distance from start.
     * 
     * @param startUser The starting user
     * @return Map of distance (0, 1, 2, ...) → List of users at that distance
     */
    public Map<Integer, List<User>> bfsByDistance(User startUser) {
        Map<Integer, List<User>> distanceMap = new HashMap<>();
        Queue<User> queue = new LinkedList<>();
        Map<User, Integer> distances = new HashMap<>();
        
        queue.offer(startUser);
        distances.put(startUser, 0);
        
        while (!queue.isEmpty()) {
            User current = queue.poll();
            int currentDist = distances.get(current);
            
            // Add to distance group
            distanceMap.computeIfAbsent(currentDist, k -> new ArrayList<>()).add(current);
            
            // Explore neighbors
            for (User friend : graph.getFriends(current)) {
                if (!distances.containsKey(friend)) {
                    distances.put(friend, currentDist + 1);
                    queue.offer(friend);
                }
            }
        }
        
        return distanceMap;
    }
    
    /**
     * Gets "friend of friend" suggestions using BFS.
     * 
     * Finds users at distance exactly 2 from the starting user,
     * excluding users who are already friends or the user themselves.
     * These are potential "people you may know" suggestions.
     * 
     * @param startUser The user to get suggestions for
     * @return List of suggested users with their mutual friend count
     */
    public List<FriendSuggestion> getFriendSuggestions(User startUser) {
        // BFS to find all users at distance 2
        Map<Integer, List<User>> distanceMap = bfsByDistance(startUser);
        List<User> distance2Users = distanceMap.getOrDefault(2, new ArrayList<>());
        
        // Count mutual friends for each suggestion
        List<FriendSuggestion> suggestions = new ArrayList<>();
        Set<User> alreadyFriends = new HashSet<>(graph.getFriends(startUser));
        alreadyFriends.add(startUser); // Can't suggest yourself
        
        for (User candidate : distance2Users) {
            if (alreadyFriends.contains(candidate)) {
                continue; // Skip already friends
            }
            
            // Count mutual friends (friends who are also friends with candidate)
            int mutualCount = 0;
            for (User friend : graph.getFriends(startUser)) {
                if (graph.areFriends(friend, candidate)) {
                    mutualCount++;
                }
            }
            
            suggestions.add(new FriendSuggestion(candidate, mutualCount));
        }
        
        // Sort by mutual friend count (most mutual friends first)
        suggestions.sort((a, b) -> Integer.compare(b.mutualFriends, a.mutualFriends));
        
        return suggestions;
    }
    
    /**
     * Holds a friend suggestion with the count of mutual friends.
     */
    public static class FriendSuggestion {
        public final User user;
        public final int mutualFriends;
        
        public FriendSuggestion(User user, int mutualFriends) {
            this.user = user;
            this.mutualFriends = mutualFriends;
        }
        
        @Override
        public String toString() {
            return String.format("%s (%d mutual friends)", user.getUsername(), mutualFriends);
        }
    }
    
    // =========================================================================
    // SHORTEST PATH (BFS-based for unweighted graph)
    // =========================================================================
    
    /**
     * Finds the shortest path (fewest hops) between two users.
     * 
     * Uses BFS to find minimum number of edges between start and end.
     * Since all edges have equal weight (1 hop = 1), BFS guarantees
     * finding the path with minimum number of hops.
     * 
     * ALGORITHM:
     * 1. BFS from start user
     * 2. Track parent of each visited user
     * 3. When we reach end user, reconstruct path via parents
     * 
     * SOCIAL NETWORK USE CASES:
     * - "Degrees of separation" (e.g., "You're connected to X through Y")
     * - LinkedIn path to 2nd/3rd degree connections
     * - Finding the shortest "introduction" chain
     * 
     * @param startUser The starting user
     * @param endUser   The target user
     * @return List of users forming the path, or empty if no path exists
     */
    public List<User> findShortestPath(User startUser, User endUser) {
        if (startUser.equals(endUser)) {
            // Same user = path of length 0
            List<User> singleUserPath = new ArrayList<>();
            singleUserPath.add(startUser);
            return singleUserPath;
        }
        
        Queue<User> queue = new LinkedList<>();
        Map<User, User> parentMap = new HashMap<>(); // child → parent mapping
        Set<User> visited = new HashSet<>();
        
        queue.offer(startUser);
        visited.add(startUser);
        parentMap.put(startUser, null); // Start has no parent
        
        while (!queue.isEmpty()) {
            User current = queue.poll();
            
            if (current.equals(endUser)) {
                // Found the target! Reconstruct path
                return reconstructPath(parentMap, startUser, endUser);
            }
            
            // Explore all friends (neighbors)
            for (User friend : graph.getFriends(current)) {
                if (!visited.contains(friend)) {
                    visited.add(friend);
                    parentMap.put(friend, current);
                    queue.offer(friend);
                }
            }
        }
        
        // No path found (users are in disconnected components)
        return new ArrayList<>();
    }
    
    /**
     * Reconstructs the path from parent map.
     * 
     * @param parentMap Map of child → parent
     * @param start     Starting user
     * @param end       Ending user
     * @return Path from start to end
     */
    private List<User> reconstructPath(Map<User, User> parentMap, User start, User end) {
        List<User> path = new ArrayList<>();
        User current = end;
        
        while (current != null) {
            path.add(0, current); // Add at beginning
            current = parentMap.get(current);
        }
        
        return path;
    }
    
    /**
     * Calculates the degrees of separation between two users.
     * 
     * @param startUser Starting user
     * @param endUser   Target user
     * @return Number of hops between users, or -1 if not connected
     */
    public int getDegreesOfSeparation(User startUser, User endUser) {
        List<User> path = findShortestPath(startUser, endUser);
        if (path.isEmpty()) {
            return -1; // Not connected
        }
        return path.size() - 1; // Number of edges = vertices - 1
    }
    
    // =========================================================================
    // DEGREE CENTRALITY
    // =========================================================================
    
    /**
     * Calculates degree centrality for all users.
     * 
     * DEGREE CENTRALITY is the simplest measure of centrality:
     * It's simply the count of connections a node has.
     * 
     * In an undirected friendship graph:
     * - Degree = number of friends a user has
     * - Higher degree = more "popular" or influential in the network
     * 
     * CENTRALITY FORMULA:
     * C_D(v) = deg(v) / (|V| - 1)
     * 
     * Normalized to [0, 1] range by dividing by maximum possible degree (V-1)
     * 
     * @return List of users sorted by centrality (most central first)
     */
    public List<UserCentrality> getDegreeCentrality() {
        List<User> allUsers = graph.getAllUsers();
        int totalUsers = allUsers.size();
        int maxDegree = totalUsers - 1; // Maximum possible degree
        
        List<UserCentrality> centralities = new ArrayList<>();
        
        for (User user : allUsers) {
            int degree = graph.getFriends(user).size();
            double normalizedCentrality = (maxDegree > 0) ? 
                (double) degree / maxDegree : 0.0;
            
            centralities.add(new UserCentrality(user, degree, normalizedCentrality));
        }
        
        // Sort by degree (descending - most connected first)
        centralities.sort((a, b) -> Integer.compare(b.degree, a.degree));
        
        return centralities;
    }
    
    /**
     * Finds the most central (most connected) user in the network.
     * 
     * @return User with highest degree centrality
     */
    public User getMostCentralUser() {
        List<UserCentrality> centralities = getDegreeCentrality();
        return centralities.isEmpty() ? null : centralities.get(0).user;
    }
    
    /**
     * Gets the most popular users (top N by friend count).
     * 
     * @param n Number of top users to return
     * @return List of top N most connected users
     */
    public List<UserCentrality> getMostPopularUsers(int n) {
        List<UserCentrality> all = getDegreeCentrality();
        return all.subList(0, Math.min(n, all.size()));
    }
    
    /**
     * Holds centrality information for a user.
     */
    public static class UserCentrality {
        public final User user;
        public final int degree;              // Raw degree (friend count)
        public final double normalizedScore; // Normalized to [0, 1]
        
        public UserCentrality(User user, int degree, double normalizedScore) {
            this.user = user;
            this.degree = degree;
            this.normalizedScore = normalizedScore;
        }
        
        @Override
        public String toString() {
            return String.format("%s: %d friends (centrality: %.2f)", 
                user.getUsername(), degree, normalizedScore);
        }
    }
    
    // =========================================================================
    // CONNECTIVITY ANALYSIS
    // =========================================================================
    
    /**
     * Checks if the graph is fully connected (all users can reach each other).
     * 
     * A graph is connected if there's a path between every pair of vertices.
     * For social networks, this means everyone can theoretically be reached
     * through friend-of-friend chains.
     * 
     * @return true if the graph is connected
     */
    public boolean isConnected() {
        List<User> allUsers = graph.getAllUsers();
        if (allUsers.isEmpty()) {
            return true; // Empty graph is "connected"
        }
        
        // BFS from first user should visit all users
        Set<User> visited = new HashSet<>(bfs(allUsers.get(0)));
        return visited.size() == allUsers.size();
    }
    
    /**
     * Gets all disconnected components in the graph.
     * 
     * @return List of sets, each containing users in one component
     */
    public List<Set<User>> getDisconnectedComponents() {
        List<User> allUsers = graph.getAllUsers();
        Set<User> visited = new HashSet<>();
        List<Set<User>> components = new ArrayList<>();
        
        for (User user : allUsers) {
            if (!visited.contains(user)) {
                // BFS from this user to find its component
                Set<User> component = new HashSet<>();
                Queue<User> queue = new LinkedList<>();
                queue.offer(user);
                visited.add(user);
                
                while (!queue.isEmpty()) {
                    User current = queue.poll();
                    component.add(current);
                    
                    for (User friend : graph.getFriends(current)) {
                        if (!visited.contains(friend)) {
                            visited.add(friend);
                            queue.offer(friend);
                        }
                    }
                }
                
                components.add(component);
            }
        }
        
        return components;
    }
    
    // =========================================================================
    // STATISTICS
    // =========================================================================
    
    /**
     * Gets network statistics for display.
     * 
     * @return Formatted string with network metrics
     */
    public String getNetworkStatistics() {
        List<User> allUsers = graph.getAllUsers();
        int totalUsers = allUsers.size();
        int totalFriendships = graph.getFriendshipCount();
        
        // Calculate average degree
        double totalDegree = 0;
        for (User user : allUsers) {
            totalDegree += graph.getFriends(user).size();
        }
        double avgDegree = totalUsers > 0 ? totalDegree / totalUsers : 0;
        
        // Find degree range
        int minDegree = Integer.MAX_VALUE;
        int maxDegree = 0;
        for (User user : allUsers) {
            int degree = graph.getFriends(user).size();
            minDegree = Math.min(minDegree, degree);
            maxDegree = Math.max(maxDegree, degree);
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║     NETWORK STATISTICS                ║\n");
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("║ Total Users:          %-16d║\n", totalUsers));
        sb.append(String.format("║ Total Friendships:    %-16d║\n", totalFriendships));
        sb.append(String.format("║ Pending Requests:     %-16d║\n", graph.getPendingRequestCount()));
        sb.append(String.format("║ Average Degree:      %-16.2f║\n", avgDegree));
        sb.append(String.format("║ Degree Range:        %d - %d          ║\n", minDegree, maxDegree));
        sb.append(String.format("║ Network Connected:    %-16s║\n", isConnected() ? "Yes" : "No"));
        sb.append("╚══════════════════════════════════════╝\n");
        
        return sb.toString();
    }
}

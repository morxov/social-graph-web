package com.socialgraphdemo;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.*;

/**
 * ============================================================================
 * SOCIAL GRAPH WEB SERVER
 * ============================================================================
 * 
 * A self-contained HTTP server for the SocialGraphDemo that allows multiple
 * users to interact with the same social network via web browsers.
 * 
 * FEATURES:
 * - REST API for all graph operations
 * - Static file serving for the web UI
 * - Real-time graph state sharing across all clients
 * - Built-in HttpServer (no external dependencies)
 * 
 * USAGE:
 *   cd social-graph-web
 *   javac -d out com/socialgraphdemo/*.java SocialGraphWebServer.java
 *   java -cp out com.socialgraphdemo.SocialGraphWebServer
 * 
 * Then open http://localhost:8080 in your browser
 * 
 * For public access, use ngrok or pinggy tunnel.
 * 
 * @author University Student
 * @version 1.0
 */
public class SocialGraphWebServer {
    
    /** The HTTP server instance */
    private final HttpServer server;
    
    /** The shared social graph */
    private final SocialGraph graph;
    
    /** Graph algorithms helper */
    private final GraphAlgorithms algorithms;
    
    /** Port to listen on */
    private final int port;
    
    /** Path to static files */
    private final Path staticFilesPath;
    
    // =========================================================================
    // MAIN METHOD
    // =========================================================================
    
    public static void main(String[] args) {
        int port = 8080;
        String staticPath = ".";
        
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port: " + args[0] + ", using 8080");
            }
        }
        if (args.length > 1) {
            staticPath = args[1];
        }
        
        try {
            SocialGraphWebServer webServer = new SocialGraphWebServer(port, staticPath);
            webServer.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================
    
    public SocialGraphWebServer(int port, String staticPath) throws IOException {
        this.port = port;
        this.staticFilesPath = Path.of(staticPath);
        this.graph = new SocialGraph();
        this.algorithms = new GraphAlgorithms(graph);
        
        // Create HTTP server
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Set up routes
        setupRoutes();
        
        // Load sample data
        loadSampleData();
        
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║       SOCIAL GRAPH WEB SERVER - INITIALIZED              ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println(String.format("║  Local:    http://localhost:%d                         ║", port));
        System.out.println("║  Network:  http://<YOUR-IP>:" + port + "                      ║");
        System.out.println("║  Tunnels:  Use ngrok or pinggy for public access        ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
    
    // =========================================================================
    // ROUTE SETUP
    // =========================================================================
    
    private void setupRoutes() {
        // API routes
        server.createContext("/api/graph", new GraphHandler());
        server.createContext("/api/users", new UsersHandler());
        server.createContext("/api/friend-request", new FriendRequestHandler());
        server.createContext("/api/accept", new AcceptHandler());
        server.createContext("/api/decline", new DeclineHandler());
        server.createContext("/api/algorithms/bfs", new BfsHandler());
        server.createContext("/api/algorithms/shortest-path", new ShortestPathHandler());
        server.createContext("/api/algorithms/centrality", new CentralityHandler());
        server.createContext("/api/algorithms/stats", new StatsHandler());
        
        // Static files (serve index.html for root)
        server.createContext("/", new StaticHandler());
        
        // Use executor for concurrent handling
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(10));
    }
    
    // =========================================================================
    // SERVER CONTROL
    // =========================================================================
    
    public void start() {
        server.start();
        System.out.println("Server started on port " + port);
    }
    
    public void stop() {
        server.stop(0);
        System.out.println("Server stopped");
    }
    
    // =========================================================================
    // SAMPLE DATA
    // =========================================================================
    
    private void loadSampleData() {
        // Create 10 sample users
        User alice = graph.addUser("Alice", "CS major, loves algorithms");
        User bob = graph.addUser("Bob", "Math enthusiast");
        User charlie = graph.addUser("Charlie", "New to campus");
        User diana = graph.addUser("Diana", "Study group leader");
        User edward = graph.addUser("Edward", "Transfer student");
        User fiona = graph.addUser("Fiona", "International student");
        User george = graph.addUser("George", "Grad student");
        User hannah = graph.addUser("Hannah", "Research assistant");
        User ivan = graph.addUser("Ivan", "Athletic director");
        User jade = graph.addUser("Jade", "Arts major");
        
        // Set up FRIENDSHIPS
        graph.acceptFriendRequest(alice, bob);
        graph.acceptFriendRequest(alice, diana);
        graph.acceptFriendRequest(bob, charlie);
        graph.acceptFriendRequest(charlie, diana);
        graph.acceptFriendRequest(diana, edward);
        graph.acceptFriendRequest(fiona, george);
        graph.acceptFriendRequest(george, hannah);
        graph.acceptFriendRequest(hannah, fiona);
        graph.acceptFriendRequest(ivan, jade);
        graph.acceptFriendRequest(jade, alice);
        graph.acceptFriendRequest(edward, george);
        graph.acceptFriendRequest(charlie, hannah);
        
        // Set up PENDING FRIEND REQUESTS
        graph.sendFriendRequest(charlie, alice);
        graph.sendFriendRequest(george, alice);
        graph.sendFriendRequest(edward, hannah);
        graph.sendFriendRequest(ivan, diana);
        graph.sendFriendRequest(jade, bob);
        graph.sendFriendRequest(fiona, alice);
        graph.sendFriendRequest(ivan, alice);
        
        System.out.println("Sample data loaded: " + graph.getUserCount() + " users");
    }
    
    // =========================================================================
    // HELPER METHODS
    // =========================================================================
    
    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
    
    private void sendText(HttpExchange exchange, int status, String text) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/plain");
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
    
    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) return params;
        
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    params.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                } catch (Exception e) {
                    params.put(kv[0], kv[1]);
                }
            }
        }
        return params;
    }
    
    private String readBody(HttpExchange exchange) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }
    
    // =========================================================================
    // API HANDLERS
    // =========================================================================
    
    /**
     * GET /api/graph - Returns full graph state
     */
    class GraphHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            // Build graph state
            Map<String, Object> state = new HashMap<>();
            
            // Users
            List<Map<String, Object>> users = new ArrayList<>();
            for (User user : graph.getAllUsers()) {
                Map<String, Object> u = new HashMap<>();
                u.put("id", user.getUserId());
                u.put("username", user.getUsername());
                u.put("bio", user.getBio());
                u.put("friendCount", graph.getFriends(user).size());
                u.put("pendingCount", graph.getPendingRequests(user).size());
                users.add(u);
            }
            state.put("users", users);
            
            // Friendships
            List<Map<String, Object>> friendships = new ArrayList<>();
            Set<String> seenEdges = new HashSet<>();
            for (User user : graph.getAllUsers()) {
                for (User friend : graph.getFriends(user)) {
                    String key = user.getUserId() < friend.getUserId() ? 
                        user.getUserId() + "-" + friend.getUserId() :
                        friend.getUserId() + "-" + user.getUserId();
                    if (!seenEdges.contains(key)) {
                        seenEdges.add(key);
                        Map<String, Object> edge = new HashMap<>();
                        edge.put("from", user.getUserId());
                        edge.put("to", friend.getUserId());
                        friendships.add(edge);
                    }
                }
            }
            state.put("friendships", friendships);
            
            // Pending requests
            List<Map<String, Object>> pending = new ArrayList<>();
            for (User user : graph.getAllUsers()) {
                for (User sender : graph.getPendingRequests(user)) {
                    Map<String, Object> req = new HashMap<>();
                    req.put("from", sender.getUserId());
                    req.put("to", user.getUserId());
                    pending.add(req);
                }
            }
            state.put("pendingRequests", pending);
            
            sendJson(exchange, 200, toJson(state));
        }
    }
    
    /**
     * POST /api/users - Add a new user
     * Body: {"username": "name", "bio": "optional"}
     */
    class UsersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                String body = readBody(exchange);
                Map<String, Object> data = parseJson(body);
                
                String username = (String) data.get("username");
                String bio = (String) data.getOrDefault("bio", "");
                
                if (username == null || username.trim().isEmpty()) {
                    sendJson(exchange, 400, "{\"error\":\"Username is required\"}");
                    return;
                }
                
                if (graph.getUserByUsername(username) != null) {
                    sendJson(exchange, 400, "{\"error\":\"Username already exists\"}");
                    return;
                }
                
                User newUser = graph.addUser(username.trim(), bio != null ? bio : "");
                
                Map<String, Object> result = new HashMap<>();
                result.put("id", newUser.getUserId());
                result.put("username", newUser.getUsername());
                result.put("bio", newUser.getBio());
                
                sendJson(exchange, 201, toJson(result));
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * POST /api/friend-request - Send a friend request
     * Body: {"senderId": 1, "recipientId": 2}
     */
    class FriendRequestHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                String body = readBody(exchange);
                Map<String, Object> data = parseJson(body);
                
                int senderId = getInt(data, "senderId");
                int recipientId = getInt(data, "recipientId");
                
                User sender = graph.getUserById(senderId);
                User recipient = graph.getUserById(recipientId);
                
                if (sender == null || recipient == null) {
                    sendJson(exchange, 404, "{\"error\":\"User not found\"}");
                    return;
                }
                
                if (graph.sendFriendRequest(sender, recipient)) {
                    sendJson(exchange, 200, "{\"success\":true}");
                } else {
                    sendJson(exchange, 400, "{\"error\":\"Cannot send friend request\"}");
                }
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * POST /api/accept - Accept a friend request
     * Body: {"recipientId": 1, "senderId": 2}
     */
    class AcceptHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                String body = readBody(exchange);
                Map<String, Object> data = parseJson(body);
                
                int recipientId = getInt(data, "recipientId");
                int senderId = getInt(data, "senderId");
                
                User recipient = graph.getUserById(recipientId);
                User sender = graph.getUserById(senderId);
                
                if (sender == null || recipient == null) {
                    sendJson(exchange, 404, "{\"error\":\"User not found\"}");
                    return;
                }
                
                if (graph.acceptFriendRequest(recipient, sender)) {
                    sendJson(exchange, 200, "{\"success\":true}");
                } else {
                    sendJson(exchange, 400, "{\"error\":\"Cannot accept friend request\"}");
                }
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * POST /api/decline - Decline a friend request
     * Body: {"recipientId": 1, "senderId": 2}
     */
    class DeclineHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                String body = readBody(exchange);
                Map<String, Object> data = parseJson(body);
                
                int recipientId = getInt(data, "recipientId");
                int senderId = getInt(data, "senderId");
                
                User recipient = graph.getUserById(recipientId);
                User sender = graph.getUserById(senderId);
                
                if (sender == null || recipient == null) {
                    sendJson(exchange, 404, "{\"error\":\"User not found\"}");
                    return;
                }
                
                if (graph.declineFriendRequest(recipient, sender)) {
                    sendJson(exchange, 200, "{\"success\":true}");
                } else {
                    sendJson(exchange, 400, "{\"error\":\"Cannot decline friend request\"}");
                }
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * GET /api/algorithms/bfs?userId=1 - Get BFS friend suggestions
     */
    class BfsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
                int userId = Integer.parseInt(params.getOrDefault("userId", "1"));
                
                User user = graph.getUserById(userId);
                if (user == null) {
                    sendJson(exchange, 404, "{\"error\":\"User not found\"}");
                    return;
                }
                
                List<GraphAlgorithms.FriendSuggestion> suggestions = algorithms.getFriendSuggestions(user);
                
                List<Map<String, Object>> result = new ArrayList<>();
                for (GraphAlgorithms.FriendSuggestion s : suggestions) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", s.user.getUserId());
                    item.put("username", s.user.getUsername());
                    item.put("mutualFriends", s.mutualFriends);
                    result.add(item);
                }
                
                sendJson(exchange, 200, toJson(result));
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * GET /api/algorithms/shortest-path?from=1&to=2 - Get shortest path
     */
    class ShortestPathHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
                int fromId = Integer.parseInt(params.getOrDefault("from", "1"));
                int toId = Integer.parseInt(params.getOrDefault("to", "2"));
                
                User from = graph.getUserById(fromId);
                User to = graph.getUserById(toId);
                
                if (from == null || to == null) {
                    sendJson(exchange, 404, "{\"error\":\"User not found\"}");
                    return;
                }
                
                List<User> path = algorithms.findShortestPath(from, to);
                int degrees = algorithms.getDegreesOfSeparation(from, to);
                
                List<String> pathUsernames = new ArrayList<>();
                for (User u : path) {
                    pathUsernames.add(u.getUsername());
                }
                
                Map<String, Object> result = new HashMap<>();
                result.put("path", pathUsernames);
                result.put("degrees", degrees);
                
                sendJson(exchange, 200, toJson(result));
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * GET /api/algorithms/centrality - Get degree centrality rankings
     */
    class CentralityHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                List<GraphAlgorithms.UserCentrality> rankings = algorithms.getDegreeCentrality();
                
                List<Map<String, Object>> result = new ArrayList<>();
                for (GraphAlgorithms.UserCentrality uc : rankings) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", uc.user.getUserId());
                    item.put("username", uc.user.getUsername());
                    item.put("degree", uc.degree);
                    item.put("centrality", uc.normalizedScore);
                    result.add(item);
                }
                
                sendJson(exchange, 200, toJson(result));
                
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    /**
     * GET /api/algorithms/stats - Get network statistics
     */
    class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            
            try {
                // Return network stats as JSON instead of formatted string
                List<User> allUsers = graph.getAllUsers();
                int totalUsers = allUsers.size();
                int totalFriendships = graph.getFriendshipCount();
                
                double totalDegree = 0;
                for (User user : allUsers) {
                    totalDegree += graph.getFriends(user).size();
                }
                double avgDegree = totalUsers > 0 ? totalDegree / totalUsers : 0;
                
                Map<String, Object> stats = new HashMap<>();
                stats.put("totalUsers", totalUsers);
                stats.put("totalFriendships", totalFriendships);
                stats.put("avgDegree", avgDegree);
                
                sendJson(exchange, 200, toJson(stats));
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }
    
    // =========================================================================
    // STATIC FILE HANDLER
    // =========================================================================
    
    /**
     * Serves static files (HTML, CSS, JS)
     */
    class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            // Default to index.html
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            // Security: prevent directory traversal
            path = path.replace("..", "").replace("//", "/");
            
            Path filePath = staticFilesPath.resolve(path.substring(1));
            
            if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                String contentType = getContentType(path);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                
                byte[] content = Files.readAllBytes(filePath);
                exchange.sendResponseHeaders(200, content.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(content);
                }
            } else {
                // Return 404
                String notFound = "404 Not Found";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes());
                }
            }
        }
        
        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".json")) return "application/json";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }
    }
    
    // =========================================================================
    // JSON UTILITIES
    // =========================================================================
    
    private int getInt(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            return Integer.parseInt((String) value);
        }
        throw new IllegalArgumentException("Missing or invalid: " + key);
    }
    
    private String toJson(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof Map) {
            return mapToJson((Map<?, ?>) obj);
        }
        if (obj instanceof List) {
            return listToJson((List<?>) obj);
        }
        if (obj instanceof Number) {
            return obj.toString();
        }
        if (obj instanceof Boolean) {
            return obj.toString();
        }
        return "\"" + escapeJson(obj.toString()) + "\"";
    }
    
    private String mapToJson(Map<?, ?> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("\"").append(entry.getKey()).append("\":");
            sb.append(toJson(entry.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }
    
    private String listToJson(List<?> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (Object item : list) {
            if (!first) sb.append(",");
            first = false;
            sb.append(toJson(item));
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    
    /**
     * Simple JSON parser for request bodies
     */
    private Map<String, Object> parseJson(String json) {
        Map<String, Object> result = new HashMap<>();
        json = json.trim();
        if (!json.startsWith("{")) return result;
        
        json = json.substring(1, json.length() - 1);
        
        Pattern keyValuePattern = Pattern.compile("\"(\\w+)\"\\s*:\\s*");
        Matcher matcher = keyValuePattern.matcher(json);
        
        int lastEnd = 0;
        while (matcher.find()) {
            String key = matcher.group(1);
            int valueStart = matcher.end();
            
            // Find the value
            char firstChar = json.charAt(valueStart);
            Object value;
            
            if (firstChar == '"') {
                // String value
                int endQuote = json.indexOf('"', valueStart + 1);
                while (endQuote > valueStart + 1 && json.charAt(endQuote - 1) == '\\') {
                    endQuote = json.indexOf('"', endQuote + 1);
                }
                value = json.substring(valueStart + 1, endQuote);
                lastEnd = endQuote + 1;
            } else if (firstChar == '[') {
                // Array - simplified handling
                int bracketCount = 1;
                int i = valueStart + 1;
                while (i < json.length() && bracketCount > 0) {
                    if (json.charAt(i) == '[') bracketCount++;
                    else if (json.charAt(i) == ']') bracketCount--;
                    i++;
                }
                value = json.substring(valueStart, i);
                lastEnd = i;
            } else if (firstChar == '{') {
                // Object - simplified handling
                int braceCount = 1;
                int i = valueStart + 1;
                while (i < json.length() && braceCount > 0) {
                    if (json.charAt(i) == '{') braceCount++;
                    else if (json.charAt(i) == '}') braceCount--;
                    i++;
                }
                value = json.substring(valueStart, i);
                lastEnd = i;
            } else {
                // Number or boolean
                int i = valueStart;
                while (i < json.length() && !",}".contains(String.valueOf(json.charAt(i)))) {
                    i++;
                }
                String numStr = json.substring(valueStart, i).trim();
                if (numStr.equals("true")) value = true;
                else if (numStr.equals("false")) value = false;
                else if (numStr.equals("null")) value = null;
                else {
                    try {
                        if (numStr.contains(".")) value = Double.parseDouble(numStr);
                        else value = Long.parseLong(numStr);
                    } catch (NumberFormatException e) {
                        value = numStr;
                    }
                }
                lastEnd = i;
            }
            
            result.put(key, value);
            
            // Skip to next key
            int comma = json.indexOf(",", lastEnd);
            if (comma == -1) break;
            lastEnd = comma + 1;
        }
        
        return result;
    }
}

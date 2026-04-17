# Social Graph Web Demo

A self-hosted multi-user web demo for learning graph data structures.

## Features

- **Interactive Graph Visualization** using Cytoscape.js
- **Real-time Sync** - all connected browsers see the same graph (polling every 2s)
- **REST API** for all operations
- **BFS Friend Suggestions**
- **Shortest Path** (degrees of separation)
- **Degree Centrality** rankings
- **Network Statistics**

## Quick Start

### 1. Compile

```bash
cd social-graph-web
javac -d out com/socialgraphdemo/*.java SocialGraphWebServer.java
```

### 2. Run

```bash
java -cp out com.socialgraphdemo.SocialGraphWebServer
```

### 3. Open in Browser

```
http://localhost:8080
```

## Public Access (for class demo)

### Option 1: ngrok (recommended)

```bash
# Install ngrok if needed: https://ngrok.com/download
ngrok http 8080
```

This gives you a public URL like `https://abc123.ngrok.io` that students can access.

### Option 2: pinggy

```bash
ssh -p 443 -R0:localhost:8080 a.pinggy.net
```

### Option 3: Cloudflare Tunnel

```bash
cloudflared tunnel --url http://localhost:8080
```

## Project Structure

```
social-graph-web/
├── SocialGraphWebServer.java   # Main server with REST API
├── index.html                  # Web frontend
├── com/socialgraphdemo/
│   ├── User.java               # User class
│   ├── SocialGraph.java        # Graph data structure
│   └── GraphAlgorithms.java    # BFS, shortest path, centrality
├── out/                        # Compiled classes
└── README.md                   # This file
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/graph` | Full graph state |
| POST | `/api/users` | Add user |
| POST | `/api/friend-request` | Send friend request |
| POST | `/api/accept` | Accept request |
| POST | `/api/decline` | Decline request |
| GET | `/api/algorithms/bfs?userId=X` | BFS suggestions |
| GET | `/api/algorithms/shortest-path?from=X&to=Y` | Shortest path |
| GET | `/api/algorithms/centrality` | Degree centrality |
| GET | `/api/algorithms/stats` | Network stats |

## Network Access Without Tunnel

If on the same network, students can access via your local IP:

```bash
# Find your IP
ifconfig | grep "inet "

# Students use: http://YOUR_IP:8080
```

## Sample Data

The server loads 10 sample users with pre-existing friendships and pending requests on startup for demonstration purposes.

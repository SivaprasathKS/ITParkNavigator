import java.util.*;

public class ITParkNavigator {

    // Graph storing connections between rooms, with distance & direction
    private static Map<String, List<Edge>> graph = new HashMap<>();

    // Edge class representing a connection between rooms
    static class Edge {
        String to;           // destination node
        int weight;          // distance or cost
        String direction;    // e.g. North, South-East

        Edge(String to, int weight, String direction) {
            this.to = to;
            this.weight = weight;
            this.direction = direction;
        }
    }

    public static void main(String[] args) {
        buildGraph(); // Build building map

        // Sort rooms alphabetically for dropdowns
        java.util.List<String> rooms = new java.util.ArrayList<>(graph.keySet());
        java.util.Collections.sort(rooms);

        // 🌇 Frame setup
        javax.swing.JFrame frame = new javax.swing.JFrame("🏢 IT Park - Smart Floor Navigator");
        frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
        frame.setSize(750, 600);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);

        // 🎨 Gradient background
        javax.swing.JPanel backgroundPanel = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g;
                java.awt.GradientPaint gp = new java.awt.GradientPaint(
                        0, 0, new java.awt.Color(58, 123, 213),
                        0, getHeight(), new java.awt.Color(58, 213, 167)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(null);
        frame.setContentPane(backgroundPanel);

        // 🌟 Title
        javax.swing.JLabel title = new javax.swing.JLabel("IT PARK - SMART NAVIGATOR", javax.swing.SwingConstants.CENTER);
        title.setFont(new java.awt.Font("Poppins", java.awt.Font.BOLD, 26));
        title.setForeground(java.awt.Color.WHITE);
        title.setBounds(100, 20, 550, 50);
        backgroundPanel.add(title);

        // 🧭 Input panel
        javax.swing.JPanel inputPanel = new javax.swing.JPanel();
        inputPanel.setLayout(new java.awt.GridLayout(4, 2, 15, 15));
        inputPanel.setBackground(new java.awt.Color(255, 255, 255, 230));
        inputPanel.setBounds(150, 90, 450, 180);
        inputPanel.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 80, 150), 2),
                javax.swing.BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        javax.swing.JLabel startLabel = new javax.swing.JLabel("Select Start Room:");
        javax.swing.JLabel endLabel = new javax.swing.JLabel("Select Destination Room:");
        startLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        endLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));

        javax.swing.JComboBox<String> startBox = new javax.swing.JComboBox<>(rooms.toArray(new String[0]));
        javax.swing.JComboBox<String> endBox = new javax.swing.JComboBox<>(rooms.toArray(new String[0]));
        startBox.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        endBox.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));

        javax.swing.JButton findButton = new javax.swing.JButton("🔍 Find Shortest Path");
        findButton.setFont(new java.awt.Font("Segoe UI Semibold", java.awt.Font.BOLD, 16));
        findButton.setBackground(new java.awt.Color(40, 120, 240));
        findButton.setForeground(java.awt.Color.BLACK);
        findButton.setFocusPainted(false);
        findButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Hover effect
        findButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                findButton.setBackground(new java.awt.Color(30, 150, 250));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                findButton.setBackground(new java.awt.Color(40, 120, 240));
            }
        });

        inputPanel.add(startLabel);
        inputPanel.add(startBox);
        inputPanel.add(endLabel);
        inputPanel.add(endBox);
        inputPanel.add(new javax.swing.JLabel());
        inputPanel.add(findButton);
        backgroundPanel.add(inputPanel);

        // 🗺 Result area
        javax.swing.JTextArea resultArea = new javax.swing.JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 14));
        resultArea.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        resultArea.setBackground(new java.awt.Color(255, 255, 255, 230));

        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(resultArea);
        scrollPane.setBounds(100, 300, 550, 220);
        scrollPane.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(java.awt.Color.WHITE, 2),
                "Navigation Result",
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16),
                java.awt.Color.WHITE
        ));
        backgroundPanel.add(scrollPane);

        // 🚀 Action listener
        findButton.addActionListener(e -> {
            String start = (String) startBox.getSelectedItem();
            String end = (String) endBox.getSelectedItem();

            java.util.List<String> path = findShortestPath(start, end);
            if(start == end) {
                resultArea.setText("You are already in your destination");
            }
            else if (path == null) {
                resultArea.setText("⚠️ No path found between " + start + " and " + end);
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("-> Shortest Path:\n\n");
                for (int i = 0; i < path.size(); i++) {
                    sb.append(path.get(i));
                    if (i < path.size() - 1) sb.append(" --> ");
                }
                sb.append("\n\n-> Directions:\n");
                for (int i = 0; i < path.size() - 1; i++) {
                    String from = path.get(i);
                    String to = path.get(i + 1);
                    String direction = "";

                    for (Edge edge : graph.get(from)) {
                        if (edge.to.equals(to)) {
                            direction = edge.direction;
                            break;
                        }
                    }


                    sb.append("→ Move from ").append(from)
                            .append(" to ").append(to)
                            .append(" (").append(direction).append(")\n");
                }

                resultArea.setText(sb.toString());
            }
        });

        frame.setVisible(true);
    }

    // Dijkstra's algorithm to find shortest weighted path
    private static List<String> findShortestPath(String start, String end) {
        if (!graph.containsKey(start) || !graph.containsKey(end)) {
            return null;
        }

        Map<String, Integer> distance = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String node : graph.keySet()) {
            distance.put(node, Integer.MAX_VALUE);
        }

        distance.put(start, 0);
        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingInt(distance::get));
        pq.offer(start);

        while (!pq.isEmpty()) {
            String current = pq.poll();
            if (visited.contains(current)) continue;
            visited.add(current);

            for (Edge edge : graph.getOrDefault(current, new ArrayList<>())) {
                int newDist = distance.get(current) + edge.weight;
                if (newDist < distance.get(edge.to)) {
                    distance.put(edge.to, newDist);
                    parent.put(edge.to, current);
                    pq.offer(edge.to);
                }
            }
        }

        if (!parent.containsKey(end)) return null;

        // reconstruct path
        List<String> path = new ArrayList<>();
        for (String at = end; at != null; at = parent.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    // ✅ Print only direction between each pair in the path (no weights)
    private static void printDirections(List<String> path) {
        for (int i = 0; i < path.size() - 1; i++) {
            String from = path.get(i);
            String to = path.get(i + 1);

            for (Edge e : graph.get(from)) {
                if (e.to.equals(to)) {
                    System.out.println("➡️ Move from " + from + " ➜ " + to +
                            " (" + e.direction + ")");
                }
            }
        }
    }

    // Build the weighted, directional graph
    private static void buildGraph() {
        //ground floor rooms
        addEdge("Lecture Hall ITP-001", "Innovation Hub ITP-002", 1, "East");
        addEdge("Innovation Hub ITP-002", "Faculty Rooom ITP-017", 1, "South");
        addEdge("Entrance", "Mini Conference Hall ITP-003", 1, "East");
        addEdge("Innovation Hub ITP-002", "Entrance", 1, "East");
        addEdge("Entrance", "Stairs G to F(1)", 1, "Upward");
        addEdge("Stairs G to F(1)", "Library ITP-F03", 1, "North");
        addEdge("Stairs G to F(1)", "CC 07 ITP-F22", 1, "South");
        addEdge("Stairs G to F(1)", "Stairs F to S(1)", 1, "Upward");
        addEdge("Library ITP-F03", "Stairs F to S(1)", 1,"South");
        addEdge("Stairs F to S(1)", "CC 16 ITP-S04", 1,"North");
        addEdge("Mini Conference Hall ITP-003", "Faculty Rooom ITP-019", 1,  "South");
        addEdge("Mini Conference Hall ITP-003", "Lecture Hall ITP-004", 1, "East");
        addEdge("Lecture Hall ITP-004", "Faculty Rooom ITP-005", 1, "East");
        addEdge("Lecture Hall ITP-004", "Lecture Hall ITP-006", 1, "South");
        addEdge("Faculty Rooom ITP-005", "Lecture Hall ITP-006", 1,  "South");
        addEdge("Lecture Hall ITP-006", "Lecture Hall ITP-007",1, "South");
        addEdge("Lecture Hall ITP-007", "Ladies Rest Room ITP-008", 1,  "South");
        addEdge("Lecture Hall ITP-007", "Lecture Hall ITP-009", 1, "South");
        addEdge("Ladies Rest Room-008", "Lecture Hall ITP-009", 1, "West");
        addEdge("Lecture Hall ITP-009", "Lecture Hall ITP-010", 1, "West");
        addEdge("Lecture Hall ITP-010", "Lecture Hall ITP-011", 1, "West");
        addEdge("Lecture Hall ITP-010", "Stairs G to F(2)", 1, "North");
        addEdge("Stairs G to F(2)", "Lab Incharge ITP-F11",1 ,"South");
        addEdge("Lab Incharge ITP-F11", "Stairs F to S(2)",1 ,"North");
        addEdge("Stairs F to S(2)", "Lecture Hall ITP-S13",1 ,"South-West");
        addEdge("Stairs G to F(2)", "Stairs F to S(2)", 1, "Upward");
        addEdge("Lecture Hall ITP-011", "Lecture Hall ITP-012",1 , "West");
        addEdge("Lecture Hall ITP-011", "Faculty Rooom ITP-022", 1 , "North");
        addEdge("Lecture Hall ITP-012", "Faculty Rooom ITP-013", 1, "West");
        addEdge("Faculty Rooom ITP-013", "Gents Rest Room ITP-014",1, "West");
        addEdge("Lecture Hall ITP-012", "Faculty Rooom ITP-015", 1, "North");
        addEdge("Lecture Hall ITP-012", "Stairs G to F(3)",1, "North");
        addEdge("Stairs G to F(3)", "Lab Incharge ITP-F14", 1 , "South");
        addEdge("Lab Incharge ITP-F14", "Stairs F to S(3)", 1 , "North");
        addEdge("Stairs G to F(3)", "Stairs F to S(3)", 1, "Upward");
        addEdge("Stairs F to S(3)", "Lecture Hall ITP-S15", 1, "South");
        addEdge("Faculty Rooom ITP-013", "Faculty Rooom ITP-015",1, "North");
        addEdge("Faculty Rooom ITP-015", "HoD Room(IT) ITP-016",2 , "North");
        addEdge("HoD Room(IT) ITP-016", "Lecture Hall ITP-001",1, "North");

        //first floor rooms
        addEdge("Lab Incharge ITP-F01", "CC 08 ITP-F02", 1, "East");
        addEdge("Lab Incharge ITP-F01", "Library ITP-F03", 1, "East");
        addEdge("Library ITP-F03", "Lecture Hall ITP-F04", 2, "East");
        addEdge("Lecture Hall ITP-F04", "Faculty Room ITP-F05", 1, "East");
        addEdge("Lecture Hall ITP-F04", "Lab Incharge ITP-F07", 2, "South");
        addEdge("Faculty Room ITP-F05", "Lab Incharge ITP-F07", 2, "South");
        addEdge("Lab Incharge ITP-F07", "CC 06 IPT-F06", 1, "North");
        addEdge("Lab Incharge ITP-F07", "CC 05 IPT-F08", 1, "South");
        addEdge("Lab Incharge ITP-F07", "Ladies Rest Room ITP-F09",2 ,"South");
        addEdge("Ladies Rest Room ITP-F09", "Lab Incharge ITP-F11",2 ,"West");
        addEdge("Lab Incharge ITP-F07", "Lab Incharge ITP-F11", 2, "South");
        addEdge("Lab Incharge ITP-F11", "CC 04 IPT-F10", 1, "East");
        addEdge("Lab Incharge ITP-F11", "CC 03 IPT-F12", 1, "West");
        addEdge("Lab Incharge ITP-F11", "Lab Incharge ITP-F14", 2, "West");
        addEdge("Lab Incharge ITP-F14", "CC 02 IPT-F13", 1, "East");
        addEdge("Lab Incharge ITP-F14", "CC 01 IPT-F15", 1, "West");
        addEdge("Lab Incharge ITP-F14", "Gents Rest Room ITP-F16", 2, "West");
        addEdge("Lab Incharge ITP-F14", "Faculty Room ITP-F17", 2, "North");
        addEdge("Gents Rest Room ITP-F16", "Faculty Room ITP-F17", 1, "North");
        addEdge("Faculty Room ITP-F17", "Lunch Hall ITP-F18", 1, "North-West");
        addEdge("Lunch Hall ITP-F18", "HoD Room(CSE) ITP-F19", 1, "East-North");
        addEdge("Faculty Room ITP-F17", "HoD Room(CSE) ITP-F19", 2, "North");
        addEdge("HoD Room(CSE) ITP-F19", "Lab Incharge ITP-F01", 2, "North-West");
        addEdge("HoD Room(CSE) ITP-F19", "Library ITP-F03", 2, "North-East");

        //second floor rooms
        addEdge("Faculty Room ITP-S01", "Lecture Hall ITP-S02", 1, "East");
        addEdge("Lecture Hall ITP-S02", "Lecture Hall ITP-S03", 1, "East");
        addEdge("Lecture Hall ITP-S03", "CC 16 ITP-S04", 1, "East");
        addEdge("CC 16 ITP-S04", "Lecture Hall ITP-S05", 1, "East");
        addEdge("Lecture Hall ITP-S05", "Faculty Room ITP-S06",1, "East");
        addEdge("Faculty Room ITP-S06", "Faculty Room ITP-S07", 1, "East");
        addEdge("Lecture Hall ITP-S05", "Faculty Room ITP-S08", 1 , "South");
        addEdge("Faculty Room ITP-S06", "Faculty Room ITP-S08", 1, "South");
        addEdge("Faculty Room ITP-S08", "Lecture Hall ITP-S09", 1 , "South");
        addEdge("Lecture Hall ITP-S09", "Lecture Hall ITP-S10", 1, "South");
        addEdge("Lecture Hall ITP-S10", "Ladies Rest Room ITP-S11", 1, "South");
        addEdge("Ladies Rest Room ITP-S11", "Lecture Hall ITP-S12", 1, "West");
        addEdge("Lecture Hall ITP-S10", "Lecture Hall ITP-S12", 1, "South");
        addEdge("Lecture Hall ITP-S12", "Lecture Hall ITP-S13", 1, "West");
        addEdge("Lecture Hall ITP-S13", "Lecture Hall ITP-S14", 1, "West");
        addEdge("Lecture Hall ITP-S14", "Lecture Hall ITP-S26", 1, "North");
        addEdge("Lecture Hall ITP-S14", "Lecture Hall ITP-S15", 1, "West");
        addEdge("Lecture Hall ITP-S15", "Faculty Room ITP-S16", 1, "West");
        addEdge("Faculty Room ITP-S16", "Gents Rest Room ITP-S17", 1, "West");
        addEdge("Lecture Hall ITP-S15", "Faculty Room ITP-S18", 1, "North");
        addEdge("Faculty Room ITP-S16", "Faculty Room ITP-S18", 1, "North");
        addEdge("Faculty Room ITP-S18", "Faculty Room ITP-S19", 2, "North");
        addEdge("Faculty Room ITP-S19", "Faculty Room ITP-S01", 1, "North-West");
        addEdge("Faculty Room ITP-S19", "Lecture Hall ITP-S02", 1, "North");


    }

    // Adds a bidirectional edge (both ways)
    private static void addEdge(String from, String to, int weight, String direction) {
        graph.putIfAbsent(from, new ArrayList<>());
        graph.putIfAbsent(to, new ArrayList<>());

        graph.get(from).add(new Edge(to, weight, direction));

        // Automatically add opposite direction
        String opposite = getOppositeDirection(direction);
        graph.get(to).add(new Edge(from, weight, opposite));
    }

    // Get opposite direction automatically
    private static String getOppositeDirection(String dir) {
        switch (dir.toLowerCase()) {
            case "north": return "South";
            case "south": return "North";
            case "east": return "West";
            case "west": return "East";
            case "north-east": return "South-West";
            case "north-west": return "South-East";
            case "south-east": return "North-West";
            case "south-west": return "North-East";
            case "upward": return "Downward";
            case "downward": return "Upward";
            default: return "Unknown";
        }
    }
}
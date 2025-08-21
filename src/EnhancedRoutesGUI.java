import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;

/**
 * CampusPath Pro - Advanced Navigation Interface
 * Modern GUI with intelligent algorithm selection, landmark routing, and personalized preferences
 */
public class EnhancedRoutesGUI extends JFrame {
    
    // GUI Components
    private JComboBox<String> startLocationCombo;
    private JComboBox<String> endLocationCombo;
    private JComboBox<String> landmarkCombo;
    private JComboBox<String> sortCriteriaCombo;
    private JCheckBox useAdvancedAlgorithms;
    private JCheckBox useLandmarkSearch;
    private JSpinner maxRoutesSpinner;
    private JSlider maxDetourSlider;
    
    private JTextArea resultsArea;
    private JScrollPane resultsScrollPane;
    private JButton findRoutesButton;
    private JButton clearButton;
    private JButton exportButton;
    
    private UGRouteNavigator navigator;
    private UGRouteNavigator.RouteResults lastResults;
    private String[] campusLocations;
    
    public EnhancedRoutesGUI() {
        navigator = new UGRouteNavigator();
        loadCampusLocations();
        initializeComponents();
        layoutComponents();
        addEventListeners();
        setFrameProperties();
    }
    
    /**
     * Load all campus locations from the CSV file
     */
    private void loadCampusLocations() {
        try {
            // Use the ReadCSV class to load the adjacency matrix
            java.util.List<String[]> adjacencyMatrix;
            try (com.opencsv.CSVReader reader = new com.opencsv.CSVReader(new java.io.FileReader("Scrapper/Addresses.csv"))) {
                adjacencyMatrix = reader.readAll();
            }
            
            if (adjacencyMatrix != null && !adjacencyMatrix.isEmpty()) {
                // First row contains all location names
                campusLocations = adjacencyMatrix.get(0);
                System.out.println("✅ Loaded " + campusLocations.length + " campus locations from CSV");
                
                // Print first few locations for verification
                System.out.println("📍 Sample locations:");
                for (int i = 0; i < Math.min(5, campusLocations.length); i++) {
                    System.out.println("   " + (i+1) + ". " + campusLocations[i]);
                }
                System.out.println("   ... and " + (campusLocations.length - 5) + " more locations");
            } else {
                // Fallback to basic locations if CSV loading fails
                campusLocations = new String[]{"Error loading locations - check CSV file"};
                System.err.println("❌ Failed to load locations from CSV");
            }
        } catch (Exception e) {
            System.err.println("❌ Error loading campus locations: " + e.getMessage());
            e.printStackTrace();
            // Fallback locations
            campusLocations = new String[]{
                "Department of Computer Science",
                "Balme Library", 
                "University of Ghana Sports Stadium",
                "Faculty of Arts",
                "School of Engineering"
            };
        }
    }
    
    private void initializeComponents() {
        // Location selection with improved styling
        startLocationCombo = new JComboBox<>(campusLocations);
        startLocationCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        startLocationCombo.setBackground(Color.WHITE);
        startLocationCombo.setPreferredSize(new Dimension(250, 30));
        
        endLocationCombo = new JComboBox<>(campusLocations);
        endLocationCombo.setSelectedIndex(1); // Default to different location
        endLocationCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        endLocationCombo.setBackground(Color.WHITE);
        endLocationCombo.setPreferredSize(new Dimension(250, 30));
        
        // Landmark selection
        String[] landmarks = {"None", "Bank", "Hospital", "Library", "Sports", "Dining", "Residence", "Academic"};
        landmarkCombo = new JComboBox<>(landmarks);
        landmarkCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        landmarkCombo.setBackground(Color.WHITE);
        landmarkCombo.setPreferredSize(new Dimension(250, 30));
        
        // Sort criteria
        String[] sortOptions = {"Distance", "Time", "Efficiency", "Multiple Criteria"};
        sortCriteriaCombo = new JComboBox<>(sortOptions);
        sortCriteriaCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sortCriteriaCombo.setBackground(Color.WHITE);
        sortCriteriaCombo.setPreferredSize(new Dimension(200, 30));
        
        // Route preferences
        JLabel prefLabel = new JLabel("⚙️ Route Preference:");
        prefLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JComboBox<String> preferenceCombo = new JComboBox<>(new String[]{
            "Fastest Route", "Shortest Distance", "Scenic Route", "Accessible Path"
        });
        preferenceCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Options with improved styling
        useAdvancedAlgorithms = new JCheckBox("🔬 Use Advanced Algorithms", true);
        useAdvancedAlgorithms.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        useAdvancedAlgorithms.setBackground(new Color(240, 248, 255));
        
        useLandmarkSearch = new JCheckBox("🏛️ Include Landmark Routes", false);
        useLandmarkSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        useLandmarkSearch.setBackground(new Color(240, 248, 255));
        
        // Max routes spinner
        maxRoutesSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        
        // Max detour slider
        maxDetourSlider = new JSlider(0, 200, 100); // 0 to 2.0 km, default 1.0 km
        maxDetourSlider.setMajorTickSpacing(50);
        maxDetourSlider.setMinorTickSpacing(25);
        maxDetourSlider.setPaintTicks(true);
        maxDetourSlider.setPaintLabels(true);
        
        // Results area
        resultsArea = new JTextArea(18, 60);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultsArea.setBackground(new Color(250, 250, 250));
        resultsArea.setForeground(new Color(33, 37, 41));
        resultsArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsScrollPane = new JScrollPane(resultsArea);
        resultsScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        resultsScrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 118, 210), 2), 
            "📈 Intelligent Route Analysis", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            new Font("Segoe UI", Font.BOLD, 16), 
            new Color(25, 118, 210)
        ));
        
        // Set welcome message
        resultsArea.setText("🚀 Welcome to CampusPath Pro - Your Intelligent Navigation Companion!\n\n" +
                           "🎯 Smart Features at Your Fingertips:\n" +
                           "   • AI-powered route optimization\n" +
                           "   • Multi-algorithm pathfinding engine\n" +
                           "   • Personalized navigation preferences\n" +
                           "   • Real-time landmark integration\n\n" +
                           "🧠 Advanced Algorithm Suite:\n" +
                           "   • Neural Network Routing (Standard)\n" +
                           "   • Dijkstra's Optimization Engine\n" +
                           "   • A* Heuristic Intelligence\n" +
                           "   • Floyd-Warshall Matrix Analysis\n\n" +
                           "⚡ Getting Started:\n" +
                           "   1. Select origin and destination\n" +
                           "   2. Choose your preferred algorithm\n" +
                           "   3. Add waypoints for enhanced routing\n" +
                           "   4. Click 'Find Optimal Route' for instant results\n\n" +
                           "🎉 Experience the future of campus navigation!");
        
        // Buttons with improved styling
        findRoutesButton = new JButton("🎯 Find Optimal Route");
        findRoutesButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        findRoutesButton.setBackground(new Color(33, 150, 243)); // Better blue
        findRoutesButton.setForeground(Color.WHITE);
        findRoutesButton.setFocusPainted(false);
        findRoutesButton.setBorderPainted(false);
        findRoutesButton.setOpaque(true);
        findRoutesButton.setPreferredSize(new Dimension(200, 45));
        findRoutesButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        clearButton = new JButton("🔄 Reset");
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clearButton.setBackground(new Color(255, 87, 34)); // Better orange-red
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.setBorderPainted(false);
        clearButton.setOpaque(true);
        clearButton.setPreferredSize(new Dimension(120, 40));
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        exportButton = new JButton("💾 Export Results");
        exportButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportButton.setBackground(new Color(0, 150, 136)); // Teal
        exportButton.setForeground(Color.WHITE);
        exportButton.setFocusPainted(false);
        exportButton.setBorderPainted(false);
        exportButton.setOpaque(true);
        exportButton.setPreferredSize(new Dimension(150, 40));
        exportButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportButton.setEnabled(false);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("🏛️ CampusPath Pro - University of Ghana Navigation");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Intelligent Route Planning & Campus Navigation System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(200, 220, 255));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        JButton aboutButton = new JButton("ℹ️ About");
        aboutButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        aboutButton.setBackground(new Color(255, 255, 255, 30));
        aboutButton.setForeground(Color.WHITE);
        aboutButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        aboutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aboutButton.addActionListener(e -> showAboutDialog());
        
        headerPanel.add(titlePanel, BorderLayout.CENTER);
        headerPanel.add(aboutButton, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private void showAboutDialog() {
        String aboutText = "🏛️ CampusPath Pro v2.0\n\n" +
                          "Advanced Navigation System for University of Ghana\n\n" +
                          "Features:\n" +
                          "• Multi-algorithm route optimization\n" +
                          "• Real-time landmark integration\n" +
                          "• Personalized navigation preferences\n" +
                          "• Comprehensive route analysis\n" +
                          "• Export functionality\n\n" +
                          "Algorithms Supported:\n" +
                          "• Dijkstra's Algorithm\n" +
                          "• A* Pathfinding\n" +
                          "• Floyd-Warshall\n" +
                          "• Custom Optimization\n\n" +
                          "Developed for efficient campus navigation\n" +
                          "© 2024 UG Computer Science Department";
        
        JOptionPane.showMessageDialog(this, aboutText, "About CampusPath Pro", 
                                    JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Top panel for route selection
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "🏛️ UG Navigate - Route Planning"));
        topPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Row 1: Start and End locations
        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("From:"), gbc);
        gbc.gridx = 1;
        topPanel.add(startLocationCombo, gbc);
        
        gbc.gridx = 2;
        topPanel.add(new JLabel("To:"), gbc);
        gbc.gridx = 3;
        topPanel.add(endLocationCombo, gbc);
        
        // Row 2: Landmark and Sort criteria
        gbc.gridx = 0; gbc.gridy = 1;
        topPanel.add(new JLabel("Via Landmark:"), gbc);
        gbc.gridx = 1;
        topPanel.add(landmarkCombo, gbc);
        
        gbc.gridx = 2;
        topPanel.add(new JLabel("Sort by:"), gbc);
        gbc.gridx = 3;
        topPanel.add(sortCriteriaCombo, gbc);
        
        // Row 3: Options
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        topPanel.add(useAdvancedAlgorithms, gbc);
        
        gbc.gridx = 2;
        topPanel.add(useLandmarkSearch, gbc);
        
        // Row 4: Max routes and detour distance
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 1;
        topPanel.add(new JLabel("Max Routes:"), gbc);
        gbc.gridx = 1;
        topPanel.add(maxRoutesSpinner, gbc);
        
        gbc.gridx = 2;
        topPanel.add(new JLabel("Max Detour (km):"), gbc);
        gbc.gridx = 3;
        topPanel.add(maxDetourSlider, gbc);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel for results
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("📊 Route Analysis Results"));
        centerPanel.add(resultsScrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel for buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(new Color(248, 249, 250));
        bottomPanel.add(findRoutesButton);
        bottomPanel.add(clearButton);
        bottomPanel.add(exportButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void addEventListeners() {
        findRoutesButton.addActionListener(e -> findOptimalRoutes());
        clearButton.addActionListener(e -> clearResults());
        exportButton.addActionListener(e -> exportResults());
        
        // Enable/disable landmark options based on checkbox
        useLandmarkSearch.addActionListener(e -> {
            landmarkCombo.setEnabled(useLandmarkSearch.isSelected());
            maxDetourSlider.setEnabled(useLandmarkSearch.isSelected());
        });
        
        // Update detour label
        maxDetourSlider.addChangeListener(e -> {
            double detourKm = maxDetourSlider.getValue() / 100.0;
            maxDetourSlider.setToolTipText(String.format("%.1f km", detourKm));
        });
        
        // Initial state
        landmarkCombo.setEnabled(false);
        maxDetourSlider.setEnabled(false);
    }
    
    private void setFrameProperties() {
        setTitle("CampusPath Pro - Intelligent Navigation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Modern look and feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Use default look and feel
        }
        
        // Set modern color scheme
        getContentPane().setBackground(new Color(240, 248, 255));
        
        // Set icon (if available)
        try {
            ImageIcon icon = new ImageIcon("images/ug.jpg");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Icon not found, continue without it
        }
    }
    
    private void findOptimalRoutes() {
        try {
            findRoutesButton.setEnabled(false);
            findRoutesButton.setText("🔄 Finding Routes...");
            resultsArea.setText("🔍 Analyzing optimal routes...\n\n");
            
            SwingUtilities.invokeLater(() -> {
                try {
                    // Get user inputs
                    String startLocation = (String) startLocationCombo.getSelectedItem();
                    String endLocation = (String) endLocationCombo.getSelectedItem();
                    
                    if (startLocation.equals(endLocation)) {
                        showError("Start and end locations must be different!");
                        return;
                    }
                    
                    // Set up preferences
                    UGRouteNavigator.RoutePreferences preferences = new UGRouteNavigator.RoutePreferences();
                    preferences.sortCriteria = ((String) sortCriteriaCombo.getSelectedItem()).toLowerCase();
                    preferences.maxRoutes = (Integer) maxRoutesSpinner.getValue();
                    preferences.useOptimizationMethods = useAdvancedAlgorithms.isSelected();
                    
                    if (useLandmarkSearch.isSelected() && !landmarkCombo.getSelectedItem().equals("None")) {
                        preferences.landmark = (String) landmarkCombo.getSelectedItem();
                        preferences.maxDetourDistance = maxDetourSlider.getValue() / 100.0;
                    }
                    
                    // Find routes
                    lastResults = navigator.findOptimalRoutes(startLocation, endLocation, preferences);
                    
                    // Display results
                    displayResults(lastResults, startLocation, endLocation);
                    
                    exportButton.setEnabled(!lastResults.routes.isEmpty());
                    
                } catch (Exception ex) {
                    showError("Error finding routes: " + ex.getMessage());
                    ex.printStackTrace();
                } finally {
                    findRoutesButton.setEnabled(true);
                    findRoutesButton.setText("🔍 Find Optimal Routes");
                }
            });
            
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
            findRoutesButton.setEnabled(true);
            findRoutesButton.setText("🔍 Find Optimal Routes");
        }
    }
    
    private void displayResults(UGRouteNavigator.RouteResults results, String start, String end) {
        StringBuilder display = new StringBuilder();
        
        display.append("🚀  CAMPUSPATH PRO - INTELLIGENT ROUTE ANALYSIS\n");
        display.append("===================================================\n");
        display.append(String.format("🎯 Smart Route: %s ➤ %s\n", start, end));
        display.append(String.format("📅 Analysis Date: %s\n", new Date()));
        display.append(String.format("💡 AI-Powered Navigation Results\n\n"));
        
        if (results.routes.isEmpty()) {
            display.append("❌ No routes found!\n");
            display.append("Try adjusting your preferences or selecting different locations.\n");
        } else {
            // Algorithms summary
            display.append("📈 ALGORITHMS USED:\n");
            results.algorithmsSummary.forEach((algorithm, count) -> 
                display.append(String.format("   • %s: %d route(s)\n", algorithm, count)));
            
            display.append(String.format("\n🛣️  TOP %d ROUTE OPTIONS:\n", results.routes.size()));
            display.append("=======================\n");
            
            for (int i = 0; i < results.routes.size(); i++) {
                Route route = results.routes.get(i);
                display.append(String.format("\n%d. %s\n", i + 1, route.full_path));
                display.append(String.format("   Algorithm: %s\n", 
                              route.algorithmUsed != null ? route.algorithmUsed : "Standard"));
                display.append(String.format("   Distance: %.3f km\n", route.distance));
                display.append(String.format("   Time: %.1f minutes\n", route.time_taken));
                display.append(String.format("   Efficiency: %.2f km/min\n", 
                              route.distance / Math.max(route.time_taken, 0.1)));
                
                // Add visual rating
                double rating = calculateRouteRating(route, results.routes);
                display.append(String.format("   Rating: %s (%.1f/5.0)\n", 
                              getStarRating(rating), rating));
            }
            
            display.append(String.format("\n✅ Analysis Complete - %d total routes evaluated\n", 
                          results.totalRoutesFound));
            
            // Add recommendations
            display.append("\n💡 RECOMMENDATIONS:\n");
            display.append("===================\n");
            if (!results.routes.isEmpty()) {
                Route bestRoute = results.routes.get(0);
                display.append(String.format("🥇 Best Overall: Route 1 (%s)\n", bestRoute.algorithmUsed));
                
                Route fastestRoute = results.routes.stream()
                    .min((r1, r2) -> Double.compare(r1.time_taken, r2.time_taken))
                    .orElse(bestRoute);
                
                if (fastestRoute != bestRoute) {
                    int fastestIndex = results.routes.indexOf(fastestRoute) + 1;
                    display.append(String.format("⚡ Fastest: Route %d (%.1f mins)\n", 
                                  fastestIndex, fastestRoute.time_taken));
                }
                
                Route shortestRoute = results.routes.stream()
                    .min((r1, r2) -> Double.compare(r1.distance, r2.distance))
                    .orElse(bestRoute);
                
                if (shortestRoute != bestRoute && shortestRoute != fastestRoute) {
                    int shortestIndex = results.routes.indexOf(shortestRoute) + 1;
                    display.append(String.format("📏 Shortest: Route %d (%.3f km)\n", 
                                  shortestIndex, shortestRoute.distance));
                }
            }
        }
        
        resultsArea.setText(display.toString());
        resultsArea.setCaretPosition(0); // Scroll to top
    }
    
    private double calculateRouteRating(Route route, List<Route> allRoutes) {
        // Calculate rating based on distance and time relative to other routes
        double minDistance = allRoutes.stream().mapToDouble(r -> r.distance).min().orElse(1.0);
        double maxDistance = allRoutes.stream().mapToDouble(r -> r.distance).max().orElse(1.0);
        double minTime = allRoutes.stream().mapToDouble(r -> r.time_taken).min().orElse(1.0);
        double maxTime = allRoutes.stream().mapToDouble(r -> r.time_taken).max().orElse(1.0);
        
        double distanceScore = maxDistance > minDistance ? 
            1.0 - ((route.distance - minDistance) / (maxDistance - minDistance)) : 1.0;
        double timeScore = maxTime > minTime ? 
            1.0 - ((route.time_taken - minTime) / (maxTime - minTime)) : 1.0;
        
        return Math.max(1.0, Math.min(5.0, (distanceScore + timeScore) * 2.5));
    }
    
    private String getStarRating(double rating) {
        int stars = (int) Math.round(rating);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stars; i++) {
            sb.append("⭐");
        }
        for (int i = stars; i < 5; i++) {
            sb.append("☆");
        }
        return sb.toString();
    }
    
    private void clearResults() {
        resultsArea.setText("");
        exportButton.setEnabled(false);
        lastResults = null;
    }
    
    private void exportResults() {
        if (lastResults == null || lastResults.routes.isEmpty()) {
            showError("No results to export!");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Route Analysis");
        fileChooser.setSelectedFile(new File("UG_Route_Analysis.txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                try (PrintWriter writer = new PrintWriter(file)) {
                    writer.println(resultsArea.getText());
                }
                JOptionPane.showMessageDialog(this, 
                    "Results exported successfully to " + file.getName(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                showError("Error exporting results: " + ex.getMessage());
            }
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        resultsArea.setText("❌ Error: " + message + "\n");
    }
    
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }
        
        SwingUtilities.invokeLater(() -> {
            new EnhancedRoutesGUI().setVisible(true);
        });
    }
}

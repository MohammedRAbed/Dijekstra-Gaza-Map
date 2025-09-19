# Dijkstra's Algorithm Visualizer

This Android application visualizes Dijkstra's algorithm for finding the shortest path between two cities in a graph. The graph data, representing cities and their connections, is read from a `cities.txt` file.

## Features

*   **Graph Visualization:** Displays a map with cities and roads connecting them.
*   **Shortest Path Calculation:** Implements Dijkstra's algorithm to find the shortest path between a selected source and target city.
*   **Interactive UI:** Allows users to select the source and target cities from a dropdown menu or by clicking on the map.
*   **Path and Distance Display:** Shows the calculated shortest path and its total distance.
*   **Visual Feedback:** Highlights the cities and roads that form the shortest path on the map.

## How to Use

1.  **Select Source and Target:** Choose the starting and ending cities from the "Source" and "Target" dropdown menus. Alternatively, you can click on the cities directly on the map.
2.  **Run Algorithm:** Click the "Run" button to calculate the shortest path.
3.  **View Results:** The application will display the shortest path and the total distance. The path will also be highlighted on the map.

## Screenshots

![Initial screen](@screenshots//initial.png)
*Figure 1: Initial screen with its content.*

![Choosing source city](@screenshots//entering_source_destination.png)
*Figure 2: Choosing source city.*

![Chosen cities](@screenshots//filled_feilds.png)
*Figure 3: Chosen cities (source and target).*

![Visualized result](@screenshots//result.png)
*Figure 4: The visualized result (visualized shortest path with distance).*

## Data Format

The graph data is loaded from the `app/src/main/assets/cities.txt` file. The file has the following format:

1.  The first line contains the number of cities and the number of edges, separated by a space.
2.  The following lines contain the city data, one city per line. Each line consists of the city name and its coordinates (latitude and longitude), separated by a space.
3.  After the city data, the file contains the edge data, one edge per line. Each line represents a connection between two cities, with the city names separated by a space.

**Example `cities.txt`:**

```
3 2
CityA 10.0,20.0
CityB 15.0,25.0
CityC 20.0,30.0
CityA CityB
CityB CityC
```

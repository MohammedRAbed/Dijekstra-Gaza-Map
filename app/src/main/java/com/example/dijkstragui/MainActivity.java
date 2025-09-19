package com.example.dijkstragui;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import android.annotation.SuppressLint;
import android.content.res.AssetManager;
import android.graphics.drawable.Drawable;
import android.media.Image;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.dijkstragui.Model.City;
import com.example.dijkstragui.Model.Edge;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class MainActivity extends AppCompatActivity {
    Map<String, City> cities = new HashMap<>();
    Map<String, List<Edge>> graph = new HashMap<>();

    List<City> changedCities = new ArrayList<>();

    AutoCompleteTextView sourceAutoCompleteTextView;
    AutoCompleteTextView targetAutoCompleteTextView;
    TextView distance_tv, path_tv;
    Button runBtn;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        distance_tv = findViewById(R.id.distance_tv);
        path_tv = findViewById(R.id.path_tv);
        runBtn = findViewById(R.id.run_btn);

        ConstraintLayout container = findViewById(R.id.cnt);

        readData(cities, graph);
        setupDroppedListView(cities);

        runBtn.setOnClickListener(v -> {
            if (cities.keySet().contains(sourceAutoCompleteTextView.getText().toString())
                    && cities.keySet().contains(targetAutoCompleteTextView.getText().toString())) {

                dijkstra(graph,
                        sourceAutoCompleteTextView.getText().toString(),
                        targetAutoCompleteTextView.getText().toString());

                List<String> path = getPath(targetAutoCompleteTextView.getText().toString());

                distance_tv.setText("Distance: ");
                path_tv.setText("Path: ");
                distance_tv.append("" + cities.get(targetAutoCompleteTextView.getText().toString()).distance);
                path_tv.append(Arrays.toString(path.toArray(new String[0])));

                for (int i = 0; i < container.getChildCount(); i++) {
                    if (container.getChildAt(i) instanceof ImageView) {
                        if (container.getChildAt(i).getContentDescription() != null) {
                            String contentDes = container.getChildAt(i).getContentDescription().toString();
                            //TODO mark cities and mofs in the path
                            if (path.contains(contentDes))
                                ((ImageView) container.getChildAt(i)).setImageResource(R.drawable.selected_city_mark);
                                //TODO mark streets in the path
                            else if (contentDes.contains(" ")) {
                                String[] sourceTarget = contentDes.split(" ");
                                if (path.contains(sourceTarget[0]) && path.contains(sourceTarget[1]))
                                    ((ImageView) container.getChildAt(i)).setImageResource(R.drawable.path);
                                else
                                    ((ImageView) container.getChildAt(i)).setImageResource(R.drawable.street);
                            } else {
                                if (container.getChildAt(i).getId() != R.id.imageView) {
                                    //if (container.getChildAt(i).getContentDescription().toString().contains(" "))
                                    //    ((ImageView) container.getChildAt(i)).setImageResource(R.drawable.street);

                                    if (container.getChildAt(i).getContentDescription().toString().contains("MOF"))
                                        ((ImageView) container.getChildAt(i)).setImageResource(R.drawable.mof_mark);
                                    else
                                        ((ImageView) container.getChildAt(i)).setImageResource(R.drawable.city_mark);

                                }
                            }
                        }
                    }
                }

                sourceAutoCompleteTextView.setText("");
                targetAutoCompleteTextView.setText("");
            } else {
                Toast.makeText(this,"Field at least is not allowed",Toast.LENGTH_SHORT)
                        .show();
            }
        });
    }

    public boolean isImageViewResourceEqual(View imageView, int src) {
        if (imageView == null) return false;
        ImageView il = (ImageView) imageView;
        Drawable currentDrawable = il.getDrawable();
        Drawable targetDrawable = ContextCompat.getDrawable(this,src);
        System.out.println(targetDrawable.toString() + "//// +");
        if (currentDrawable==null || targetDrawable==null) return false;
        return currentDrawable.getConstantState()!=null &&
                currentDrawable.getConstantState().equals(targetDrawable.getConstantState());
    }

    public void onVertexClick(View view) {
        ImageView city = (ImageView) (view);
        if (sourceAutoCompleteTextView.getText().toString().isEmpty())
            sourceAutoCompleteTextView.setText(city.getContentDescription());
        else
            targetAutoCompleteTextView.setText(city.getContentDescription());
    }

    public void setupDroppedListView(Map<String, City> cities) {
        //TODO Setup Dropped Lists
        String[] cityNames = cities.keySet().toArray(new String[0]);

        sourceAutoCompleteTextView = findViewById(R.id.sourceAutoCompleteTextView);
        ArrayAdapter<String> sourceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cityNames);
        sourceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sourceAutoCompleteTextView.setAdapter(sourceAdapter);

        targetAutoCompleteTextView = findViewById(R.id.targetAutoCompleteTextView);
        ArrayAdapter<String> targetAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cityNames);
        targetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        targetAutoCompleteTextView.setAdapter(targetAdapter);
    }

    public void readData(Map<String, City> cities, Map<String, List<Edge>> graph) {
        //TODO Read file
        int numberOfCities = 0;
        int numberOfEdges=0;

        try {
            AssetManager assetManager = getAssets();
            InputStream inputStream = assetManager.open("cities.txt");
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            String line;

            int counter = 0;
            while ((line = reader.readLine()) != null) {
                if (counter == 0) {
                    String[] firstLine = line.split(" ");
                    numberOfCities = Integer.parseInt(firstLine[0].strip());
                    numberOfEdges = Integer.parseInt(firstLine[1].strip());
                } else if (counter <= numberOfCities) {
                    String[] cityLine = line.split(" ");
                    String cityName = cityLine[0];
                    String[] cityLocation = cityLine[1].split(",");
                    double cityLat = Double.parseDouble(cityLocation[0]);
                    //cityLat = Math.toRadians(cityLat);
                    double cityLon = Double.parseDouble(cityLocation[1]);
                    //cityLon = Math.toRadians(cityLon);
                    cities.put(cityName, new City(cityName,cityLat,cityLon));
                } else {
                    String[] pathLine = line.split(" ");
                    City source = cities.get(pathLine[0]);
                    double sourceLat = source.latitude;
                    double sourceLon = source.longitude;
                    City target = cities.get(pathLine[1]);
                    double targetLat = target.latitude;
                    double targetLon = target.longitude;
                    //TODO weight^2 = (q1-p1)^2 + (q2-p2)^2 ---> source P(p1,p2), target Q(q1,q2)
                    double weight = Math.sqrt(
                            Math.pow(targetLat - sourceLat, 2)
                                    + Math.pow(targetLon - sourceLon, 2)
                    );
                    if (!graph.keySet().contains(source.name))
                        graph.put(source.name, new ArrayList<>());
                    graph.get(source.name).add(new Edge(target.name, weight));
                }
                counter++;
            }


            System.out.println("Number of cities: " + numberOfCities);
            System.out.println("Number of edges: " + numberOfEdges);
            System.out.println("Number of edgesPerCity: " + graph.size());

            System.out.println("Cities: ");
            for (Map.Entry<String, City> city : cities.entrySet())
                System.out.println("NAME: " + city.getKey() + ", LAT: " + city.getValue().latitude + ", LONG: " + city.getValue().longitude);

            System.out.println("EDGES:");
            for (Map.Entry<String, List<Edge>> edge : graph.entrySet()) {
                System.out.println("SOURCE: " + edge.getKey() + ": ");
                int edgesCounter = 0;
                while (edgesCounter < edge.getValue().size()) {
                    Edge currentEdge = edge.getValue().get(edgesCounter);
                    System.out.println("- TARGET: " + currentEdge.target);
                    System.out.println("- WEIGHT: " + currentEdge.weight);
                    edgesCounter++;
                }
            }


            reader.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void dijkstra(Map<String,List<Edge>> graph, String source, String destination) {
        for (City city : changedCities) {
            cities.get(city.name).distance = Integer.MAX_VALUE;
            cities.get(city.name).predecessor = "";
        }
        int numOfVertices = graph.size();
        cities.get(source).distance=0;
        PriorityQueue<City> citiesPriorityQueue = new PriorityQueue<>();
        citiesPriorityQueue.add(cities.get(source));
        while (!citiesPriorityQueue.isEmpty()){
            City currentCity = citiesPriorityQueue.poll();
            if (currentCity.name.equals(destination))
                break;
            for (Edge edge : graph.get(currentCity.name)) {
                City neighbor = cities.get(edge.target);
                double newDist = currentCity.distance + edge.weight;
                if (newDist<neighbor.distance) {
                    neighbor.distance = newDist;
                    neighbor.predecessor = currentCity.name;
                    citiesPriorityQueue.add(neighbor);
                    changedCities.add(neighbor);
                }
            }
        }
        printDistances();
    }

    public void printDistances() {
        System.out.println("City\tDistance from Source\tPredecessor");
        for (Map.Entry<String,City> city : cities.entrySet()) {
            System.out.println(city.getKey() + "\t\t" + city.getValue().distance + "\t\t" + city.getValue().predecessor);
        }
    }

    public List<String> getPath(String destination) {
        List<String> path = new ArrayList<>();
        String at = destination;
        System.out.println("DEST = " + destination);
        System.out.println("PRE = " + cities.get(at).predecessor);
        while (cities.get(at).predecessor!="") {
            System.out.println("--> " +  at);
            path.add(at);
            at = cities.get(at).predecessor;
        }
        path.add(at);
        Collections.reverse(path);
        return path;
    }
}
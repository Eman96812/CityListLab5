package com.example.lab5_starter;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.util.Log;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import android.app.AlertDialog;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements CityDialogFragment.CityDialogListener {

    private Button addCityButton;
    private ListView cityListView;

    private FirebaseFirestore db;
    private CollectionReference citiesRef;

    private ArrayList<City> cityArrayList;
    private ArrayAdapter<City> cityArrayAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set views
        addCityButton = findViewById(R.id.buttonAddCity);
        cityListView = findViewById(R.id.listviewCities);

        // create city array
        cityArrayList = new ArrayList<>();
        cityArrayAdapter = new CityArrayAdapter(this, cityArrayList);
        cityListView.setAdapter(cityArrayAdapter);

        citiesRef.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots,
                                @Nullable FirebaseFirestoreException error) {

                if (error != null) {
                    Log.e("Firestore", "Listen failed.", error);
                    return;
                }

                cityArrayList.clear();

                if (snapshots != null) {
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String name = doc.getString("name");
                        String province = doc.getString("province");

                        if (name != null && province != null) {
                            cityArrayList.add(new City(name, province));
                        }
                    }
                }

                cityArrayAdapter.notifyDataSetChanged();
            }
        });

//        addDummyData();

        // set listeners
        addCityButton.setOnClickListener(view -> {
            CityDialogFragment cityDialogFragment = new CityDialogFragment();
            cityDialogFragment.show(getSupportFragmentManager(),"Add City");
        });

        cityListView.setOnItemClickListener((adapterView, view, i, l) -> {
            City city = cityArrayAdapter.getItem(i);
            CityDialogFragment cityDialogFragment = CityDialogFragment.newInstance(city);
            cityDialogFragment.show(getSupportFragmentManager(),"City Details");
        });
        cityListView.setOnItemLongClickListener((adapterView, view, i, l) -> {
            City selected = cityArrayAdapter.getItem(i);
            if (selected == null) return true;

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete city?")
                    .setMessage("Delete " + selected.getName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        citiesRef.document(selected.getName())
                                .delete()
                                .addOnSuccessListener(aVoid -> Log.d("Firestore", "City deleted"))
                                .addOnFailureListener(e -> Log.e("Firestore", "Delete failed", e));
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true;
        });

    }

    @Override
    public void updateCity(City city, String title, String year) {
        String oldName = city.getName();
        String newName = title;
        String newProvince = year;

        city.setName(newName);
        city.setProvince(newProvince);

        if (!oldName.equals(newName)) {
            citiesRef.document(oldName).delete();
        }

        citiesRef.document(newName)
                .set(city)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "City updated"))
                .addOnFailureListener(e -> Log.e("Firestore", "Update failed", e));
    }

    @Override
    public void addCity(City city){
        citiesRef.document(city.getName())
                .set(city)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "City added"))
                .addOnFailureListener(e -> Log.e("Firestore", "Add failed", e));
    }

    public void addDummyData(){
        City m1 = new City("Edmonton", "AB");
        City m2 = new City("Vancouver", "BC");
        cityArrayList.add(m1);
        cityArrayList.add(m2);
        cityArrayAdapter.notifyDataSetChanged();
    }
}
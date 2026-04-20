package com.example.aigenerate;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tabAll, tabFavorites;
    HistoryAdapter adapter;
    List<HistoryItem> allItems = new ArrayList<>();
    boolean showingFavorites = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_history);

        recyclerView  = findViewById(R.id.historyRecyclerView);
        tabAll        = findViewById(R.id.tabAll);
        tabFavorites  = findViewById(R.id.tabFavorites);

        findViewById(R.id.historyBtnBack).setOnClickListener(v -> finish());

        findViewById(R.id.historyBtnSearch).setOnClickListener(v ->
                Toast.makeText(this, "Search coming soon!", Toast.LENGTH_SHORT).show());

        findViewById(R.id.historyBtnMore).setOnClickListener(v ->
                Toast.makeText(this, "More options coming soon!", Toast.LENGTH_SHORT).show());

        // Sample data — replace with Room DB later
        allItems.add(new HistoryItem("A girl sitting with a golden retriever.", "Today, 10:30 AM", true));
        allItems.add(new HistoryItem("Snowy mountains and a blue lake.", "Yesterday, 4:15 PM", false));
        allItems.add(new HistoryItem("A cup of coffee on a wooden table.", "21 Apr 2024", false));
        allItems.add(new HistoryItem("Busy city street with people walking.", "20 Apr 2024", false));

        adapter = new HistoryAdapter(this, allItems);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Tab switching
        tabAll.setOnClickListener(v -> {
            showingFavorites = false;
            tabAll.setBackgroundResource(R.drawable.tab_selected_bg);
            tabAll.setTextColor(getResources().getColor(android.R.color.white));
            tabFavorites.setBackgroundResource(R.drawable.tab_unselected_bg);
            tabFavorites.setTextColor(0xFF7B6FB5);
            adapter.updateList(allItems);
        });

        tabFavorites.setOnClickListener(v -> {
            showingFavorites = true;
            tabFavorites.setBackgroundResource(R.drawable.tab_selected_bg);
            tabFavorites.setTextColor(getResources().getColor(android.R.color.white));
            tabAll.setBackgroundResource(R.drawable.tab_unselected_bg);
            tabAll.setTextColor(0xFF7B6FB5);

            List<HistoryItem> favs = new ArrayList<>();
            for (HistoryItem item : allItems) {
                if (item.isFavorite) favs.add(item);
            }
            adapter.updateList(favs);
        });
    }
}
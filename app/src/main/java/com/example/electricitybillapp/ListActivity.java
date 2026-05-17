package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ListActivity extends AppCompatActivity {

    ListView listView;
    DatabaseHelper dbHelper;
    List<BillModel> bills;
    BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.listViewBills);

        loadData();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            BillModel selected = bills.get(position);
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("id", selected.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        bills   = dbHelper.getAllRecords();
        adapter = new BillAdapter(this, bills);
        listView.setAdapter(adapter);

        if (bills.isEmpty()) {
            Toast.makeText(this,
                    "No records found. Add one from the main screen.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
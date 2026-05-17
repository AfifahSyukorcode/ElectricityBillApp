package com.example.electricitybillapp;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnit;
    SeekBar seekBarRebate;
    TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    LinearLayout tvResultSection;
    Button btnCalculate, btnSaveToDb, btnViewList, btnAbout;
    DatabaseHelper dbHelper;

    double totalCharges = 0;
    double finalCost = 0;
    int selectedRebate = 0;
    String selectedMonth = "";

    String[] months = {"January","February","March","April","May","June",
            "July","August","September","October","November","December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth    = findViewById(R.id.spinnerMonth);
        etUnit          = findViewById(R.id.etUnit);
        seekBarRebate   = findViewById(R.id.seekBarRebate);
        tvRebateValue   = findViewById(R.id.tvRebateValue);
        tvTotalCharges  = findViewById(R.id.tvTotalCharges);
        tvFinalCost     = findViewById(R.id.tvFinalCost);
        tvResultSection = findViewById(R.id.tvResultSection);
        btnCalculate    = findViewById(R.id.btnCalculate);
        btnSaveToDb     = findViewById(R.id.btnSaveToDb);
        btnViewList     = findViewById(R.id.btnViewList);
        btnAbout        = findViewById(R.id.btnAbout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("Rebate: 0%");
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                selectedRebate = progress;
                tvRebateValue.setText("Rebate: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        btnCalculate.setOnClickListener(v -> calculateBill());
        btnSaveToDb.setOnClickListener(v -> saveToDatabase());
        btnViewList.setOnClickListener(v ->
                startActivity(new Intent(this, ListActivity.class)));
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    private void calculateBill() {
        String unitStr = etUnit.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnit.setError("Please enter the number of units used");
            etUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitStr);

        if (unit < 1 || unit > 1000) {
            etUnit.setError("Units must be between 1 and 1000 kWh");
            etUnit.requestFocus();
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();
        totalCharges  = computeCharges(unit);
        double rebateFraction = selectedRebate / 100.0;
        finalCost = totalCharges - (totalCharges * rebateFraction);

        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost (after rebate): RM %.2f", finalCost));

        tvResultSection.setVisibility(View.VISIBLE);
        tvTotalCharges.setVisibility(View.VISIBLE);
        tvFinalCost.setVisibility(View.VISIBLE);
        btnSaveToDb.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Calculation done! Tap Save to store.",
                Toast.LENGTH_SHORT).show();
    }

    private double computeCharges(int unit) {
        double charges;
        if (unit <= 200) {
            charges = unit * 0.218;
        } else if (unit <= 300) {
            charges = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            charges = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            charges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
        return charges;
    }

    private void saveToDatabase() {
        String unitStr = etUnit.getText().toString().trim();
        if (unitStr.isEmpty() || totalCharges == 0) {
            Toast.makeText(this, "Please calculate first!", Toast.LENGTH_SHORT).show();
            return;
        }
        int unit = Integer.parseInt(unitStr);
        boolean saved = dbHelper.insertRecord(selectedMonth, unit,
                selectedRebate, totalCharges, finalCost);
        if (saved) {
            Toast.makeText(this, "Record saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
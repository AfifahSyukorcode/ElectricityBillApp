package com.example.electricitybillapp;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView tvDetailMonth, tvDetailUnit, tvDetailRebate,
            tvDetailTotal, tvDetailFinal, tvEditRebateVal;
    EditText etEditUnit;
    SeekBar seekBarEditRebate;
    Button btnEdit, btnSaveEdit, btnDelete, btnCancelEdit;
    Spinner spinnerEditMonth;
    LinearLayout layoutEditForm;

    DatabaseHelper dbHelper;
    BillModel currentBill;
    int recordId;

    String[] months = {"January","February","March","April","May","June",
            "July","August","September","October","November","December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper  = new DatabaseHelper(this);
        recordId  = getIntent().getIntExtra("id", -1);

        tvDetailMonth   = findViewById(R.id.tvDetailMonth);
        tvDetailUnit    = findViewById(R.id.tvDetailUnit);
        tvDetailRebate  = findViewById(R.id.tvDetailRebate);
        tvDetailTotal   = findViewById(R.id.tvDetailTotal);
        tvDetailFinal   = findViewById(R.id.tvDetailFinal);
        etEditUnit      = findViewById(R.id.etEditUnit);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebateVal = findViewById(R.id.tvEditRebateVal);
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        layoutEditForm  = findViewById(R.id.layoutEditForm);
        btnEdit         = findViewById(R.id.btnEdit);
        btnSaveEdit     = findViewById(R.id.btnSaveEdit);
        btnDelete       = findViewById(R.id.btnDelete);
        btnCancelEdit   = findViewById(R.id.btnCancelEdit);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(adapter);

        seekBarEditRebate.setMax(5);
        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar sb, int progress,
                                                  boolean fromUser) {
                        tvEditRebateVal.setText("Rebate: " + progress + "%");
                    }
                    @Override public void onStartTrackingTouch(SeekBar sb) {}
                    @Override public void onStopTrackingTouch(SeekBar sb) {}
                });

        loadRecord();

        btnEdit.setOnClickListener(v -> showEditForm());
        btnCancelEdit.setOnClickListener(v -> hideEditForm());
        btnSaveEdit.setOnClickListener(v -> saveEdit());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadRecord() {
        currentBill = dbHelper.getRecord(recordId);
        if (currentBill == null) { finish(); return; }

        tvDetailMonth.setText("Month: "          + currentBill.getMonth());
        tvDetailUnit.setText("Units Used: "      + currentBill.getUnit() + " kWh");
        tvDetailRebate.setText("Rebate: "        + currentBill.getRebate() + "%");
        tvDetailTotal.setText(String.format("Total Charges: RM %.2f",
                currentBill.getTotalCharges()));
        tvDetailFinal.setText(String.format("Final Cost: RM %.2f",
                currentBill.getFinalCost()));
    }

    private void showEditForm() {
        layoutEditForm.setVisibility(View.VISIBLE);
        btnEdit.setVisibility(View.GONE);

        etEditUnit.setText(String.valueOf(currentBill.getUnit()));
        seekBarEditRebate.setProgress(currentBill.getRebate());
        tvEditRebateVal.setText("Rebate: " + currentBill.getRebate() + "%");

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(currentBill.getMonth())) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }
    }

    private void hideEditForm() {
        layoutEditForm.setVisibility(View.GONE);
        btnEdit.setVisibility(View.VISIBLE);
    }

    private void saveEdit() {
        String unitStr = etEditUnit.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etEditUnit.setError("Enter units");
            return;
        }
        int unit = Integer.parseInt(unitStr);
        if (unit < 1 || unit > 1000) {
            etEditUnit.setError("Units must be 1 – 1000");
            return;
        }

        String month  = spinnerEditMonth.getSelectedItem().toString();
        int rebate    = seekBarEditRebate.getProgress();
        double total  = computeCharges(unit);
        double finalC = total - (total * rebate / 100.0);

        boolean updated = dbHelper.updateRecord(recordId, month,
                unit, rebate, total, finalC);
        if (updated) {
            Toast.makeText(this, "Record updated!", Toast.LENGTH_SHORT).show();
            loadRecord();
            hideEditForm();
        } else {
            Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteRecord(recordId);
                    if (deleted) {
                        Toast.makeText(this, "Record deleted.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Delete failed.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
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
            charges = (200 * 0.218) + (100 * 0.334) +
                    (300 * 0.516) + ((unit - 600) * 0.546);
        }
        return charges;
    }
}
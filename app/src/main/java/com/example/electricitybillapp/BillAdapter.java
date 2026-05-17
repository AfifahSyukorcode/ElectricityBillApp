package com.example.electricitybillapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class BillAdapter extends ArrayAdapter<BillModel> {

    private final Context context;
    private final List<BillModel> bills;

    public BillAdapter(Context context, List<BillModel> bills) {
        super(context, R.layout.custom_list_layout, bills);
        this.context = context;
        this.bills   = bills;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View row = inflater.inflate(R.layout.custom_list_layout, parent, false);

        TextView tvMonth     = row.findViewById(R.id.tvListMonth);
        TextView tvFinalCost = row.findViewById(R.id.tvListFinalCost);

        BillModel bill = bills.get(position);
        tvMonth.setText(bill.getMonth());
        tvFinalCost.setText(String.format("RM %.2f", bill.getFinalCost()));

        return row;
    }
}
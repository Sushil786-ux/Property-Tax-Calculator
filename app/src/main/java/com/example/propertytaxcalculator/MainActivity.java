package com.example.propertytaxcalculator;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    EditText etOwnerName;
    EditText etArea;
    EditText etRate;
    EditText etTaxRate;
    EditText etRebate;
    EditText etAdditionalCharges;

    Spinner spPropertyType;

    Button btnCalculate;
    Button btnSave;

    TextView tvPropertyValue;
    TextView tvBaseTax;
    TextView tvRebateAmount;
    TextView tvAdditional;
    TextView tvFinalTax;
    TextView tvHistory;

    DatabaseHelper databaseHelper;

    double area;
    double rate;
    double taxRate;
    double rebate;
    double additional;

    double propertyValue;
    double baseTax;
    double rebateAmount;
    double finalTax;

    boolean calculationDone = false;

    String ownerName;
    String propertyType;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        etOwnerName = findViewById(R.id.etOwnerName);
        etArea = findViewById(R.id.etArea);
        etRate = findViewById(R.id.etRate);
        etTaxRate = findViewById(R.id.etTaxRate);
        etRebate = findViewById(R.id.etRebate);
        etAdditionalCharges = findViewById(R.id.etAdditionalCharges);

        spPropertyType = findViewById(R.id.spPropertyType);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);

        tvPropertyValue = findViewById(R.id.tvPropertyValue);
        tvBaseTax = findViewById(R.id.tvBaseTax);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvAdditional = findViewById(R.id.tvAdditional);
        tvFinalTax = findViewById(R.id.tvFinalTax);
        tvHistory = findViewById(R.id.tvHistory);

        databaseHelper = new DatabaseHelper(this);

        // Property Types

        String[] propertyTypes = {
                "Residential",
                "Commercial",
                "Industrial",
                "Vacant Land"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                propertyTypes
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPropertyType.setAdapter(adapter);

        loadHistory();

        // Calculate Button

        btnCalculate.setOnClickListener(v -> calculateTax());

        // Save Button

        btnSave.setOnClickListener(v -> saveTaxRecord());
    }

    private void saveTaxRecord() {
        if (!calculateTax()) {
            return;
        }

        String date = new SimpleDateFormat(
                "dd-MM-yyyy",
                Locale.getDefault()
        ).format(new Date());

        boolean saved = databaseHelper.saveRecord(
                ownerName,
                propertyType,
                area,
                propertyValue,
                taxRate,
                baseTax,
                rebateAmount,
                additional,
                finalTax,
                date
        );

        if (saved) {

            Toast.makeText(
                    this,
                    "Property Tax Record Saved Successfully!",
                    Toast.LENGTH_LONG
            ).show();

            loadHistory();

        } else {

            Toast.makeText(
                    this,
                    "Unable To Save Record",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private boolean calculateTax() {
        ownerName = etOwnerName.getText().toString().trim();

        String areaText = etArea.getText().toString().trim();
        String rateText = etRate.getText().toString().trim();
        String taxText = etTaxRate.getText().toString().trim();

        String rebateText = etRebate.getText().toString().trim();
        String additionalText =
                etAdditionalCharges.getText().toString().trim();

        if (ownerName.isEmpty()) {
            etOwnerName.setError("Enter Owner Name");
            return false;
        }

        if (areaText.isEmpty()) {
            etArea.setError("Enter Property Area");
            return false;
        }

        if (rateText.isEmpty()) {
            etRate.setError("Enter Property Rate");
            return false;
        }

        if (taxText.isEmpty()) {
            etTaxRate.setError("Enter Tax Rate");
            return false;
        }

        if (rebateText.isEmpty()) {
            rebateText = "0";
        }

        if (additionalText.isEmpty()) {
            additionalText = "0";
        }

        try {

            area = Double.parseDouble(areaText);
            rate = Double.parseDouble(rateText);
            taxRate = Double.parseDouble(taxText);
            rebate = Double.parseDouble(rebateText);
            additional = Double.parseDouble(additionalText);

            if (area <= 0 || rate <= 0 || taxRate < 0 ||
                    rebate < 0 || additional < 0) {

                Toast.makeText(
                        this,
                        "Please Enter Valid Positive Values",
                        Toast.LENGTH_SHORT
                ).show();

                return false;
            }

            if (rebate > 100) {

                etRebate.setError("Rebate Cannot Exceed 100%");
                return false;
            }

            propertyType = spPropertyType.getSelectedItem().toString();

            // Property Value

            propertyValue = area * rate;

            // Base Property Tax

            baseTax = propertyValue * taxRate / 100;

            // Rebate Amount

            rebateAmount = baseTax * rebate / 100;

            // Final Tax

            finalTax = baseTax - rebateAmount + additional;

            // Display Results

            tvPropertyValue.setText(
                    "Property Value: ₹" +
                            String.format(Locale.getDefault(), "%.2f",
                                    propertyValue)
            );

            tvBaseTax.setText(
                    "Base Property Tax: ₹" +
                            String.format(Locale.getDefault(), "%.2f",
                                    baseTax)
            );

            tvRebateAmount.setText(
                    "Rebate Amount: ₹" +
                            String.format(Locale.getDefault(), "%.2f",
                                    rebateAmount)
            );

            tvAdditional.setText(
                    "Additional Charges: ₹" +
                            String.format(Locale.getDefault(), "%.2f",
                                    additional)
            );

            tvFinalTax.setText(
                    "Final Property Tax: ₹" +
                            String.format(Locale.getDefault(), "%.2f",
                                    finalTax)
            );

            calculationDone = true;

            return true;

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please Enter Valid Numbers",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }
    }

    private void loadHistory() {
        ArrayList<String> history =
                databaseHelper.getTaxHistory();

        StringBuilder builder = new StringBuilder();

        if (history.isEmpty()) {

            builder.append("No Tax Records Available");

        } else {

            for (String item : history) {

                builder.append(item)
                        .append("\n")
                        .append("--------------------------")
                        .append("\n\n");
            }
        }

        tvHistory.setText(builder.toString());
    }
}
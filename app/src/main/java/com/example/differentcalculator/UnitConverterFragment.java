package com.example.differentcalculator;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

public class UnitConverterFragment extends Fragment {
    private static final String TAG = "UnitConv";

    private Spinner spinnerType, spinnerFrom, spinnerTo;
    private EditText etValue;
    private Button btnConvert;
    private TextView textResult;

    //the units arryas
    private final String[] types = {"Length", "Weight", "Frequency"};
    private final String[] lengthUnits = {"Centimeter (cm)", "Meter (m)", "Inch (in)", "Foot (ft)"};
    private final String[] weightUnits = {"Kilogram (kg)", "Gram (g)", "Pound (lb)", "Ounce (oz)"};
    private final String[] frequencyUnits = {"Hertz (Hz)", "Kilohertz (kHz)", "Megahertz (MHz)", "Gigahertz (GHz)"};

    public UnitConverterFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.unit_converter_frag, container, false);
        spinnerType = root.findViewById(R.id.spinnerType);
        spinnerFrom = root.findViewById(R.id.spinnerFrom);
        spinnerTo = root.findViewById(R.id.spinnerTo);
        etValue = root.findViewById(R.id.etValue);
        btnConvert = root.findViewById(R.id.btnConvertUnit);
        textResult = root.findViewById(R.id.textUnitResult);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        spinnerType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(position);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String input = etValue.getText() == null ? "" : etValue.getText().toString().trim();
                if (TextUtils.isEmpty(input)) {
                    textResult.setText("Enter a value");
                    return;
                }
                try {
                    double val = Double.parseDouble(input);
                    int typePos = spinnerType.getSelectedItemPosition();
                    String from = (String) spinnerFrom.getSelectedItem();
                    String to = (String) spinnerTo.getSelectedItem();

                    double result;
                    if (typePos == 0) {
                        result = convertLength(val, from, to);
                    } else if (typePos == 1) {
                        result = convertWeight(val, from, to);
                    } else {
                        result = convertFrequency(val, from, to);
                    }
                    String resultStr = (result == (long) result)
                            ? String.format("%d", (long) result)
                            : String.format("%.4f", result).replaceAll("0+$", "").replaceAll("\\.$", "");

                    textResult.setText(String.format("%s %s = %s %s", input, shortUnit(from), resultStr, shortUnit(to)));

                } catch (NumberFormatException nfe) {
                    Log.e(TAG, "Parse error", nfe);
                    textResult.setText("Invalid number");
                } catch (Exception ex) {
                    Log.e(TAG, "Convert error", ex);
                    textResult.setText("Error");
                }
            }
        });

        spinnerType.setSelection(0);
        updateUnitSpinners(0);

        return root;
    }

    private void updateUnitSpinners(int typePosition) {
        String[] choices;
        switch (typePosition) {
            case 0: // Length
                choices = lengthUnits;
                break;
            case 1: // Weight
                choices = weightUnits;
                break;
            case 2: // Frequency
                choices = frequencyUnits;
                break;
            default:
                choices = lengthUnits;
                break;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, choices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);
    }

    private double convertLength(double value, String from, String to) {
        double meters = value * lengthToMetersFactor(from);
        return meters / lengthToMetersFactor(to);
    }

    private double lengthToMetersFactor(String unit) {
        if (unit.startsWith("Centimeter")) return 0.01;
        if (unit.startsWith("Meter")) return 1.0;
        if (unit.startsWith("Inch")) return 0.0254;
        if (unit.startsWith("Foot")) return 0.3048;
        return 1.0;
    }

    // convert weight
    private double convertWeight(double value, String from, String to) {
        double kg = value * weightToKgFactor(from);
        return kg / weightToKgFactor(to);
    }

    private double weightToKgFactor(String unit) {
        if (unit.startsWith("Kilogram")) return 1.0;
        if (unit.startsWith("Gram")) return 0.001;
        if (unit.startsWith("Pound")) return 0.45359237;
        if (unit.startsWith("Ounce")) return 0.0283495231;
        return 1.0;
    }

    // convert frequency
    private double convertFrequency(double value, String from, String to) {
        double hz = value * frequencyToHzFactor(from);
        return hz / frequencyToHzFactor(to);
    }

    private double frequencyToHzFactor(String unit) {
        if (unit.startsWith("Hertz")) return 1.0;
        if (unit.startsWith("Kilohertz")) return 1000.0;
        if (unit.startsWith("Megahertz")) return 1000000.0;
        if (unit.startsWith("Gigahertz")) return 1000000000.0;
        return 1.0;
    }

    private String shortUnit(String longName) {
        if (longName.contains("(") && longName.contains(")")) {
            int s = longName.indexOf('(');
            int e = longName.indexOf(')');
            return longName.substring(s+1, e);
        }
        return longName;
    }
}

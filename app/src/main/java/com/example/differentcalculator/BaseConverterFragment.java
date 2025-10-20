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
import java.math.BigInteger;

public class BaseConverterFragment extends Fragment {
    private static final String TAG = "BaseConv";

    private EditText etInput;
    private Spinner spinnerFromBase;
    private Spinner spinnerToBase;
    private Button btnConvert;
    private TextView tvResult;

    private final String[] baseNames = {
            "Decimal (10)",
            "Binary (2)",
            "Octal (8)",
            "Hexadecimal (16)"
    };

    private final int[] bases = {10, 2, 8, 16};

    public BaseConverterFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.base_converter_frag, container, false);

        etInput = root.findViewById(R.id.etInput);
        spinnerFromBase = root.findViewById(R.id.spinnerFromBase);
        spinnerToBase = root.findViewById(R.id.spinnerToBase);
        btnConvert = root.findViewById(R.id.btnConvert);
        tvResult = root.findViewById(R.id.tvResult);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, baseNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFromBase.setAdapter(adapter);
        spinnerToBase.setAdapter(adapter);

        spinnerFromBase.setSelection(0); // Decimal
        spinnerToBase.setSelection(1);   // Binary

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                performConversion();
            }
        });

        return root;
    }

    private void performConversion() {
        String raw = etInput.getText() == null ? "" : etInput.getText().toString().trim();
        if (TextUtils.isEmpty(raw)) {
            tvResult.setText("Result: (enter a value)");
            return;
        }

        int fromIndex = spinnerFromBase.getSelectedItemPosition();
        int toIndex = spinnerToBase.getSelectedItemPosition();
        int fromBase = bases[fromIndex];
        int toBase = bases[toIndex];

        String sanitized = sanitizeInput(raw, fromBase);

        if (!isValidForBase(sanitized, fromBase)) {
            tvResult.setText("Invalid input for base " + fromBase);
            return;
        }

        try {
            BigInteger value = new BigInteger(sanitized, fromBase);
            String out;
            if (toBase == 16) {
                out = value.toString(toBase).toUpperCase();
            } else {
                out = value.toString(toBase);
            }
            tvResult.setText("Result: " + out + "  (base " + toBase + ")");
        } catch (Exception ex) {
            Log.e(TAG, "Conversion error: raw=" + raw + " sanitized=" + sanitized +
                    " fromBase=" + fromBase + " toBase=" + toBase, ex);
            tvResult.setText("Conversion error");
        }
    }

    private String sanitizeInput(String raw, int base) {
        String s = raw.replace(" ", "");
        if (base == 16) {
            if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
            s = s.toUpperCase();
        }
        if (s.startsWith("+")) s = s.substring(1);
        return s;
    }

    private boolean isValidForBase(String s, int base) {
        if (TextUtils.isEmpty(s)) return false;
        if (s.charAt(0) == '-') {
            if (s.length() == 1) return false;
            s = s.substring(1);
        }
        switch (base) {
            case 2:  return s.matches("[01]+");
            case 8:  return s.matches("[0-7]+");
            case 10: return s.matches("\\d+");
            case 16: return s.matches("[0-9A-F]+");
            default: return false;
        }
    }
}

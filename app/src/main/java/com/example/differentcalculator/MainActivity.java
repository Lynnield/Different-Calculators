package com.example.differentcalculator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Spinner;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        spinnerMode = findViewById(R.id.spinnerMode);

        String[] modes = new String[] {
                "Basic Calculator",
                "Base Number Calculator/Converter",
                "Unit Converter"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMode.setAdapter(adapter);

        replaceFragment(new BasicCalculatorFragment());

        spinnerMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean first = true;
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Fragment f;
                switch (position) {
                    case 1: f = new BaseConverterFragment(); break;
                    case 2: f = new UnitConverterFragment(); break;
                    default: f = new BasicCalculatorFragment(); break;
                }
                replaceFragment(f);
                first = false;
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void replaceFragment(Fragment frag) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, frag)
                .commitAllowingStateLoss();
    }
}

package com.shimuappstudio.tubetask;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.shimuappstudio.tubetask.utils.SharedPrefManager;

public class SelectionActivity extends BaseActivity {

    private Spinner spinnerLocation;
    private RadioGroup radioGroupLanguage;
    private Button btnContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_selection);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.selectionMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinnerLocation = findViewById(R.id.spinnerLocation);
        radioGroupLanguage = findViewById(R.id.radioGroupLanguage);
        btnContinue = findViewById(R.id.btnContinue);

        String[] countries = {
                "Bangladesh", "India", "USA", "UK", "Canada",
                "Australia", "Germany", "France", "Japan", "United Arab Emirates",
                "Saudi Arabia", "Malaysia", "Singapore", "Pakistan", "Nepal"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, countries);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLocation.setAdapter(adapter);

        // Load saved preferences
        String savedLocation = SharedPrefManager.getInstance(this).getLocation();
        if (!savedLocation.isEmpty()) {
            for (int i = 0; i < countries.length; i++) {
                if (countries[i].equals(savedLocation)) {
                    spinnerLocation.setSelection(i);
                    break;
                }
            }
        }

        String savedLanguage = SharedPrefManager.getInstance(this).getLanguage();
        if ("Bengali".equals(savedLanguage)) {
            radioGroupLanguage.check(R.id.radioBengali);
        } else if ("English".equals(savedLanguage)) {
            radioGroupLanguage.check(R.id.radioEnglish);
        }

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedLangId = radioGroupLanguage.getCheckedRadioButtonId();
                if (selectedLangId == -1) {
                    Toast.makeText(SelectionActivity.this, "Please select a language", Toast.LENGTH_SHORT).show();
                    return;
                }

                RadioButton selectedLang = findViewById(selectedLangId);
                String language = selectedLang.getText().toString();
                String location = spinnerLocation.getSelectedItem().toString();

                SharedPrefManager.getInstance(SelectionActivity.this).setLanguage(language);
                SharedPrefManager.getInstance(SelectionActivity.this).setLocation(location);

                startActivity(new Intent(SelectionActivity.this, LoginActivity.class));
                finish();
            }
        });
    }
}

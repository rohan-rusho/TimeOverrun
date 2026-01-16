package com.emran69.developercolorcode;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPlanned, editTextActual;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPlanned = findViewById(R.id.editTextPlanned);
        editTextActual = findViewById(R.id.editTextActual);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateOverrun();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateOverrun() {
        String plannedStr = editTextPlanned.getText().toString().trim();
        String actualStr = editTextActual.getText().toString().trim();

        if (plannedStr.isEmpty() || actualStr.isEmpty()) {
            Toast.makeText(this, "Enter both planned and actual times.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        try {
            Date planned = sdf.parse(plannedStr);
            Date actual = sdf.parse(actualStr);

            if (planned == null || actual == null) throw new ParseException("", 0);

            long deltaMillis = actual.getTime() - planned.getTime();
            // Handle next day overrun
            if (deltaMillis < 0) {
                deltaMillis += 24 * 60 * 60 * 1000;
            }

            long deltaMinutes = deltaMillis / (60 * 1000);

            if (deltaMinutes == 0) {
                resultText = "No overrun—completed exactly on planned time.";
            } else if (actual.getTime() > planned.getTime()) {
                resultText = "Time overrun: " + deltaMinutes + " minute" + (deltaMinutes == 1 ? "" : "s") + " (late)";
            } else {
                resultText = "Finished " + deltaMinutes + " minute" + (deltaMinutes == 1 ? "" : "s") + " early!";
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (ParseException e) {
            Toast.makeText(this, "Enter time in HH:mm format.", Toast.LENGTH_SHORT).show();
            resultText = "Invalid time format. Use HH:mm";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TimeOverrun Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPlanned.setText("");
        editTextActual.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
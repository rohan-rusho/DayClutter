package com.appseries.somax;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTasks, editTextMeetings;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasks = findViewById(R.id.editTextTasks);
        editTextMeetings = findViewById(R.id.editTextMeetings);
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
                calculateClutterScore();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateClutterScore() {
        String tasksStr = editTextTasks.getText().toString().trim();
        String meetingsStr = editTextMeetings.getText().toString().trim();

        if (tasksStr.isEmpty() || meetingsStr.isEmpty()) {
            Toast.makeText(this, "Enter both number of tasks and meetings.", Toast.LENGTH_SHORT).show();
            return;
        }

        int tasks, meets;
        try {
            tasks = Integer.parseInt(tasksStr);
            meets = Integer.parseInt(meetingsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tasks < 0 || meets < 0) {
            resultText = "Tasks/meetings can't be negative.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Clutter score: sum tasks + meets, then map to 1-100 (low to high clutter)
        int raw = tasks + meets * 2; // Meetings weigh 2x
        int capped = Math.min(raw, 25);
        int score = (int) (capped * 4);
        if (score > 100) score = 100;

        String label;
        if (score >= 90) label = "MAX CLUTTER";
        else if (score >= 75) label = "Very High";
        else if (score >= 60) label = "High";
        else if (score >= 40) label = "Moderate";
        else if (score >= 20) label = "Low";
        else label = "Clear";

        resultText = "Day clutter score: " + score + " (" + label + ")";
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DayClutter Result", resultText);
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
        editTextTasks.setText("");
        editTextMeetings.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
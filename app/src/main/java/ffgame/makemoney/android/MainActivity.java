package ffgame.makemoney.android;

import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private TextView textMonthA, textMonthB, textMonthCompareResult;
    private AppCompatButton btnPickMonthA, btnPickMonthB, btnCompare, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private Calendar calendarA, calendarB;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textMonthA = findViewById(R.id.textMonthA);
        textMonthB = findViewById(R.id.textMonthB);
        btnPickMonthA = findViewById(R.id.btnPickMonthA);
        btnPickMonthB = findViewById(R.id.btnPickMonthB);
        btnCompare = findViewById(R.id.btnCompareMonths);
        btnCopy = findViewById(R.id.btnCopyMonthCompare);
        btnShare = findViewById(R.id.btnShareMonthCompare);
        btnReset = findViewById(R.id.btnResetMonthCompare);
        resultCard = findViewById(R.id.resultCardMonthCompare);
        textMonthCompareResult = findViewById(R.id.textMonthCompareResult);

        // Initialize to current month
        calendarA = Calendar.getInstance();
        calendarA.set(Calendar.DAY_OF_MONTH, 1);
        calendarB = Calendar.getInstance();
        calendarB.set(Calendar.DAY_OF_MONTH, 1);

        textMonthA.setText("Pick Month A");
        textMonthB.setText("Pick Month B");
        resultCard.setVisibility(View.VISIBLE);
        textMonthCompareResult.setText("Earlier month will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnPickMonthA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMonthPicker(true);
            }
        });

        btnPickMonthB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMonthPicker(false);
            }
        });

        btnCompare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compareMonths();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void showMonthPicker(final boolean isA) {
        // Use a DatePickerDialog, only month and year are used
        Calendar cal = isA ? calendarA : calendarB;
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            String dateString = String.format("%04d-%02d", year, month + 1);
            if (isA)
                textMonthA.setText("Month A: " + dateString);
            else
                textMonthB.setText("Month B: " + dateString);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1);
        
        View dayView = dialog.getDatePicker().findViewById(getResources().getIdentifier("day", "id", "android"));
        if (dayView != null) {
            dayView.setVisibility(View.GONE);
        }
        
        dialog.show();
    }

    private void compareMonths() {
        int yearA = calendarA.get(Calendar.YEAR);
        int monthA = calendarA.get(Calendar.MONTH) + 1;
        int yearB = calendarB.get(Calendar.YEAR);
        int monthB = calendarB.get(Calendar.MONTH) + 1;

        if (yearA < yearB || (yearA == yearB && monthA < monthB)) {
            resultText = String.format("Earlier: Month A (%04d-%02d)", yearA, monthA);
        } else if (yearB < yearA || (yearA == yearB && monthB < monthA)) {
            resultText = String.format("Earlier: Month B (%04d-%02d)", yearB, monthB);
        } else {
            resultText = String.format("Both months are the same: %04d-%02d", yearA, monthA);
        }
        textMonthCompareResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MonthCompare Result", resultText);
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
        calendarA = Calendar.getInstance();
        calendarA.set(Calendar.DAY_OF_MONTH, 1);
        calendarB = Calendar.getInstance();
        calendarB.set(Calendar.DAY_OF_MONTH, 1);
        textMonthA.setText("Pick Month A");
        textMonthB.setText("Pick Month B");
        resultText = "";
        textMonthCompareResult.setText("Earlier month will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}

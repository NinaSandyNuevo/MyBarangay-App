package com.example.mybarangay;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DocumentFiling extends AppCompatActivity {

    TextInputEditText etFullName, etAge, etDocType, etDate, etPurpose, etPersonInCharge;
    MaterialButton btnCancel, btnSubmit, btnViewPending;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_filing);

        db = FirebaseFirestore.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        etDocType = findViewById(R.id.etDocType);
        etDate = findViewById(R.id.etDate);
        etPurpose = findViewById(R.id.etPurpose);
        etPersonInCharge = findViewById(R.id.etPersonInCharge);

        btnCancel = findViewById(R.id.btnCancel);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnViewPending = findViewById(R.id.btnViewPending);


        btnCancel.setOnClickListener(v -> finish());

        btnViewPending.setOnClickListener(v ->
                startActivity(new Intent(this, MemberDocumentsActivity.class))
        );

        btnSubmit.setOnClickListener(v -> showConfirmDialog());
    }


    private void showConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Submit Request")
                .setMessage("There is no turning back once submitted. Do you want to continue?")
                .setPositiveButton("Yes, Submit", (dialog, which) -> submitRequest())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitRequest() {

        String fullName = etFullName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String docType = etDocType.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String purpose = etPurpose.getText().toString().trim();
        String personInCharge = etPersonInCharge.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) ||
                TextUtils.isEmpty(age) ||
                TextUtils.isEmpty(docType) ||
                TextUtils.isEmpty(date) ||
                TextUtils.isEmpty(purpose)) {

            Toast.makeText(this, "Please complete required fields", Toast.LENGTH_SHORT).show();
            return;
        }


        setSubmittedState();

        Map<String, Object> data = new HashMap<>();
        data.put("fullName", fullName);
        data.put("age", age);
        data.put("documentType", docType);
        data.put("date", date);
        data.put("purpose", purpose);
        data.put("personInCharge", personInCharge);
        data.put("status", "Pending");
        data.put("timestamp", Timestamp.now());

        db.collection("document_filing")
                .add(data)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this, "Submitted Successfully", Toast.LENGTH_SHORT).show();

                    clearFields();

                    startActivity(new Intent(this, MemberDocumentsActivity.class));
                    finish();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();

                    resetSubmitButton(); // unlock if failed
                });
    }


    private void setSubmittedState() {
        btnSubmit.setEnabled(false);
        btnSubmit.setText("SUBMITTED");
        btnSubmit.setBackgroundTintList(
                ContextCompat.getColorStateList(this, R.color.disabled_gray)
        );
    }


    private void resetSubmitButton() {
        btnSubmit.setEnabled(true);
        btnSubmit.setText("Submit Request");
        btnSubmit.setBackgroundTintList(
                ContextCompat.getColorStateList(this, R.color.blue_dark)
        );
    }

    private void clearFields() {
        etFullName.setText("");
        etAge.setText("");
        etDocType.setText("");
        etDate.setText("");
        etPurpose.setText("");
        etPersonInCharge.setText("");
    }
}
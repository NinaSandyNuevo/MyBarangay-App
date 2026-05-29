package com.example.mybarangay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.*;

public class ApplySkills extends AppCompatActivity {

    EditText etName, etAge, etGender, etContact, etAddress, etEducation, etSkillInfo, etLicense;
    CheckBox cbMon, cbTue, cbWed, cbThu, cbFri;
    Spinner spinnerInterview;
    Button btnApply, btnViewPending, btnCancel;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_skills);


        db = FirebaseFirestore.getInstance();


        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etGender = findViewById(R.id.etGender);
        etContact = findViewById(R.id.etContact);
        etAddress = findViewById(R.id.etAddress);
        etEducation = findViewById(R.id.etEducation);
        etSkillInfo = findViewById(R.id.etSkillInfo);
        etLicense = findViewById(R.id.etLicenseNumber);

        cbMon = findViewById(R.id.cbMon); cbTue = findViewById(R.id.cbTue);
        cbWed = findViewById(R.id.cbWed); cbThu = findViewById(R.id.cbThu); cbFri = findViewById(R.id.cbFri);

        spinnerInterview = findViewById(R.id.spinnerInterview);
        btnApply = findViewById(R.id.btnApply);
        btnViewPending = findViewById(R.id.btnViewPending);
        btnCancel = findViewById(R.id.btnCancel);


        String[] time = {"Mon - 8:00 AM", "Tue - 8:00 AM", "Wed - 8:00 AM", "Thu - 8:00 AM", "Fri - 8:00 AM"};
        spinnerInterview.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, time));


        btnViewPending.setOnClickListener(v -> {
            startActivity(new Intent(this, PendingListActivity.class));
        });

        btnCancel.setOnClickListener(v -> finish());


        btnApply.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String age = etAge.getText().toString();
            String gender = etGender.getText().toString();
            String contact = etContact.getText().toString();
            String address = etAddress.getText().toString();
            String education = etEducation.getText().toString();
            String skill = etSkillInfo.getText().toString();
            String license = etLicense.getText().toString();

            List<String> workAvailability = new ArrayList<>();
            if(cbMon.isChecked()) workAvailability.add("Monday");
            if(cbTue.isChecked()) workAvailability.add("Tuesday");
            if(cbWed.isChecked()) workAvailability.add("Wednesday");
            if(cbThu.isChecked()) workAvailability.add("Thursday");
            if(cbFri.isChecked()) workAvailability.add("Friday");

            if(name.isEmpty() || contact.isEmpty()) {
                Toast.makeText(this, "Please fill in required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("name", name);
            data.put("age", age);
            data.put("gender", gender);
            data.put("contact", contact);
            data.put("address", address);
            data.put("education", education);
            data.put("skill", skill);
            data.put("license", license);
            data.put("workAvailability", workAvailability);
            data.put("interviewSchedule", spinnerInterview.getSelectedItem().toString());
            data.put("status", "Pending");
            data.put("timestamp", Timestamp.now());
            data.put("userId", getSharedPreferences("user", MODE_PRIVATE).getString("uid", ""));

            db.collection("skills_applications").add(data)
                    .addOnSuccessListener(docRef -> {
                        Toast.makeText(this, "Application Submitted!", Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}
package com.example.mybarangay;

import android.os.Bundle;
import android.text.TextUtils; // Import para sa pag-format ng listahan
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class WorkerDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_details);


        SkilledWorker worker = (SkilledWorker) getIntent().getSerializableExtra("worker_data");

        if (worker != null) {

            ((TextView) findViewById(R.id.tvDetailName)).setText(worker.getName());
            ((TextView) findViewById(R.id.tvDetailSkill)).setText(worker.getSkill());
            ((TextView) findViewById(R.id.tvDetailAge)).setText("Age: " + worker.getAge());
            ((TextView) findViewById(R.id.tvDetailAddress)).setText("Address: " + worker.getAddress());
            ((TextView) findViewById(R.id.tvDetailContact)).setText("Contact: " + worker.getContact());
            ((TextView) findViewById(R.id.tvDetailEducation)).setText("Education: " + worker.getEducation());


            List<String> availabilityList = worker.getWorkAvailability();

            if (availabilityList != null && !availabilityList.isEmpty()) {

                String displayString = TextUtils.join(", ", availabilityList);
                ((TextView) findViewById(R.id.tvDetailAvailability)).setText("Available: " + displayString);
            } else {
                ((TextView) findViewById(R.id.tvDetailAvailability)).setText("Available: Not specified");
            }
        } else {
            Toast.makeText(this, "Data error!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
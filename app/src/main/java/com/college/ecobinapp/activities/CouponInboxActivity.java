package com.college.ecobinapp.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.college.ecobinapp.R;
import com.college.ecobinapp.database.DatabaseHelper;

import java.util.List;

public class CouponInboxActivity extends AppCompatActivity {

    private ListView listViewCoupons;
    private TextView tvEmptyState;
    private DatabaseHelper dbHelper;
    private String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coupon_inbox);

        listViewCoupons = findViewById(R.id.listViewCoupons);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        dbHelper = new DatabaseHelper(this);

        // Get the logged-in user's name passed from the Dashboard
        currentUser = getIntent().getStringExtra("USERNAME");

        loadCoupons();
    }

    private void loadCoupons() {
        List<String> userCoupons = dbHelper.getCoupons(currentUser);

        if (userCoupons.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            listViewCoupons.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            listViewCoupons.setVisibility(View.VISIBLE);

            // Use our custom adapter to map the data to item_coupon.xml
            CouponAdapter adapter = new CouponAdapter(this, userCoupons);
            listViewCoupons.setAdapter(adapter);
        }

        // Tap a coupon to show a message (you could add code here to copy it to the clipboard)
        listViewCoupons.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCoupon = userCoupons.get(position);
            Toast.makeText(this, "Copied: " + selectedCoupon, Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Custom Adapter to bind the list of strings to item_coupon.xml
     */
    private class CouponAdapter extends ArrayAdapter<String> {

        public CouponAdapter(@NonNull Context context, @NonNull List<String> objects) {
            super(context, 0, objects);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            // Inflate the custom layout if it hasn't been created yet
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_coupon, parent, false);
            }

            // Get the current coupon string
            String currentCoupon = getItem(position);

            // Find the TextView in item_coupon.xml and set the text
            TextView tvCouponCode = convertView.findViewById(R.id.tvCouponCode);
            if (currentCoupon != null) {
                tvCouponCode.setText(currentCoupon);
            }

            return convertView;
        }
    }
}
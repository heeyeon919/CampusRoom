package com.example.loginactivity;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EditListingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_listing); 

        String listingId = getIntent().getStringExtra("listingId");

        WriteFragment f = new WriteFragment();
        Bundle b = new Bundle();
        b.putString("editListingId", listingId); 
        f.setArguments(b);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.edit_container, f)
                .commit();
    }
}

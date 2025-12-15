package com.example.loginactivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class FilterActivity extends AppCompatActivity {

    private RadioGroup rgContractType;
    private EditText etDepositMin, etDepositMax, etMonthlyMin, etMonthlyMax;
    private CheckBox cbPetOnly, cbElevOnly, cbRooftopOnly, cbDuplexOnly, cbHasukOnly, cbAbove3FOnly;

    private ImageView btnBack;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        btnBack = findViewById(R.id.btnBack);
        btnBack.setClickable(true);
        btnBack.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        rgContractType = findViewById(R.id.rgContractTypeFilter);
        etDepositMin = findViewById(R.id.etDepositMin);
        etDepositMax = findViewById(R.id.etDepositMax);
        etMonthlyMin = findViewById(R.id.etMonthlyMin);
        etMonthlyMax = findViewById(R.id.etMonthlyMax);
        cbPetOnly = findViewById(R.id.cbPetOnly);
        cbElevOnly = findViewById(R.id.cbElevOnly);
        cbRooftopOnly = findViewById(R.id.cbRooftopOnly);
        cbDuplexOnly = findViewById(R.id.cbDuplexOnly);
        cbHasukOnly = findViewById(R.id.cbHasukOnly);
        cbAbove3FOnly = findViewById(R.id.cbAbove3FOnly);

        Button btnReset = findViewById(R.id.btnReset);
        Button btnApply = findViewById(R.id.btnApply);

        // 기존 필터가 있으면 불러오기
        FilterCriteria current =
                (FilterCriteria) getIntent().getSerializableExtra("currentFilter");
        if (current != null) {
            restoreFromCriteria(current);
        } else {
            // 기본은 "전체"
            ((RadioButton) findViewById(R.id.rbContractAll)).setChecked(true);
        }

        btnReset.setOnClickListener(v -> {
            rgContractType.check(R.id.rbContractAll);
            etDepositMin.setText("");
            etDepositMax.setText("");
            etMonthlyMin.setText("");
            etMonthlyMax.setText("");
            cbPetOnly.setChecked(false);
            cbElevOnly.setChecked(false);
            cbRooftopOnly.setChecked(false);
            cbDuplexOnly.setChecked(false);
            cbHasukOnly.setChecked(false);
            cbAbove3FOnly.setChecked(false);
        });

        btnApply.setOnClickListener(v -> {
            FilterCriteria f = buildCriteria();
            Intent result = new Intent();
            result.putExtra("filter", f);
            setResult(RESULT_OK, result);
            finish();
        });


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                setResult(RESULT_CANCELED);
                finish();
            }
        });


    }

    private FilterCriteria buildCriteria() {
        FilterCriteria f = new FilterCriteria();

        int checkedId = rgContractType.getCheckedRadioButtonId();
        if (checkedId == R.id.rbContractAll) {
            f.contractType = null; // 전체 = 필터 X
        } else if (checkedId != -1) {
            RadioButton rb = findViewById(checkedId);
            f.contractType = rb.getText().toString();
        }

        f.minDeposit = parseIntOrNull(etDepositMin.getText().toString());
        f.maxDeposit = parseIntOrNull(etDepositMax.getText().toString());
        f.minMonthly = parseIntOrNull(etMonthlyMin.getText().toString());
        f.maxMonthly = parseIntOrNull(etMonthlyMax.getText().toString());

        f.petOnly = cbPetOnly.isChecked();
        f.elevatorOnly = cbElevOnly.isChecked();
        f.rooftopOnly = cbRooftopOnly.isChecked();
        f.duplexOnly = cbDuplexOnly.isChecked();
        f.hasukOnly = cbHasukOnly.isChecked();
        f.above3FOnly = cbAbove3FOnly.isChecked();

        return f;
    }

    private void restoreFromCriteria(FilterCriteria f) {
        if (f.contractType == null || "전체".equals(f.contractType)) {
            rgContractType.check(R.id.rbContractAll);
        } else {
            if ("월세".equals(f.contractType)) rgContractType.check(R.id.rbContractMonthly);
            else if ("전세".equals(f.contractType)) rgContractType.check(R.id.rbContractJeonse);
            else if ("단기".equals(f.contractType)) rgContractType.check(R.id.rbContractShort);
            else if ("연세".equals(f.contractType)) rgContractType.check(R.id.rbContractYearly);
        }

        if (f.minDeposit != null) etDepositMin.setText(String.valueOf(f.minDeposit));
        if (f.maxDeposit != null) etDepositMax.setText(String.valueOf(f.maxDeposit));
        if (f.minMonthly != null) etMonthlyMin.setText(String.valueOf(f.minMonthly));
        if (f.maxMonthly != null) etMonthlyMax.setText(String.valueOf(f.maxMonthly));

        cbPetOnly.setChecked(f.petOnly);
        cbElevOnly.setChecked(f.elevatorOnly);
        cbRooftopOnly.setChecked(f.rooftopOnly);
        cbDuplexOnly.setChecked(f.duplexOnly);
        cbHasukOnly.setChecked(f.hasukOnly);
        cbAbove3FOnly.setChecked(f.above3FOnly);
    }

    private Integer parseIntOrNull(String s) {
        if (TextUtils.isEmpty(s)) return null;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

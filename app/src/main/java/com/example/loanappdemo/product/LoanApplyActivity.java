package com.example.loanappdemo.product;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.model.LoanApplication;
import com.example.loanappdemo.model.LoanProduct;

import java.util.Locale;

public class LoanApplyActivity extends AppCompatActivity {

    private static final String TAG = "LoanApplyActivity";
    private static final String TAG_PERF = "PERF_TEST";

    // TODO: 待与王悦涵对齐登录态 SharedPreferences 文件名与 key，以及用户冻结/实名校验逻辑
    private static final String PREFS_NAME = "user_info";
    private static final String KEY_USER_ID = "current_user_id";
    private static final String FALLBACK_USER_ID = "U_DEMO_001";

    private ApplicationDao applicationDao;
    private LoanProduct currentProduct;
    private String currentUserId;

    private EditText etAmount;
    private EditText etTerm;
    private TextView tvError;
    private Button btnSubmit;
    private boolean isSubmitting = false;

    public static void start(Context context, LoanProduct product, String userId) {
        if (context == null || product == null) {
            return;
        }
        Intent intent = new Intent(context, LoanApplyActivity.class);
        ProductDetailActivity.putProductExtras(intent, product, userId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_apply);

        currentProduct = ProductDetailActivity.extractProductFromIntent(getIntent());
        if (currentProduct == null) {
            Toast.makeText(this, "产品信息异常，请重新选择产品", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUserId = resolveCurrentUserId();
        applicationDao = new ApplicationDao(this);

        TextView tvSummary = findViewById(R.id.la_tv_product_summary);
        etAmount = findViewById(R.id.la_et_amount);
        etTerm = findViewById(R.id.la_et_term);
        tvError = findViewById(R.id.la_tv_error);
        btnSubmit = findViewById(R.id.la_btn_submit);
        Button btnBack = findViewById(R.id.la_btn_back);

        String displayName = currentProduct.getProductName() != null ? currentProduct.getProductName() : "未命名产品";
        tvSummary.setText(String.format(Locale.CHINA,
                "产品：%s（%s）\n可借额度：%.2f ～ %.2f 元\n参考利率：%.2f%% | 期限上限：%d 个月",
                displayName,
                currentProduct.getProductId(),
                currentProduct.getMinAmount(),
                currentProduct.getMaxAmount(),
                currentProduct.getInterestRate() * 100,
                currentProduct.getTerm()));

        if (currentProduct.getTerm() > 0) {
            etTerm.setText(String.valueOf(currentProduct.getTerm()));
        }

        btnSubmit.setOnClickListener(v -> handleSubmit());
        btnBack.setOnClickListener(v -> finish());
    }

    private void handleSubmit() {
        if (isSubmitting) {
            return;
        }
        clearError();

        String amountStr = etAmount.getText() != null ? etAmount.getText().toString() : "";
        String termStr = etTerm.getText() != null ? etTerm.getText().toString() : "";

        LoanApplyValidator.ValidationResult result = LoanApplyValidator.validateApplyForm(
                currentUserId, currentProduct, amountStr, termStr
        );
        if (!result.isValid()) {
            showError(result.getMessage());
            return;
        }

        double amount = Double.parseDouble(amountStr.trim());
        int term = Integer.parseInt(termStr.trim());

        isSubmitting = true;
        btnSubmit.setEnabled(false);

        LoanApplication app = LoanApplyValidator.buildApplication(
                currentUserId, currentProduct.getProductId(), amount, term
        );

        boolean success;
        try {
            long startNs = System.nanoTime();
            success = applicationDao.addApplication(app);
            double costMs = (System.nanoTime() - startNs) / 1_000_000.0;
            Log.i(TAG_PERF, String.format(Locale.CHINA, "借款申请提交耗时: %.3f ms, result=%b", costMs, success));
        } catch (Exception e) {
            Log.e(TAG, "提交借款申请发生异常", e);
            isSubmitting = false;
            btnSubmit.setEnabled(true);
            showError("提交失败，数据库异常，请稍后重试");
            return;
        }

        if (success) {
            onApplySuccess(app);
        } else {
            isSubmitting = false;
            btnSubmit.setEnabled(true);
            showError("提交失败，请勿重复提交或稍后重试");
        }
    }

    private void onApplySuccess(LoanApplication app) {
        clearError();
        String message = String.format(Locale.CHINA,
                "申请编号：%s\n申请产品：%s\n申请金额：%.2f 元\n申请期限：%d 个月\n当前状态：%s",
                app.getApplyId(),
                app.getProductId(),
                app.getApplyAmount(),
                app.getApplyTerm(),
                LoanApplyValidator.DEFAULT_APPLY_STATUS);

        new AlertDialog.Builder(this)
                .setTitle("借款申请提交成功")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("确定", (dialog, which) -> {
                    // TODO: 合并王梓萌的申请列表页（MyApplicationsActivity）后，可在此跳转并传入 app.getApplyId()
                    finish();
                })
                .show();
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void clearError() {
        tvError.setText("");
        tvError.setVisibility(View.GONE);
    }

    private String resolveCurrentUserId() {
        String fromIntent = getIntent().getStringExtra(ProductDetailActivity.EXTRA_USER_ID);
        if (fromIntent != null && !fromIntent.trim().isEmpty()) {
            return fromIntent.trim();
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String fromPrefs = prefs.getString(KEY_USER_ID, null);
        if (fromPrefs != null && !fromPrefs.trim().isEmpty()) {
            return fromPrefs.trim();
        }
        return FALLBACK_USER_ID;
    }
}

package com.example.loanappdemo.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.model.LoanProduct;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_PRODUCT_NAME = "extra_product_name";
    public static final String EXTRA_MIN_AMOUNT = "extra_min_amount";
    public static final String EXTRA_MAX_AMOUNT = "extra_max_amount";
    public static final String EXTRA_INTEREST_RATE = "extra_interest_rate";
    public static final String EXTRA_TERM = "extra_term";
    public static final String EXTRA_STATUS = "extra_status";

    private LoanProduct currentProduct;
    private String currentUserId;

    public static void start(Context context, LoanProduct product, String userId) {
        if (context == null || product == null) {
            return;
        }
        Intent intent = new Intent(context, ProductDetailActivity.class);
        putProductExtras(intent, product, userId);
        context.startActivity(intent);
    }

    public static void putProductExtras(Intent intent, LoanProduct product, String userId) {
        if (userId != null) {
            intent.putExtra(EXTRA_USER_ID, userId);
        }
        intent.putExtra(EXTRA_PRODUCT_ID, product.getProductId());
        intent.putExtra(EXTRA_PRODUCT_NAME, product.getProductName());
        intent.putExtra(EXTRA_MIN_AMOUNT, product.getMinAmount());
        intent.putExtra(EXTRA_MAX_AMOUNT, product.getMaxAmount());
        intent.putExtra(EXTRA_INTEREST_RATE, product.getInterestRate());
        intent.putExtra(EXTRA_TERM, product.getTerm());
        intent.putExtra(EXTRA_STATUS, product.getStatus());
    }

    public static LoanProduct extractProductFromIntent(Intent intent) {
        if (intent == null) {
            return null;
        }
        String productId = intent.getStringExtra(EXTRA_PRODUCT_ID);
        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }
        LoanProduct product = new LoanProduct();
        product.setProductId(productId);
        product.setProductName(intent.getStringExtra(EXTRA_PRODUCT_NAME));
        product.setMinAmount(intent.getDoubleExtra(EXTRA_MIN_AMOUNT, 0.0));
        product.setMaxAmount(intent.getDoubleExtra(EXTRA_MAX_AMOUNT, 0.0));
        product.setInterestRate(intent.getDoubleExtra(EXTRA_INTEREST_RATE, 0.0));
        product.setTerm(intent.getIntExtra(EXTRA_TERM, 0));
        product.setStatus(intent.getIntExtra(EXTRA_STATUS, 0));
        return product;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        currentProduct = extractProductFromIntent(getIntent());
        currentUserId = getIntent().getStringExtra(EXTRA_USER_ID);

        if (currentProduct == null) {
            Toast.makeText(this, "产品信息异常，无法查看详情", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvProductId = findViewById(R.id.pd_tv_product_id);
        TextView tvProductName = findViewById(R.id.pd_tv_product_name);
        TextView tvAmountRange = findViewById(R.id.pd_tv_amount_range);
        TextView tvInterestRate = findViewById(R.id.pd_tv_interest_rate);
        TextView tvTerm = findViewById(R.id.pd_tv_term);
        Button btnApply = findViewById(R.id.pd_btn_apply);
        Button btnBack = findViewById(R.id.pd_btn_back);

        String displayName = currentProduct.getProductName() != null ? currentProduct.getProductName() : "未命名产品";
        tvProductId.setText(String.format(Locale.CHINA, "产品编号：%s", currentProduct.getProductId()));
        tvProductName.setText(displayName);
        tvAmountRange.setText(String.format(Locale.CHINA, "可借额度：%.2f ～ %.2f 元",
                currentProduct.getMinAmount(), currentProduct.getMaxAmount()));
        tvInterestRate.setText(String.format(Locale.CHINA, "参考利率：%.2f%%",
                currentProduct.getInterestRate() * 100));
        tvTerm.setText(String.format(Locale.CHINA, "支持期限：1 ～ %d 个月", currentProduct.getTerm()));

        btnApply.setOnClickListener(v ->
                LoanApplyActivity.start(ProductDetailActivity.this, currentProduct, currentUserId)
        );
        btnBack.setOnClickListener(v -> finish());
    }
}

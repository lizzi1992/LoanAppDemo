package com.example.loanappdemo.product;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.dao.ProductDao;
import com.example.loanappdemo.model.LoanProduct;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LoanProductActivity extends AppCompatActivity {

    private static final String TAG = "LoanProductActivity";
    private static final String TAG_PERF = "PERF_TEST";

    // TODO: 待与王悦涵对齐登录态 SharedPreferences 文件名与 key
    private static final String PREFS_NAME = "user_info";
    private static final String KEY_USER_ID = "current_user_id";
    private static final String FALLBACK_USER_ID = "U_DEMO_001";

    private ProductDao productDao;
    private ProductAdapter adapter;
    private ListView listView;
    private TextView tvEmpty;
    private String currentUserId;

    // 预留给 MainActivity 的标准入口
    public static void start(Context context, String userId) {
        if (context == null) {
            return;
        }
        Intent intent = new Intent(context, LoanProductActivity.class);
        if (userId != null) {
            intent.putExtra(ProductDetailActivity.EXTRA_USER_ID, userId);
        }
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_product);

        currentUserId = resolveCurrentUserId();
        productDao = new ProductDao(this);

        listView = findViewById(R.id.lp_list_view);
        tvEmpty = findViewById(R.id.lp_tv_empty);
        Button btnRefresh = findViewById(R.id.lp_btn_refresh);

        adapter = new ProductAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            LoanProduct selected = adapter.getItem(position);
            ProductDetailActivity.start(LoanProductActivity.this, selected, currentUserId);
        });

        btnRefresh.setOnClickListener(v -> loadProducts());

        loadProducts();
    }

    private void loadProducts() {
        try {
            long startNs = System.nanoTime();
            List<LoanProduct> products = productDao.getAvailableProducts();
            double costMs = (System.nanoTime() - startNs) / 1_000_000.0;

            int count = products != null ? products.size() : 0;
            Log.i(TAG_PERF, String.format(Locale.CHINA, "产品列表加载耗时: %.3f ms, 数量: %d", costMs, count));

            adapter.updateData(products);
            if (count == 0) {
                listView.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                listView.setVisibility(View.VISIBLE);
                tvEmpty.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "加载贷款产品列表失败", e);
            Toast.makeText(this, "加载产品列表失败，请稍后重试", Toast.LENGTH_SHORT).show();
        }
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
        // TODO: 接入王悦涵用户模块后，未登录时应跳转登录页而非使用兜底测试 ID
        return FALLBACK_USER_ID;
    }
}

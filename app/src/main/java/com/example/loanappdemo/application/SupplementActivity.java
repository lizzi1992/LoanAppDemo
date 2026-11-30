
package com.example.loanappdemo.application;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.model.LoanApplication;

import java.util.List;
import java.util.Locale;

public class SupplementActivity extends AppCompatActivity {

    private String userId;
    private String applyId;

    private ApplicationDao applicationDao;
    private LoanApplication currentApplication;

    private TextView tvApplyId;
    private TextView tvAmount;
    private TextView tvStatus;

    private EditText etSupplement;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supplement);

        // 1. 初始化界面控件
        initViews();

        // 2. 初始化DAO对象
        applicationDao = new ApplicationDao(this);

        // 3. 获取上一页面传递的参数
        userId = getIntent().getStringExtra("userId");
        applyId = getIntent().getStringExtra("applyId");

        // 4. 检查参数
        if (userId == null || userId.isEmpty()
                || applyId == null || applyId.isEmpty()) {

            Toast.makeText(this,
                    "申请信息不完整",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        // 5. 查询申请信息
        loadApplication();

        // 6. 设置提交按钮的点击事件
        btnSubmit.setOnClickListener(v ->
                submitSupplement()
        );
    }

    // 初始化界面控件
    private void initViews() {

        tvApplyId = findViewById(R.id.tvApplyId);
        tvAmount = findViewById(R.id.tvAmount);
        tvStatus = findViewById(R.id.tvStatus);

        etSupplement = findViewById(R.id.etSupplement);
        btnSubmit = findViewById(R.id.btnSubmit);

        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnSubmit.setEnabled(false);
    }

    // 查询当前用户的指定申请
    private LoanApplication findApplication() {

        List<LoanApplication> applications =
                applicationDao.getApplicationsByUserId(userId);

        if (applications != null) {

            for (LoanApplication app : applications) {

                if (applyId.equals(app.getApplyId())) {
                    return app;
                }
            }
        }

        return null;
    }

    // 加载申请信息
    private void loadApplication() {

        btnSubmit.setEnabled(false);

        try {

            currentApplication = findApplication();

            if (currentApplication == null) {

                Toast.makeText(this,
                        "未找到对应申请",
                        Toast.LENGTH_SHORT).show();

                finish();
                return;
            }

            tvApplyId.setText(
                    "申请编号："
                            + currentApplication.getApplyId()
            );

            tvAmount.setText(
                    String.format(
                            Locale.CHINA,
                            "申请金额：¥%,.2f",
                            currentApplication.getApplyAmount()
                    )
            );

            tvStatus.setText(
                    "当前状态："
                            + currentApplication.getStatus()
            );

            // 只有退回补充状态才允许操作
            if (!"退回补充".equals(
                    currentApplication.getStatus())) {

                Toast.makeText(this,
                        "当前申请不允许补充资料",
                        Toast.LENGTH_SHORT).show();

                etSupplement.setEnabled(false);
                return;
            }

            btnSubmit.setEnabled(true);

        } catch (Exception e) {

            Log.e("APP_SUPPLEMENT",
                    "申请信息查询失败", e);

            Toast.makeText(this,
                    "申请信息加载失败",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // 补充资料提交前校验
    private void submitSupplement() {

        // 获取用户输入的补充资料
        String supplement = etSupplement
                .getText()
                .toString()
                .trim();

        // 检查输入是否为空
        if (supplement.isEmpty()) {

            etSupplement.setError("请输入补充资料");

            etSupplement.requestFocus();

            return;
        }

        try {

            // 提交前重新查询申请状态
            currentApplication = findApplication();

            if (currentApplication == null) {

                Toast.makeText(this,
                        "申请不存在",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            if (!"退回补充".equals(
                    currentApplication.getStatus())) {

                Toast.makeText(this,
                        "申请状态已变化，无法提交",
                        Toast.LENGTH_SHORT).show();

                btnSubmit.setEnabled(false);
                return;
            }

            // 当前仅完成输入和状态校验
            // 后续在此处接入正式的补充资料DAO接口

            Log.d("APP_SUPPLEMENT",
                    "补充资料输入及状态校验通过");

            Toast.makeText(this,
                    "校验通过，补充资料保存接口待对接",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {

            Log.e("APP_SUPPLEMENT",
                    "补充资料处理失败", e);

            Toast.makeText(this,
                    "操作失败，请稍后重试",
                    Toast.LENGTH_SHORT).show();
        }
    }
}

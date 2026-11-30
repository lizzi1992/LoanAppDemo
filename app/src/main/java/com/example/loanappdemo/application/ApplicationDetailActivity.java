
package com.example.loanappdemo.application;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.model.LoanApplication;

import java.util.List;
import java.util.Locale;

public class ApplicationDetailActivity extends AppCompatActivity {

    private String userId;
    private String applyId;

    private ApplicationDao applicationDao;

    private TextView tvCurrentStatus;
    private TextView tvStatusDescription;
    private TextView tvApplyId;
    private TextView tvProductId;
    private TextView tvApplyAmount;
    private TextView tvApplyTerm;
    private TextView tvApplyTime;
    private TextView tvProgress;

    private Button btnSupplement;
    private Button btnContract;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_detail);

        // 1. 绑定界面控件
        initViews();

        // 2. 初始化DAO对象
        applicationDao = new ApplicationDao(this);

        // 3. 接收上一页面传递的参数
        userId = getIntent().getStringExtra("userId");
        applyId = getIntent().getStringExtra("applyId");

        // 4. 检查参数是否有效
        if (userId == null || userId.isEmpty()
                || applyId == null || applyId.isEmpty()) {

            Toast.makeText(this,
                    "申请信息不完整",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!isFinishing()) {
            loadApplicationDetail();
        }
    }

    // 初始化界面控件
    private void initViews() {

        tvCurrentStatus =
                findViewById(R.id.tvCurrentStatus);

        tvStatusDescription =
                findViewById(R.id.tvStatusDescription);

        tvApplyId = findViewById(R.id.tvApplyId);
        tvProductId = findViewById(R.id.tvProductId);
        tvApplyAmount = findViewById(R.id.tvApplyAmount);
        tvApplyTerm = findViewById(R.id.tvApplyTerm);
        tvApplyTime = findViewById(R.id.tvApplyTime);
        tvProgress = findViewById(R.id.tvProgress);

        btnSupplement = findViewById(R.id.btnSupplement);
        btnContract = findViewById(R.id.btnContract);

        Button btnBack = findViewById(R.id.btnBack);

        // 返回申请列表
        btnBack.setOnClickListener(v -> finish());
    }

    // 查询指定申请的详细信息
    private void loadApplicationDetail() {

        try {

            List<LoanApplication> applications =
                    applicationDao.getApplicationsByUserId(userId);

            LoanApplication targetApplication = null;

            // 遍历当前用户的全部申请
            if (applications != null) {

                for (LoanApplication app : applications) {

                    // 匹配指定申请编号
                    if (applyId.equals(app.getApplyId())) {

                        targetApplication = app;
                        break;
                    }
                }
            }

            // 没有找到对应申请
            if (targetApplication == null) {

                Toast.makeText(this,
                        "未找到对应的借款申请",
                        Toast.LENGTH_SHORT).show();

                finish();
                return;
            }

            // 展示申请详细信息
            displayApplication(targetApplication);

            Log.d("APP_DETAIL",
                    "申请详情加载成功：" + applyId);

        } catch (Exception e) {

            Log.e("APP_DETAIL", "申请详情查询失败", e);

            Toast.makeText(this,
                    "申请详情加载失败",
                    Toast.LENGTH_SHORT).show();

            finish();
        }
    }

    // 将申请对象中的数据展示到页面
    private void displayApplication(LoanApplication app) {

        tvApplyId.setText(
                "申请编号：" + app.getApplyId()
        );

        tvProductId.setText(
                "产品编号：" + app.getProductId()
        );

        tvApplyAmount.setText(
                String.format(
                        Locale.CHINA,
                        "申请金额：¥%,.2f",
                        app.getApplyAmount()
                )
        );

        tvApplyTerm.setText(
                "借款期限：" + app.getApplyTerm() + "个月"
        );

        tvApplyTime.setText(
                "申请时间：" + app.getApplyTime()
        );

        // 根据审批状态更新页面
        updateStatusUI(app.getStatus());
    }

    // 根据不同审批状态更新界面
    private void updateStatusUI(String status) {

        // 首先隐藏两个业务操作按钮
        btnSupplement.setVisibility(View.GONE);
        btnContract.setVisibility(View.GONE);

        if (status == null) {
            status = "未知状态";
        }

        tvCurrentStatus.setText(status);

        switch (status) {

            case "待审核":

                tvCurrentStatus.setTextColor(
                        Color.parseColor("#D98E04")
                );

                tvStatusDescription.setText(
                        "您的申请已提交，请等待审核结果"
                );

                tvProgress.setText(
                        "✓ 已提交借款申请\n"
                                + "● 等待审批结果"
                );

                break;

            case "已通过":

                tvCurrentStatus.setTextColor(
                        Color.parseColor("#16803C")
                );

                tvStatusDescription.setText(
                        "您的申请已通过审核，可查询合同信息"
                );

                tvProgress.setText(
                        "✓ 已提交借款申请\n"
                                + "✓ 审批完成：已通过\n"
                                + "● 后续合同流程"
                );

                btnContract.setVisibility(View.VISIBLE);

                break;

            case "退回补充":

                tvCurrentStatus.setTextColor(
                        Color.parseColor("#E67E22")
                );

                tvStatusDescription.setText(
                        "请补充申请资料后重新提交"
                );

                tvProgress.setText(
                        "✓ 已提交借款申请\n"
                                + "✓ 审核反馈\n"
                                + "● 等待补充资料"
                );

                btnSupplement.setVisibility(View.VISIBLE);

                break;

            case "已拒绝":

                tvCurrentStatus.setTextColor(
                        Color.parseColor("#D32F2F")
                );

                tvStatusDescription.setText(
                        "您的借款申请未通过审核"
                );

                tvProgress.setText(
                        "✓ 已提交借款申请\n"
                                + "× 审批完成：已拒绝"
                );

                break;

            default:

                tvCurrentStatus.setTextColor(
                        Color.parseColor("#666666")
                );

                tvStatusDescription.setText(
                        "当前申请状态暂无法识别"
                );

                tvProgress.setText("暂无可展示的进度");

                break;
        }

        btnSupplement.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    SupplementActivity.class
            );

            intent.putExtra("userId", userId);
            intent.putExtra("applyId", applyId);

            startActivity(intent);
        });

        // 查看合同按钮：后续实现页面跳转
        btnContract.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    ContractActivity.class
            );

            intent.putExtra("userId", userId);
            intent.putExtra("applyId", applyId);

            startActivity(intent);
        });
    }
}

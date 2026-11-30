
package com.example.loanappdemo.application;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.dao.ContractDao;
import com.example.loanappdemo.model.Contract;
import com.example.loanappdemo.model.LoanApplication;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ContractActivity extends AppCompatActivity {

    private static final String TAG = "APP_CONTRACT";

    private String userId;
    private String applyId;

    private ApplicationDao applicationDao;
    private ContractDao contractDao;

    private Contract currentContract;

    private TextView tvContractStatus;
    private TextView tvContractId;
    private TextView tvContractApplyId;
    private TextView tvContractAmount;
    private TextView tvSignTime;
    private TextView tvContractHint;

    private CheckBox cbAgree;
    private Button btnSign;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contract);

        // 1. 初始化界面控件
        initViews();

        // 2. 初始化DAO对象
        applicationDao = new ApplicationDao(this);
        contractDao = new ContractDao(this);

        // 3. 接收申请详情页面传递的参数
        userId = getIntent().getStringExtra("userId");
        applyId = getIntent().getStringExtra("applyId");

        // 4. 检查参数
        if (userId == null || userId.isEmpty()
                || applyId == null || applyId.isEmpty()) {

            Toast.makeText(this,
                    "合同查询参数不完整",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!isFinishing()) {
            loadContract();
        }
    }

    // 初始化界面控件
    private void initViews() {

        tvContractStatus =
                findViewById(R.id.tvContractStatus);

        tvContractId =
                findViewById(R.id.tvContractId);

        tvContractApplyId =
                findViewById(R.id.tvContractApplyId);

        tvContractAmount =
                findViewById(R.id.tvContractAmount);

        tvSignTime =
                findViewById(R.id.tvSignTime);

        tvContractHint =
                findViewById(R.id.tvContractHint);

        cbAgree = findViewById(R.id.cbAgree);
        btnSign = findViewById(R.id.btnSign);

        Button btnBack =
                findViewById(R.id.btnContractBack);

        btnBack.setOnClickListener(v -> finish());

        // 监听复选框状态变化
        cbAgree.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    btnSign.setEnabled(
                            isChecked
                                    && currentContract != null
                                    && currentContract.getStatus() == 0
                    );
                }
        );

        // 点击签约按钮
        btnSign.setOnClickListener(v ->
                confirmSign()
        );
    }

    // 查询属于当前用户的申请
    private LoanApplication findApplication() {

        List<LoanApplication> apps =
                applicationDao.getApplicationsByUserId(userId);

        if (apps != null) {

            for (LoanApplication app : apps) {

                if (applyId.equals(app.getApplyId())) {
                    return app;
                }
            }
        }

        return null;
    }

    // 查询并展示合同
    private void loadContract() {

        currentContract = null;

        cbAgree.setChecked(false);
        cbAgree.setEnabled(false);
        btnSign.setEnabled(false);

        tvContractId.setText("");
        tvContractApplyId.setText("");
        tvContractAmount.setText("");
        tvSignTime.setText("");

        try {

            // 先检查申请归属及审批状态
            LoanApplication app = findApplication();

            if (app == null
                    || !"已通过".equals(app.getStatus())) {

                tvContractStatus.setText("无法查看合同");

                tvContractStatus.setTextColor(
                        Color.parseColor("#D32F2F")
                );

                tvContractHint.setText(
                        "申请不存在或尚未通过审核"
                );

                return;
            }

            // 调用合同查询接口
            currentContract =
                    contractDao.getContractByApplyId(applyId);

            // 合同尚未生成
            if (currentContract == null) {

                tvContractStatus.setText("合同尚未生成");

                tvContractStatus.setTextColor(
                        Color.parseColor("#D98E04")
                );

                tvContractHint.setText(
                        "请等待系统生成合同"
                );

                return;
            }

            // 展示合同信息
            displayContract(currentContract);

            Log.d(TAG, "合同查询成功");

        } catch (Exception e) {

            currentContract = null;

            cbAgree.setEnabled(false);
            btnSign.setEnabled(false);

            tvContractStatus.setText("合同加载失败");

            tvContractStatus.setTextColor(
                    Color.parseColor("#D32F2F")
            );

            tvContractHint.setText(
                    "请稍后重新查询"
            );

            Log.e(TAG, "合同查询失败", e);
        }
    }

    // 展示合同基本信息
    private void displayContract(Contract contract) {

        tvContractId.setText(
                "合同编号：" + contract.getContractId()
        );

        tvContractApplyId.setText(
                "申请编号：" + contract.getApplyId()
        );

        tvContractAmount.setText(
                String.format(
                        Locale.CHINA,
                        "¥%,.2f",
                        contract.getContractAmount()
                )
        );

        String signTime = contract.getSignTime();

        // 判断合同是否已经签约
        if (contract.getStatus() == 0) {

            tvContractStatus.setText("未签约");

            tvContractStatus.setTextColor(
                    Color.parseColor("#D98E04")
            );

            tvSignTime.setText(
                    "签约时间：尚未签约"
            );

            cbAgree.setEnabled(true);

            btnSign.setText("确认签约");

            btnSign.setEnabled(cbAgree.isChecked());

            tvContractHint.setText(
                    "请确认合同信息后进行模拟签约"
            );

        } else if (contract.getStatus() == 1) {

            tvContractStatus.setText("已签约");

            tvContractStatus.setTextColor(
                    Color.parseColor("#16803C")
            );

            tvSignTime.setText(
                    "签约时间："
                            + (signTime == null
                            || signTime.isEmpty()
                            ? "未记录" : signTime)
            );

            cbAgree.setEnabled(false);

            btnSign.setEnabled(false);
            btnSign.setText("已完成签约");

            tvContractHint.setText(
                    "合同已签约，不允许重复签约"
            );

        } else {

            tvContractStatus.setText("未知状态");

            tvContractStatus.setTextColor(
                    Color.parseColor("#666666")
            );

            tvSignTime.setText("签约时间：未知");

            cbAgree.setEnabled(false);
            btnSign.setEnabled(false);

            tvContractHint.setText(
                    "合同状态异常，暂时无法签约"
            );
        }
    }

    // 签约前进行二次确认
    private void confirmSign() {

        if (currentContract == null
                || currentContract.getStatus() != 0
                || !cbAgree.isChecked()) {

            Toast.makeText(this,
                    "当前不满足签约条件",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("确认模拟签约")
                .setMessage("确定要确认本次模拟合同吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("确认",
                        (dialog, which) -> signContract())
                .show();
    }

    // 调用数据库签约接口
    private void signContract() {

        btnSign.setEnabled(false);

        try {

            // 签约前重新检查申请
            LoanApplication app = findApplication();

            if (app == null
                    || !"已通过".equals(app.getStatus())
                    || !cbAgree.isChecked()) {

                Toast.makeText(this,
                        "当前不满足签约条件",
                        Toast.LENGTH_SHORT).show();

                loadContract();
                return;
            }

            // 重新查询合同，避免使用过期状态
            Contract latestContract =
                    contractDao.getContractByApplyId(applyId);

            if (latestContract == null
                    || latestContract.getStatus() != 0
                    || currentContract == null
                    || !currentContract.getContractId().equals(
                    latestContract.getContractId())) {

                Toast.makeText(this,
                        "合同状态或信息已变化，请重新确认",
                        Toast.LENGTH_SHORT).show();

                loadContract();
                return;
            }

            // 获取当前签约时间
            String signTime = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            // 调用李同学提供的签约接口
            boolean success = contractDao.signContract(
                    latestContract.getContractId(),
                    signTime
            );

            Log.d(TAG, "模拟签约结果：" + success);

            if (success) {

                Toast.makeText(this,
                        "模拟签约成功",
                        Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(this,
                        "签约失败或合同已经签约",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {

            Log.e(TAG, "模拟签约失败", e);

            Toast.makeText(this,
                    "签约操作失败",
                    Toast.LENGTH_SHORT).show();

        } finally {

            // 无论结果如何，重新读取数据库
            loadContract();
        }
    }
}

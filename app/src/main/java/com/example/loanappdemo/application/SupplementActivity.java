package com.example.loanappdemo.application;

import android.os.Bundle;
import android.util.Log;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.loanappdemo.R;
import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.dao.SupplementDao;
import com.example.loanappdemo.model.LoanApplication;
import com.example.loanappdemo.model.Supplement;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class SupplementActivity extends AppCompatActivity {

    private String userId;
    private String applyId;

    private TextView tvApplyId;
    private TextView tvAmount;
    private TextView tvStatus;

    private EditText etSupplement;

    private Button btnSubmit;
    private Button btnBack;

    private ApplicationDao applicationDao;
    private SupplementDao supplementDao;

    // 是否允许补充资料
    private boolean canSupplement = false;

    // 是否正在提交
    private boolean isSubmitting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_supplement);

        // 1. 获取上一个页面传递过来的信息
        userId = getIntent().getStringExtra("userId");
        applyId = getIntent().getStringExtra("applyId");

        // 2. 初始化数据访问对象
        applicationDao = new ApplicationDao(this);
        supplementDao = new SupplementDao(this);

        // 3. 绑定页面控件
        tvApplyId = findViewById(R.id.tvApplyId);
        tvAmount = findViewById(R.id.tvAmount);
        tvStatus = findViewById(R.id.tvStatus);

        etSupplement = findViewById(R.id.etSupplement);
        btnSubmit = findViewById(R.id.btnSubmit);

        // 绑定返回详情按钮
        btnBack = findViewById(R.id.btnBack);

        // 4. 设置返回按钮点击事件
        btnBack.setOnClickListener(v -> finish());

        // 5. 默认禁止提交
        btnSubmit.setEnabled(false);

        // 6. 检查传入参数
        if (userId == null || userId.isEmpty()
                || applyId == null || applyId.isEmpty()) {

            Toast.makeText(
                    this,
                    "申请信息不完整",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // 7. 监听输入框内容
        etSupplement.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        refreshSubmitButton();
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s) {
                    }
                }
        );

        // 8. 加载申请信息
        loadApplication();

        // 9. 设置提交按钮点击事件
        btnSubmit.setOnClickListener(
                v -> submitSupplement()
        );
    }

    // 根据申请编号查询申请，同时验证用户归属
    private LoanApplication findApplication() {

        LoanApplication app =
                applicationDao.getApplicationById(applyId);

        if (app == null
                || userId == null
                || !userId.equals(app.getUserId())) {

            return null;
        }

        return app;
    }

    // 加载借款申请信息
    private void loadApplication() {

        try {

            LoanApplication app = findApplication();

            if (app == null) {

                disableSubmit();

                Toast.makeText(
                        this,
                        "申请不存在或无权访问",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // 展示申请编号
            tvApplyId.setText(
                    "申请编号：" + app.getApplyId()
            );

            // 展示借款金额
            tvAmount.setText(
                    String.format(
                            Locale.CHINA,
                            "借款金额：%.2f 元",
                            app.getApplyAmount()
                    )
            );

            // 展示当前审批状态
            tvStatus.setText(
                    "当前状态：" + app.getStatus()
            );

            // 只有退回补充状态才允许提交
            if (!"退回补充".equals(app.getStatus())) {

                disableSubmit();

                Toast.makeText(
                        this,
                        "当前状态不允许补充资料",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // 当前申请允许补充资料
            canSupplement = true;

            etSupplement.setEnabled(true);

            refreshSubmitButton();

        } catch (Exception e) {

            disableSubmit();

            Log.e(
                    "APP_SUPPLEMENT",
                    "加载申请失败",
                    e
            );

            Toast.makeText(
                    this,
                    "加载申请失败",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // 根据输入内容和申请状态刷新提交按钮
    private void refreshSubmitButton() {

        String content =
                etSupplement.getText()
                        .toString()
                        .trim();

        boolean hasContent = !content.isEmpty();

        btnSubmit.setEnabled(
                canSupplement
                        && !isSubmitting
                        && hasContent
        );
    }

    // 禁止补充资料及提交
    private void disableSubmit() {

        canSupplement = false;

        etSupplement.setEnabled(false);

        btnSubmit.setEnabled(false);
    }

    // 提交补充资料
    private void submitSupplement() {

        // 防止重复提交
        if (isSubmitting) {
            return;
        }

        String content =
                etSupplement.getText()
                        .toString()
                        .trim();

        // 检查用户是否填写资料
        if (content.isEmpty()) {

            etSupplement.setError("请输入补充资料");

            etSupplement.requestFocus();

            return;
        }

        // 开始提交，防止连续点击
        isSubmitting = true;

        refreshSubmitButton();

        try {

            // 提交前重新查询，避免使用过期状态
            LoanApplication currentApplication =
                    findApplication();

            if (currentApplication == null) {

                disableSubmit();

                Toast.makeText(
                        this,
                        "申请不存在或无权访问",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // 只有退回补充状态才允许提交
            if (!"退回补充".equals(
                    currentApplication.getStatus())) {

                disableSubmit();

                Toast.makeText(
                        this,
                        "当前申请不允许补充资料",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // 生成补件编号
            String supplementId =
                    UUID.randomUUID()
                            .toString()
                            .replace("-", "");

            // 获取当前时间
            String submitTime =
                    new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.CHINA
                    ).format(new Date());

            // 封装补件对象
            Supplement supplement =
                    new Supplement();

            supplement.setSupplementId(supplementId);
            supplement.setApplyId(applyId);
            supplement.setUserId(userId);
            supplement.setContent(content);
            supplement.setSubmitTime(submitTime);

            // 第一阶段：保存补件资料
            boolean saved =
                    supplementDao.addSupplement(
                            supplement
                    );

            if (!saved) {

                Toast.makeText(
                        this,
                        "补充资料保存失败",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // 第二阶段：调用原有接口
            // 保留原借款金额和期限
            // 将申请状态更新为待审核
            boolean submitted =
                    applicationDao
                            .updateApplicationForSupplement(
                                    currentApplication
                            );

            if (!submitted) {

                // 标记本次补件重新提交失败
                supplementDao.updateSubmitStatus(
                        supplementId,
                        -1
                );

                Toast.makeText(
                        this,
                        "申请重新提交失败，请刷新后重试",
                        Toast.LENGTH_LONG
                ).show();

                // 重新加载数据库中的申请状态
                loadApplication();

                return;
            }

            // 第三阶段：确认补件提交结果
            boolean confirmed =
                    supplementDao.updateSubmitStatus(
                            supplementId,
                            1
                    );

            if (!confirmed) {

                disableSubmit();

                Toast.makeText(
                        this,
                        "申请状态已更新，但补件记录确认失败",
                        Toast.LENGTH_LONG
                ).show();

                finish();
                return;
            }

            // 补件保存和状态更新均成功
            Log.d(
                    "APP_SUPPLEMENT",
                    "补件提交成功，applyId=" + applyId
            );

            Toast.makeText(
                    this,
                    "补充资料提交成功，等待审核",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);

            // 返回申请详情页面
            finish();

        } catch (Exception e) {

            Log.e(
                    "APP_SUPPLEMENT",
                    "补件处理出现异常",
                    e
            );

            disableSubmit();

            Toast.makeText(
                    this,
                    "提交结果尚未确认，请返回详情检查",
                    Toast.LENGTH_LONG
            ).show();

        } finally {

            // 结束提交状态
            isSubmitting = false;

            // 如果页面没有关闭，则刷新按钮
            if (!isFinishing()) {
                refreshSubmitButton();
            }
        }
    }
}
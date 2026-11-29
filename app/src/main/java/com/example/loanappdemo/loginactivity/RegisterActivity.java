package com.example.loanappdemo;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etPhone = findViewById(R.id.et_phone);
        EditText etCode = findViewById(R.id.et_code);
        EditText etPassword = findViewById(R.id.et_password);
        Button btnGetCode = findViewById(R.id.btn_get_code);
        Button btnRegister = findViewById(R.id.btn_register);
        UserDao userDao = new UserDao(this);

        // 获取验证码与倒计时（对应文档：requestCode）
        btnGetCode.setOnClickListener(v -> {
            if (etPhone.getText().toString().trim().length() != 11) {
                Toast.makeText(this, "请输入11位手机号", Toast.LENGTH_SHORT).show();
                return;
            }
            btnGetCode.setEnabled(false);
            new CountDownTimer(60000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    btnGetCode.setText((millisUntilFinished / 1000) + "秒后重试");
                }
                @Override
                public void onFinish() {
                    btnGetCode.setEnabled(true);
                    btnGetCode.setText("获取验证码");
                }
            }.start();
            Toast.makeText(this, "验证码已发送(演示用:123456)", Toast.LENGTH_SHORT).show();
        });

        // 注册逻辑
        btnRegister.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String code = etCode.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (phone.length() != 11) {
                Toast.makeText(this, "手机号必须是11位", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!code.equals("123456")) {
                Toast.makeText(this, "验证码错误(请输入123456)", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(this, "密码至少需要6位", Toast.LENGTH_SHORT).show();
                return;
            }

            // 存密码到本地（模拟 Token/密码校验）
            getSharedPreferences("user_info", MODE_PRIVATE).edit().putString("pwd_" + phone, password).apply();

            // 组装用户信息存入数据库
            User newUser = new User();
            newUser.setPhone(phone);

            if (userDao.addUser(newUser)) {
                Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "注册失败，手机号可能已存在", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
package com.example.loanappdemo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etPhone = findViewById(R.id.et_phone);
        EditText etPassword = findViewById(R.id.et_password);
        CheckBox cbAgreement = findViewById(R.id.cb_agreement);
        Button btnLogin = findViewById(R.id.btn_login);
        Button btnGoRegister = findViewById(R.id.btn_go_register);
        UserDao userDao = new UserDao(this);

        btnLogin.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // 文档要求：校验必填项与协议勾选
            if (phone.length() != 11) {
                Toast.makeText(this, "请输入11位手机号", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!cbAgreement.isChecked()) {
                Toast.makeText(this, "请先勾选同意《用户协议》", Toast.LENGTH_SHORT).show();
                return;
            }

            // 从本地获取注册时存下的密码进行比对
            String savedPwd = getSharedPreferences("user_info", MODE_PRIVATE).getString("pwd_" + phone, "");
            if (!password.equals(savedPwd)) {
                Toast.makeText(this, "密码错误", Toast.LENGTH_SHORT).show();
                return;
            }

            // 查库是否存在该用户
            User loginUser = userDao.getUserByPhone(phone);
            if (loginUser != null) {
                Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
                // 对应文档：保存凭证（Token），供后续模块使用
                getSharedPreferences("user_info", MODE_PRIVATE).edit().putString("current_user_id", loginUser.getUserId()).apply();
                startActivity(new Intent(MainActivity.this, UserInfoActivity.class));
                finish();
            } else {
                Toast.makeText(this, "该手机号未注册，请先注册", Toast.LENGTH_SHORT).show();
            }
        });

        btnGoRegister.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, RegisterActivity.class)));
    }
}
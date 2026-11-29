package com.example.loanappdemo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class UserInfoActivity extends AppCompatActivity {
    @Override
    protected void onResume() {
        super.onResume();
        setContentView(R.layout.activity_user_info);

        TextView tvName = findViewById(R.id.tv_name);
        TextView tvPhone = findViewById(R.id.tv_phone);
        TextView tvIdCard = findViewById(R.id.tv_idcard);
        Button btnEdit = findViewById(R.id.btn_edit);
        UserDao userDao = new UserDao(this);

        String userId = getSharedPreferences("user_info", MODE_PRIVATE).getString("current_user_id", "");
        User user = userDao.getUserById(userId);

        if (user != null) {
            tvName.setText("姓名：" + (user.getUserName() == null || user.getUserName().isEmpty() ? "未实名" : user.getUserName()));
            tvPhone.setText("手机：" + user.getPhone());
            tvIdCard.setText("身份证：" + (user.getIdCard() == null || user.getIdCard().isEmpty() ? "未实名" : user.getIdCard()));

            // 根据实名状态改变按钮文案
            boolean isVerified = user.getUserName() != null && !user.getUserName().isEmpty();
            btnEdit.setText(isVerified ? "修改资料" : "去实名认证");
        }

        btnEdit.setOnClickListener(v -> startActivity(new Intent(this, EditInfoActivity.class)));
    }
}
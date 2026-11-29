package com.example.loanappdemo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditInfoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_info);

        EditText etNewName = findViewById(R.id.et_new_name);
        EditText etNewIdCard = findViewById(R.id.et_new_idcard);
        Button btnLiveness = findViewById(R.id.btn_liveness); // 模拟人脸核验按钮
        Button btnUpload = findViewById(R.id.btn_upload); // 模拟资料上传
        Button btnSave = findViewById(R.id.btn_save);
        UserDao userDao = new UserDao(this);

        // 模拟人脸活体核验
        btnLiveness.setOnClickListener(v -> {
            Toast.makeText(this, "人脸活体核验通过（模拟）", Toast.LENGTH_SHORT).show();
        });

        // 模拟资料上传
        btnUpload.setOnClickListener(v -> {
            Toast.makeText(this, "证明材料上传成功（模拟）", Toast.LENGTH_SHORT).show();
        });

        btnSave.setOnClickListener(v -> {
            String newName = etNewName.getText().toString().trim();
            String newIdCard = etNewIdCard.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "姓名不能为空", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newIdCard.length() != 18) {
                Toast.makeText(this, "身份证号必须是18位", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = getSharedPreferences("user_info", MODE_PRIVATE).getString("current_user_id", "");
            User user = userDao.getUserById(userId);
            if (user != null) {
                user.setUserName(newName);
                user.setIdCard(newIdCard);
                if (userDao.updateUserInfo(user)) {
                    Toast.makeText(this, "实名认证/资料修改成功", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }
}
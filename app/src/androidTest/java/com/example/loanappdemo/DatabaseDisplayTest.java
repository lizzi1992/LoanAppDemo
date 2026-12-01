package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.*;
import com.example.loanappdemo.model.*;
import com.example.loanappdemo.db.DatabaseHelper;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseDisplayTest {

    @Test
    public void displayDatabase() throws Exception {

        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        UserDao userDao = new UserDao(context);
        ProductDao productDao = new ProductDao(context);
        ApplicationDao applicationDao = new ApplicationDao(context);
        ContractDao contractDao = new ContractDao(context);

        DatabaseHelper helper = new DatabaseHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();

        // 清理上一次生成的展示数据
        db.delete("contract", "contract_id LIKE ?",
                new String[]{"SHOW-C-%"});

        db.delete("loan_apply", "apply_id LIKE ?",
                new String[]{"SHOW-A-%"});

        db.delete("user", "user_id LIKE ?",
                new String[]{"SHOW-U-%"});

        helper.close();

        String[] names = {
                "测试用户A", "测试用户B",
                "测试用户C", "测试用户D"
        };

        double[] amounts = {
                5000, 12000, 8000, 20000
        };

        String[] statuses = {
                "已通过", "已通过",
                "待审核", "已拒绝"
        };

        // 查询初始化产品
        assertFalse(productDao.getAvailableProducts().isEmpty());

        // 创建四组业务记录
        for (int i = 0; i < 4; i++) {

            String num = "00" + (i + 1);

            // 1. 注册用户
            User user = new User();

            user.setUserId("SHOW-U-" + num);
            user.setUserName(names[i]);
            user.setPhone("0000000000" + (i + 1));
            user.setIdCard("TEST-ID-" + num);
            user.setStatus(0);

            assertTrue(userDao.addUser(user));

            // 2. 提交贷款申请
            LoanApplication app = new LoanApplication();

            app.setApplyId("SHOW-A-" + num);
            app.setUserId(user.getUserId());
            app.setProductId("P001");
            app.setApplyAmount(amounts[i]);
            app.setApplyTerm(12);
            app.setApplyTime("2026-11-29 10:00:00");
            app.setStatus("待审核");

            assertTrue(applicationDao.addApplication(app));

            // 3. 模拟审批
            if (!statuses[i].equals("待审核")) {

                assertTrue(
                        applicationDao.updateApplicationStatus(
                                app.getApplyId(), statuses[i]
                        )
                );
            }

            // 4. 审批通过后生成合同
            if (statuses[i].equals("已通过")) {

                Contract contract = new Contract();

                contract.setContractId("SHOW-C-" + num);
                contract.setApplyId(app.getApplyId());
                contract.setContractAmount(amounts[i]);
                contract.setStatus(0);
                contract.setSignTime(null);

                assertTrue(contractDao.AddContract(contract));

                // 第一名用户完成签约
                if (i == 0) {

                    assertTrue(
                            contractDao.signContract(
                                    contract.getContractId(),
                                    "2026-11-29 11:00:00"
                            )
                    );
                }
            }

            Log.i("DB_DISPLAY",
                    names[i] + " | 金额：" + amounts[i]
                            + " | 审批状态：" + statuses[i]);
        }

        Log.i("DB_DISPLAY", "展示数据生成成功");

        // 重新打开数据库，保持连接5分钟
        DatabaseHelper displayHelper =
                new DatabaseHelper(context);

        displayHelper.getWritableDatabase();

        try {
            Thread.sleep(300000);
        } finally {
            displayHelper.close();
        }
    }
}

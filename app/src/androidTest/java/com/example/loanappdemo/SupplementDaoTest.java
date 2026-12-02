package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.SupplementDao;
import com.example.loanappdemo.db.SupplementDatabaseHelper;
import com.example.loanappdemo.model.Supplement;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SupplementDaoTest {

    private Context context;
    private SupplementDao dao;

    private String applyId;
    private String userId;

    private static final String TAG = "APP_TEST";

    // 初始化测试环境
    @Before
    public void setUp() {

        // 获取被测试应用的Context
        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // 生成独立的测试编号
        applyId = "TEST_APP_" + UUID.randomUUID();
        userId = "TEST_USER_" + UUID.randomUUID();

        // 初始化数据库
        SupplementDatabaseHelper helper =
                new SupplementDatabaseHelper(context);

        helper.getWritableDatabase();
        helper.close();

        // 初始化DAO
        dao = new SupplementDao(context);

        Log.d(TAG, "测试数据库初始化成功");

        Log.d(TAG, "数据库路径：" +
                context.getDatabasePath("Supplement.db"));
    }
    // 创建测试补件对象
    private Supplement createSupplement(String content) {

        Supplement supplement = new Supplement();

        supplement.setSupplementId(
                UUID.randomUUID().toString());

        supplement.setApplyId(applyId);
        supplement.setUserId(userId);
        supplement.setContent(content);

        supplement.setSubmitTime(
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        Locale.CHINA
                ).format(new Date())
        );

        return supplement;
    }

    // 测试1：补件资料保存接口
    @Test
    public void testAddSupplement() {

        Supplement valid =
                createSupplement("模拟收入证明");

        boolean success =
                dao.addSupplement(valid);

        Log.d(TAG,
                "正常资料保存，实际结果：" + success);

        assertTrue(success);

        Supplement invalid =
                createSupplement("");

        boolean failure =
                dao.addSupplement(invalid);

        Log.d(TAG,
                "空资料保存，实际结果：" + failure);

        assertFalse(failure);
    }

    // 测试2：补件提交结果更新接口
    @Test
    public void testUpdateSubmitStatus() {

        Supplement supplement =
                createSupplement("模拟补充资料");

        assertTrue(
                dao.addSupplement(supplement));

        boolean success =
                dao.updateSubmitStatus(
                        supplement.getSupplementId(),
                        1
                );

        Log.d(TAG,
                "更新有效记录，实际结果：" + success);

        assertTrue(success);

        boolean failure =
                dao.updateSubmitStatus(
                        "NOT_EXIST_" + UUID.randomUUID(),
                        1
                );

        Log.d(TAG,
                "更新不存在记录，实际结果：" + failure);

        assertFalse(failure);
    }

    // 测试3：补件资料查询接口
    @Test
    public void testGetLatestSupplement() {

        Supplement supplement =
                createSupplement("月收入8000元");

        assertTrue(
                dao.addSupplement(supplement));

        assertTrue(
                dao.updateSubmitStatus(
                        supplement.getSupplementId(),
                        1
                ));

        Supplement result =
                dao.getLatestSupplement(
                        applyId,
                        userId
                );

        assertNotNull(result);

        Log.d(TAG,
                "正常查询，实际内容：" + result.getContent());

        assertEquals(
                "月收入8000元",
                result.getContent());

        Supplement emptyResult =
                dao.getLatestSupplement(
                        "NOT_EXIST_" + UUID.randomUUID(),
                        userId
                );

        Log.d(TAG,
                "不存在记录查询，实际结果：" + emptyResult);

        assertNull(emptyResult);
    }

    // 测试完成后清理本次测试数据
    @After
    public void cleanUp() {

        if (context == null
                || applyId == null
                || userId == null) {
            return;
        }

        SupplementDatabaseHelper helper =
                new SupplementDatabaseHelper(context);

        try {

            SQLiteDatabase db =
                    helper.getWritableDatabase();

            int deleted = db.delete(
                    SupplementDatabaseHelper.TABLE_SUPPLEMENT,
                    "apply_id=? AND user_id=?",
                    new String[]{applyId, userId}
            );

            Log.d(TAG, "清理测试记录：" + deleted);

        } finally {

            helper.close();
        }
    }
}
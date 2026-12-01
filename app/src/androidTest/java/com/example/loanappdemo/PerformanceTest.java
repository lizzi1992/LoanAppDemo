
package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.*;
import com.example.loanappdemo.db.DatabaseHelper;
import com.example.loanappdemo.model.*;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Locale;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class PerformanceTest {

    private Context context;
    private UserDao userDao;
    private ProductDao productDao;
    private ApplicationDao applicationDao;

    private static final String TAG = "PERF_TEST";
    private static final int COUNT = 100;

    private static final String PREFIX = "TEST_PERF_";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        userDao = new UserDao(context);
        productDao = new ProductDao(context);
        applicationDao = new ApplicationDao(context);

        cleanTestData();
    }

    // 构造测试用户
    private User createUser(int index) {
        User user = new User();

        user.setUserId(PREFIX + "USER_" + index);
        user.setUserName("性能测试用户" + index);

        user.setPhone(String.format(
                Locale.US, "1998888%04d", index));

        user.setIdCard(String.format(
                Locale.US, "11010120000101%04d", index));

        user.setStatus(0);

        return user;
    }

    // 构造贷款申请
    private LoanApplication createApplication(int index) {
        LoanApplication app = new LoanApplication();

        app.setApplyId(PREFIX + "APPLY_" + index);
        app.setUserId(PREFIX + "USER_0");
        app.setProductId("P001");
        app.setApplyAmount(10000);
        app.setApplyTerm(12);
        app.setStatus("待审核");
        app.setApplyTime("2026-11-28 18:00:00");

        return app;
    }

    // 性能统计工具
    private static class PerformanceStats {

        private long total = 0;
        private long max = 0;
        private long min = Long.MAX_VALUE;
        private int success = 0;
        private int count = 0;

        public void record(long duration, boolean result) {
            total += duration;
            max = Math.max(max, duration);
            min = Math.min(min, duration);
            count++;

            if (result) {
                success++;
            }
        }

        public void print(String name) {

            Log.i(TAG, "===== " + name + " =====");

            Log.i(TAG, "执行次数：" + count);
            Log.i(TAG, "成功次数：" + success);

            Log.i(TAG, String.format(Locale.US,
                    "总耗时：%.3f ms", total / 1000000.0));

            Log.i(TAG, String.format(Locale.US,
                    "平均耗时：%.3f ms",
                    total / 1000000.0 / count));

            Log.i(TAG, String.format(Locale.US,
                    "最大耗时：%.3f ms", max / 1000000.0));

            Log.i(TAG, String.format(Locale.US,
                    "最小耗时：%.3f ms", min / 1000000.0));

            Log.i(TAG, String.format(Locale.US,
                    "成功率：%.2f%%",
                    success * 100.0 / count));

            assertEquals(COUNT, count);
            assertEquals(COUNT, success);
        }
    }

    // PF-01 用户插入性能测试
    @Test
    public void testUserInsertPerformance() {

        PerformanceStats stats = new PerformanceStats();

        for (int i = 0; i < COUNT; i++) {

            User user = createUser(i);

            long start = System.nanoTime();

            boolean result = userDao.addUser(user);

            long end = System.nanoTime();

            stats.record(end - start, result);
        }

        stats.print("PF-01 用户插入性能");
    }

    // PF-02 用户查询性能测试
    @Test
    public void testUserQueryPerformance() {

        for (int i = 0; i < COUNT; i++) {
            assertTrue(userDao.addUser(createUser(i)));
        }

        PerformanceStats stats = new PerformanceStats();

        for (int i = 0; i < COUNT; i++) {

            String phone = String.format(
                    Locale.US, "1998888%04d", i);

            long start = System.nanoTime();

            User result = userDao.getUserByPhone(phone);

            long end = System.nanoTime();

            stats.record(end - start,
                    result != null &&
                            (PREFIX + "USER_" + i)
                                    .equals(result.getUserId()));
        }

        stats.print("PF-02 用户查询性能");
    }

    // PF-03 贷款产品查询性能测试
    @Test
    public void testProductQueryPerformance() {

        PerformanceStats stats = new PerformanceStats();

        for (int i = 0; i < COUNT; i++) {

            long start = System.nanoTime();

            List<LoanProduct> products =
                    productDao.getAvailableProducts();

            long end = System.nanoTime();

            stats.record(end - start,
                    products != null && !products.isEmpty());
        }

        stats.print("PF-03 贷款产品查询性能");
    }

    // PF-04 贷款申请插入性能测试
    @Test
    public void testApplicationInsertPerformance() {

        assertTrue(userDao.addUser(createUser(0)));

        PerformanceStats stats = new PerformanceStats();

        for (int i = 0; i < COUNT; i++) {

            LoanApplication app = createApplication(i);

            long start = System.nanoTime();

            boolean result =
                    applicationDao.addApplication(app);

            long end = System.nanoTime();

            stats.record(end - start, result);
        }

        stats.print("PF-04 贷款申请插入性能");
    }

    // PF-05 审批状态更新性能测试
    @Test
    public void testApprovalUpdatePerformance() {

        prepareApplications();

        PerformanceStats stats = new PerformanceStats();

        for (int i = 0; i < COUNT; i++) {

            String applyId = PREFIX + "APPLY_" + i;

            long start = System.nanoTime();

            boolean result =
                    applicationDao.updateApplicationStatus(
                            applyId, "已通过");

            long end = System.nanoTime();

            stats.record(end - start, result);
        }

        stats.print("PF-05 审批状态更新性能");

        List<LoanApplication> list =
                applicationDao.getApplicationsByUserId(
                        PREFIX + "USER_0");

        assertEquals(COUNT, list.size());

        for (LoanApplication app : list) {
            assertEquals("已通过", app.getStatus());
        }
    }

    // PF-06 贷款申请列表查询性能测试
    @Test
    public void testApplicationQueryPerformance() {

        prepareApplications();

        PerformanceStats stats = new PerformanceStats();

        for (int i = 0; i < COUNT; i++) {

            long start = System.nanoTime();

            List<LoanApplication> list =
                    applicationDao.getApplicationsByUserId(
                            PREFIX + "USER_0");

            long end = System.nanoTime();

            stats.record(end - start,
                    list != null && list.size() == COUNT);
        }

        stats.print("PF-06 贷款申请列表查询性能");
    }

    // 提前准备100条贷款申请
    private void prepareApplications() {

        assertTrue(userDao.addUser(createUser(0)));

        for (int i = 0; i < COUNT; i++) {

            assertTrue(applicationDao.addApplication(
                    createApplication(i)));
        }
    }

    // 清理本次性能测试使用的指定数据
    private void cleanTestData() {

        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            db.beginTransaction();

            try {
                for (int i = 0; i < COUNT; i++) {

                    db.delete("loan_apply",
                            "apply_id = ?",
                            new String[]{
                                    PREFIX + "APPLY_" + i});
                }

                for (int i = 0; i < COUNT; i++) {

                    db.delete("user",
                            "user_id = ?",
                            new String[]{
                                    PREFIX + "USER_" + i});
                }

                db.setTransactionSuccessful();

            } finally {
                db.endTransaction();
            }

        } finally {
            helper.close();
        }
    }

    @After
    public void tearDown() {
        cleanTestData();
    }
}

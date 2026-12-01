
package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.db.DatabaseHelper;
import com.example.loanappdemo.model.LoanApplication;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ApplicationDaoTest {

    private Context context;
    private ApplicationDao applicationDao;

    private final String TEST_ID = "TEST_APPLY_001";
    private final String TEST_USER = "TEST_APPLY_USER";
    private final String OTHER_USER = "TEST_OTHER_USER";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        applicationDao = new ApplicationDao(context);
        cleanTestData();
    }

    // 构造测试贷款申请
    private LoanApplication createApplication() {
        LoanApplication app = new LoanApplication();

        app.setApplyId(TEST_ID);
        app.setUserId(TEST_USER);
        app.setProductId("P001");
        app.setApplyAmount(10000.0);
        app.setApplyTerm(12);
        app.setStatus("待审核");
        app.setApplyTime("2026-11-28 09:00:00");

        return app;
    }

    // 1. 正常提交申请
    @Test
    public void testAddApplication() {
        assertTrue(applicationDao.addApplication(
                createApplication()));

        Log.i("DAO_TEST", "贷款申请提交成功");
    }

    // 2. 重复申请编号
    @Test
    public void testDuplicateApplication() {
        assertTrue(applicationDao.addApplication(
                createApplication()));

        assertFalse(applicationDao.addApplication(
                createApplication()));

        Log.i("DAO_TEST", "重复申请编号检测通过");
    }

    // 3. 初始审批状态
    @Test
    public void testDefaultStatus() {
        LoanApplication app = createApplication();
        app.setStatus("已通过");

        assertTrue(applicationDao.addApplication(app));

        LoanApplication result = findApplication();

        assertNotNull(result);
        assertEquals("待审核", result.getStatus());

        Log.i("DAO_TEST", "初始审批状态正确");
    }

    // 4. 查询用户申请
    @Test
    public void testGetApplicationsByUserId() {
        assertTrue(applicationDao.addApplication(
                createApplication()));

        LoanApplication result = findApplication();

        assertNotNull(result);
        assertEquals(TEST_ID, result.getApplyId());

        Log.i("DAO_TEST", "用户申请查询成功");
    }

    // 5. 查询不存在的用户
    @Test
    public void testApplicationNotFound() {
        List<LoanApplication> list =
                applicationDao.getApplicationsByUserId(
                        TEST_USER);

        assertNotNull(list);
        assertTrue(list.isEmpty());

        Log.i("DAO_TEST", "空申请列表测试通过");
    }

    // 6. 模拟审批通过
    @Test
    public void testApproveApplication() {
        assertTrue(applicationDao.addApplication(
                createApplication()));

        LoanApplication before = findApplication();
        assertNotNull(before);
        assertEquals("待审核", before.getStatus());

        Log.i("APPROVAL_TEST",
                "审批前：" + before.getStatus());

        assertTrue(applicationDao.updateApplicationStatus(
                TEST_ID, "已通过"));

        LoanApplication after = findApplication();
        assertNotNull(after);
        assertEquals("已通过", after.getStatus());

        Log.i("APPROVAL_TEST",
                "审批后：" + after.getStatus());
    }

    // 7. 模拟审批拒绝
    @Test
    public void testRejectApplication() {
        assertTrue(applicationDao.addApplication(
                createApplication()));

        assertTrue(applicationDao.updateApplicationStatus(
                TEST_ID, "已拒绝"));

        LoanApplication result = findApplication();

        assertNotNull(result);
        assertEquals("已拒绝", result.getStatus());

        Log.i("DAO_TEST", "拒绝申请状态更新成功");
    }

    // 8. 更新不存在的申请
    @Test
    public void testUpdateNonexistentApplication() {
        assertFalse(applicationDao.updateApplicationStatus(
                TEST_ID, "已通过"));

        Log.i("DAO_TEST", "不存在申请更新测试通过");
    }

    // 9. 申请数据一致性
    @Test
    public void testApplicationDataConsistency() {
        LoanApplication app = createApplication();

        assertTrue(applicationDao.addApplication(app));

        LoanApplication result = findApplication();

        assertNotNull(result);

        assertEquals(app.getApplyId(), result.getApplyId());
        assertEquals(app.getUserId(), result.getUserId());
        assertEquals(app.getProductId(), result.getProductId());
        assertEquals(app.getApplyAmount(),
                result.getApplyAmount(), 0.001);
        assertEquals(app.getApplyTerm(), result.getApplyTerm());
        assertEquals(app.getApplyTime(), result.getApplyTime());

        Log.i("DAO_TEST", "申请数据一致性测试通过");
    }

    // 10. 不同用户的数据隔离
    @Test
    public void testUserDataIsolation() {
        assertTrue(applicationDao.addApplication(
                createApplication()));

        List<LoanApplication> list =
                applicationDao.getApplicationsByUserId(
                        OTHER_USER);

        assertNotNull(list);

        for (LoanApplication app : list) {
            assertEquals(OTHER_USER, app.getUserId());
            assertFalse(TEST_ID.equals(app.getApplyId()));
        }

        assertNotNull(findApplication());

        Log.i("DAO_TEST", "按用户筛选申请测试通过");
    }

    // 查找指定测试申请
    private LoanApplication findApplication() {
        List<LoanApplication> list =
                applicationDao.getApplicationsByUserId(
                        TEST_USER);

        for (LoanApplication app : list) {
            if (TEST_ID.equals(app.getApplyId())) {
                return app;
            }
        }

        return null;
    }

    // 清理指定测试数据
    private void cleanTestData() {
        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            db.delete("loan_apply",
                    "apply_id = ?",
                    new String[]{TEST_ID});

        } finally {
            helper.close();
        }
    }

    @After
    public void tearDown() {
        cleanTestData();
    }
}

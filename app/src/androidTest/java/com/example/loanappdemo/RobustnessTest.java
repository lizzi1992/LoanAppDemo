
package com.example.loanappdemo;

import android.content.Context;
import android.content.ContentValues;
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

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class RobustnessTest {

    private Context context;
    private UserDao userDao;
    private ApplicationDao applicationDao;
    private ContractDao contractDao;

    private static final String TAG = "ROBUST_TEST";

    private final String USER_ID = "TEST_RT_USER";
    private final String USER_ID_2 = "TEST_RT_USER_2";
    private final String PHONE = "19900009903";
    private final String APPLY_ID = "TEST_RT_APPLY";
    private final String CONTRACT_ID = "TEST_RT_CONTRACT";
    private final String CONTRACT_ID_2 = "TEST_RT_CONTRACT_2";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        userDao = new UserDao(context);
        applicationDao = new ApplicationDao(context);
        contractDao = new ContractDao(context);

        cleanTestData();
    }

    private User createUser(String id, String phone) {
        User user = new User();

        user.setUserId(id);
        user.setUserName("健壮性测试用户");
        user.setPhone(phone);
        user.setIdCard("110101200001010033");
        user.setStatus(0);

        return user;
    }

    private LoanApplication createApplication(double amount) {
        LoanApplication app = new LoanApplication();

        app.setApplyId(APPLY_ID);
        app.setUserId(USER_ID);
        app.setProductId("P001");
        app.setApplyAmount(amount);
        app.setApplyTerm(12);
        app.setStatus("待审核");
        app.setApplyTime("2026-11-28 17:00:00");

        return app;
    }

    private Contract createContract(String id) {
        Contract contract = new Contract();

        contract.setContractId(id);
        contract.setApplyId(APPLY_ID);
        contract.setContractAmount(10000);
        contract.setStatus(0);
        contract.setSignTime(null);

        return contract;
    }

    // RT-01 重复手机号
    @Test
    public void testDuplicatePhone() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        boolean result = userDao.addUser(
                createUser(USER_ID_2, PHONE));

        Log.i(TAG, "重复手机号注册结果：" + result);

        assertFalse("应拒绝重复手机号", result);

        assertEquals(USER_ID,
                userDao.getUserByPhone(PHONE).getUserId());
    }

    // RT-02 SQL注入式输入
    @Test
    public void testSqlInjectionInput() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        User result = userDao.getUserByPhone(
                "' OR '1'='1");

        assertNull(result);

        assertNotNull(userDao.getUserByPhone(PHONE));

        Log.i(TAG, "异常SQL查询输入未返回其他用户");
    }

    // RT-03 事务回滚
    @Test
    public void testTransactionRollback() {

        DatabaseHelper helper = new DatabaseHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();

        try {
            db.beginTransaction();

            try {
                ContentValues values = new ContentValues();

                values.put("user_id", USER_ID);
                values.put("user_name", "事务测试用户");
                values.put("phone", PHONE);
                values.put("status", 0);

                long row = db.insertOrThrow(
                        "user", null, values);

                assertTrue(row != -1);

                Log.i(TAG, "事务内数据插入成功");

                // 故意不提交事务

            } finally {
                db.endTransaction();
            }

        } finally {
            helper.close();
        }

        assertNull(userDao.getUserByPhone(PHONE));

        Log.i(TAG, "事务回滚成功，未提交数据不存在");
    }

    // RT-04 异常操作后的恢复
    @Test
    public void testRecoveryAfterFailure() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        assertFalse(userDao.addUser(
                createUser(USER_ID, PHONE)));

        Log.i(TAG, "重复插入操作被拒绝");

        assertTrue(userDao.addUser(
                createUser(USER_ID_2, "19900009904")));

        assertNotNull(userDao.getUserByPhone(
                "19900009904"));

        Log.i(TAG, "异常操作后正常插入及查询成功");
    }

    // RT-05 非法贷款金额
    @Test
    public void testNegativeLoanAmount() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        boolean result = applicationDao.addApplication(
                createApplication(-1000));

        Log.i(TAG, "负数贷款金额提交结果：" + result);

        assertFalse("系统应拒绝负数贷款金额", result);
    }

    // RT-06 非法审批状态
    @Test
    public void testInvalidApprovalStatus() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        assertTrue(applicationDao.addApplication(
                createApplication(10000)));

        boolean result =
                applicationDao.updateApplicationStatus(
                        APPLY_ID, "非法状态");

        Log.i(TAG, "非法审批状态更新结果：" + result);

        assertFalse("系统应拒绝非法审批状态", result);

        assertEquals("待审核",
                applicationDao.getApplicationsByUserId(
                        USER_ID).get(0).getStatus());
    }

    // RT-07 同一申请重复生成合同
    @Test
    public void testDuplicateContractForApplication() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        assertTrue(applicationDao.addApplication(
                createApplication(10000)));

        assertTrue(applicationDao.updateApplicationStatus(
                APPLY_ID, "已通过"));

        assertTrue(contractDao.AddContract(
                createContract(CONTRACT_ID)));

        boolean result = contractDao.AddContract(
                createContract(CONTRACT_ID_2));

        Log.i(TAG, "同一申请重复生成合同结果：" + result);

        assertFalse("同一申请不应生成多份合同", result);
    }

    // RT-08 未审批通过生成合同
    @Test
    public void testContractBeforeApproval() {

        assertTrue(userDao.addUser(
                createUser(USER_ID, PHONE)));

        assertTrue(applicationDao.addApplication(
                createApplication(10000)));

        boolean result = contractDao.AddContract(
                createContract(CONTRACT_ID));

        Log.i(TAG, "待审核申请生成合同结果：" + result);

        assertFalse("未通过审批不应生成合同", result);
    }

    // RT-09 不存在的用户提交贷款申请
    @Test
    public void testApplicationWithoutUser() {

        assertNull(userDao.getUserByPhone(PHONE));

        boolean result = applicationDao.addApplication(
                createApplication(10000));

        Log.i(TAG, "不存在用户提交申请结果：" + result);

        assertFalse("不存在的用户不应提交申请", result);
    }

    private void cleanTestData() {

        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            db.delete("contract",
                    "contract_id = ? OR contract_id = ?",
                    new String[]{
                            CONTRACT_ID, CONTRACT_ID_2});

            db.delete("loan_apply",
                    "apply_id = ?",
                    new String[]{APPLY_ID});

            db.delete("user",
                    "user_id = ? OR user_id = ?",
                    new String[]{USER_ID, USER_ID_2});

        } finally {
            helper.close();
        }
    }

    @After
    public void tearDown() {
        cleanTestData();
    }
}

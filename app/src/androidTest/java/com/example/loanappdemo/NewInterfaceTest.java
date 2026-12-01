
package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.*;
import com.example.loanappdemo.model.*;
import com.example.loanappdemo.db.DatabaseHelper;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NewInterfaceTest {

    private Context context;
    private UserDao userDao;
    private ProductDao productDao;
    private ApplicationDao applicationDao;
    private ContractDao contractDao;

    private static final String TAG = "NEW_API_TEST";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        userDao = new UserDao(context);
        productDao = new ProductDao(context);
        applicationDao = new ApplicationDao(context);
        contractDao = new ContractDao(context);

        cleanTestData();
    }

    @After
    public void tearDown() {
        cleanTestData();
    }

    // 只清理本测试类的数据
    private void cleanTestData() {
        DatabaseHelper helper = new DatabaseHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();

        try {
            db.delete("contract", "contract_id LIKE ?",
                    new String[]{"NEW-C-%"});

            db.delete("loan_apply", "apply_id LIKE ?",
                    new String[]{"NEW-A-%"});

            db.delete("user", "user_id LIKE ?",
                    new String[]{"NEW-U-%"});
        } finally {
            helper.close();
        }
    }

    // 构造用户
    private User createUser(String id, String phone) {
        User user = new User();

        user.setUserId(id);
        user.setUserName("接口测试用户");
        user.setPhone(phone);
        user.setIdCard("TEST-ID-" + id);
        user.setStatus(0);

        assertTrue(userDao.addUser(user));

        return user;
    }

    // 构造贷款申请
    private LoanApplication createApplication() {

        createUser("NEW-U-001", "00000000101");

        assertNotNull(productDao.getProductById("P001"));

        LoanApplication app = new LoanApplication();

        app.setApplyId("NEW-A-001");
        app.setUserId("NEW-U-001");
        app.setProductId("P001");
        app.setApplyAmount(5000);
        app.setApplyTerm(12);
        app.setApplyTime("2026-11-30 10:00:00");
        app.setStatus("待审核");

        assertTrue(applicationDao.addApplication(app));

        return app;
    }

    // 构造待签约合同对象
    private Contract createContract() {

        LoanApplication app = createApplication();

        assertTrue(applicationDao.updateApplicationStatus(
                app.getApplyId(), "已通过"));

        Contract contract = new Contract();

        contract.setContractId("NEW-C-001");
        contract.setApplyId(app.getApplyId());
        contract.setContractAmount(5000);
        contract.setStatus(0);
        contract.setSignTime(null);

        return contract;
    }

    // =========================
    // 一、用户ID查询测试
    // =========================

    @Test
    public void testGetUserById() {

        User user = createUser(
                "NEW-U-001", "00000000101");

        User result = userDao.getUserById(
                user.getUserId());

        assertNotNull(result);
        assertEquals(user.getUserId(), result.getUserId());
        assertEquals(user.getUserName(), result.getUserName());
        assertEquals(user.getPhone(), result.getPhone());

        Log.i(TAG, "NI-01 用户ID查询成功");
    }

    @Test
    public void testGetUserByIdNotFound() {

        assertNull(userDao.getUserById("NEW-U-999"));

        Log.i(TAG, "NI-02 不存在的用户返回null");
    }

    // =========================
    // 二、用户资料修改测试
    // =========================

    @Test
    public void testUpdateUserInfo() {

        User user = createUser(
                "NEW-U-001", "00000000101");

        user.setUserName("修改后的用户");
        user.setPhone("00000000103");
        user.setIdCard("UPDATED-TEST-ID");

        assertTrue(userDao.updateUserInfo(user));

        User result = userDao.getUserById(
                user.getUserId());

        assertNotNull(result);
        assertEquals("修改后的用户", result.getUserName());
        assertEquals("00000000103", result.getPhone());
        assertEquals("UPDATED-TEST-ID", result.getIdCard());
        assertEquals(0, result.getStatus());

        Log.i(TAG, "NI-03 用户资料修改成功");
    }

    @Test
    public void testUpdateNonexistentUser() {

        User user = new User();

        user.setUserId("NEW-U-999");
        user.setUserName("不存在的用户");
        user.setPhone("00000000999");
        user.setIdCard("TEST-ID");

        assertFalse(userDao.updateUserInfo(user));

        Log.i(TAG, "NI-04 不存在的用户修改失败");
    }

    @Test
    public void testUpdateDuplicatePhone() {

        User user1 = createUser(
                "NEW-U-001", "00000000101");

        User user2 = createUser(
                "NEW-U-002", "00000000102");

        user2.setPhone(user1.getPhone());

        assertFalse(userDao.updateUserInfo(user2));

        User result = userDao.getUserById(
                user2.getUserId());

        assertNotNull(result);
        assertEquals("00000000102", result.getPhone());

        Log.i(TAG, "NI-05 手机号冲突被拦截");
    }

    // =========================
    // 三、贷款产品详情查询
    // =========================

    @Test
    public void testGetProductById() {

        LoanProduct product =
                productDao.getProductById("P001");

        assertNotNull(product);
        assertEquals("P001", product.getProductId());
        assertEquals("极速贷", product.getProductName());

        Log.i(TAG, "NI-06 产品详情查询成功");
    }

    @Test
    public void testGetProductByIdNotFound() {

        assertNull(productDao.getProductById("NEW-P-999"));

        Log.i(TAG, "NI-07 不存在的产品返回null");
    }

    // =========================
    // 四、贷款申请详情查询
    // =========================

    @Test
    public void testGetApplicationById() {

        LoanApplication app = createApplication();

        LoanApplication result =
                applicationDao.getApplicationById(
                        app.getApplyId());

        assertNotNull(result);
        assertEquals(app.getApplyId(), result.getApplyId());
        assertEquals(app.getUserId(), result.getUserId());
        assertEquals(5000, result.getApplyAmount(), 0.001);
        assertEquals("待审核", result.getStatus());

        Log.i(TAG, "NI-08 贷款申请详情查询成功");
    }

    @Test
    public void testGetApplicationByIdNotFound() {

        assertNull(applicationDao.getApplicationById(
                "NEW-A-999"));

        Log.i(TAG, "NI-09 不存在的申请返回null");
    }

    // =========================
    // 五、补充资料重新提交
    // =========================

    @Test
    public void testSupplementApplication() {

        LoanApplication app = createApplication();

        assertTrue(applicationDao.updateApplicationStatus(
                app.getApplyId(), "退回补充"));

        app.setApplyAmount(8000);
        app.setApplyTerm(6);

        assertTrue(
                applicationDao.updateApplicationForSupplement(app));

        LoanApplication result =
                applicationDao.getApplicationById(
                        app.getApplyId());

        assertNotNull(result);
        assertEquals(8000, result.getApplyAmount(), 0.001);
        assertEquals(6, result.getApplyTerm());
        assertEquals("待审核", result.getStatus());

        Log.i(TAG, "NI-10 补充资料重新提交成功");
    }

    @Test
    public void testSupplementInvalidStatus() {

        LoanApplication app = createApplication();

        // 当前状态为待审核，而非退回补充
        app.setApplyAmount(8000);

        assertFalse(
                applicationDao.updateApplicationForSupplement(app));

        LoanApplication result =
                applicationDao.getApplicationById(
                        app.getApplyId());

        assertNotNull(result);
        assertEquals(5000, result.getApplyAmount(), 0.001);
        assertEquals("待审核", result.getStatus());

        Log.i(TAG, "NI-11 非法状态重新提交被拒绝");
    }

    @Test
    public void testSupplementNonexistentApplication() {

        LoanApplication app = new LoanApplication();

        app.setApplyId("NEW-A-999");
        app.setApplyAmount(8000);
        app.setApplyTerm(12);

        assertFalse(
                applicationDao.updateApplicationForSupplement(app));

        Log.i(TAG, "NI-12 不存在的申请无法重新提交");
    }

    @Test
    public void testSupplementNegativeAmount() {

        LoanApplication app = createApplication();

        assertTrue(applicationDao.updateApplicationStatus(
                app.getApplyId(), "退回补充"));

        app.setApplyAmount(-1000);

        assertFalse(
                applicationDao.updateApplicationForSupplement(app));

        LoanApplication result =
                applicationDao.getApplicationById(
                        app.getApplyId());

        assertNotNull(result);
        assertEquals(5000, result.getApplyAmount(), 0.001);
        assertEquals("退回补充", result.getStatus());

        Log.i(TAG, "NI-13 非法贷款金额被拒绝");
    }

    @Test
    public void testSupplementInvalidTerm() {

        LoanApplication app = createApplication();

        assertTrue(applicationDao.updateApplicationStatus(
                app.getApplyId(), "退回补充"));

        app.setApplyTerm(0);

        assertFalse(
                applicationDao.updateApplicationForSupplement(app));

        LoanApplication result =
                applicationDao.getApplicationById(
                        app.getApplyId());

        assertNotNull(result);
        assertEquals(12, result.getApplyTerm());
        assertEquals("退回补充", result.getStatus());

        Log.i(TAG, "NI-14 非法贷款期限被拒绝");
    }

    // =========================
    // 六、新版合同新增接口
    // =========================

    @Test
    public void testNewAddContract() {

        Contract contract = createContract();

        assertTrue(contractDao.addContract(contract));

        Contract result =
                contractDao.getContractByApplyId(
                        contract.getApplyId());

        assertNotNull(result);
        assertEquals(contract.getContractId(),
                result.getContractId());
        assertEquals(5000, result.getContractAmount(), 0.001);
        assertEquals(0, result.getStatus());

        Log.i(TAG, "NI-15 新版合同新增接口正常");
    }

    // =========================
    // 七、新版合同签约接口
    // =========================

    @Test
    public void testAutoSignTime() {

        Contract contract = createContract();

        assertTrue(contractDao.addContract(contract));

        assertTrue(contractDao.signContract(
                contract.getContractId()));

        Contract result =
                contractDao.getContractByApplyId(
                        contract.getApplyId());

        assertNotNull(result);
        assertEquals(1, result.getStatus());
        assertNotNull(result.getSignTime());
        assertTrue(result.getSignTime().matches(
                "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));

        Log.i(TAG, "NI-16 自动签约成功，签约时间："
                + result.getSignTime());
    }

    @Test
    public void testNewRepeatedSigning() {

        Contract contract = createContract();

        assertTrue(contractDao.addContract(contract));

        assertTrue(contractDao.signContract(
                contract.getContractId()));

        Contract first =
                contractDao.getContractByApplyId(
                        contract.getApplyId());

        assertFalse(contractDao.signContract(
                contract.getContractId()));

        Contract second =
                contractDao.getContractByApplyId(
                        contract.getApplyId());

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.getSignTime(), second.getSignTime());
        assertEquals(1, second.getStatus());

        Log.i(TAG, "NI-17 重复签约被拒绝");
    }

    @Test
    public void testNewSignNonexistentContract() {

        assertFalse(contractDao.signContract("NEW-C-999"));

        Log.i(TAG, "NI-18 不存在的合同无法签约");
    }
}


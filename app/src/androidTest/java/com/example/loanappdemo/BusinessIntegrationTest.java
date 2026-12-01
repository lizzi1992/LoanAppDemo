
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

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class BusinessIntegrationTest {

    private Context context;

    private UserDao userDao;
    private ProductDao productDao;
    private ApplicationDao applicationDao;
    private ContractDao contractDao;

    private static final String TAG = "BUSINESS_TEST";

    private final String USER_ID = "TEST_BIZ_USER";
    private final String PHONE = "19900009902";
    private final String APPLY_ID = "TEST_BIZ_APPLY";
    private final String APPLY_ID_2 = "TEST_BIZ_APPLY_2";
    private final String CONTRACT_ID = "TEST_BIZ_CONTRACT";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        userDao = new UserDao(context);
        productDao = new ProductDao(context);
        applicationDao = new ApplicationDao(context);
        contractDao = new ContractDao(context);

        cleanTestData();
    }

    // 创建测试用户
    private void registerUser() {
        User user = new User();

        user.setUserId(USER_ID);
        user.setUserName("业务测试用户");
        user.setPhone(PHONE);
        user.setIdCard("110101200001010022");
        user.setStatus(0);

        assertTrue(userDao.addUser(user));

        User result = userDao.getUserByPhone(PHONE);

        assertNotNull(result);
        assertEquals(USER_ID, result.getUserId());

        Log.i(TAG, "用户注册及查询成功");
    }

    // 构造贷款申请
    private LoanApplication createApplication(
            String applyId, double amount) {

        LoanApplication app = new LoanApplication();

        app.setApplyId(applyId);
        app.setUserId(USER_ID);
        app.setProductId("P001");
        app.setApplyAmount(amount);
        app.setApplyTerm(12);
        app.setApplyTime("2026-11-28 10:00:00");
        app.setStatus("待审核");

        return app;
    }

    // 查询指定申请
    private LoanApplication findApplication(String id) {

        List<LoanApplication> list =
                applicationDao.getApplicationsByUserId(USER_ID);

        for (LoanApplication app : list) {
            if (id.equals(app.getApplyId())) {
                return app;
            }
        }

        return null;
    }

    // 1. 完整贷款业务流程
    @Test
    public void testFullLoanProcess() {

        Log.i(TAG, "===== 完整贷款流程测试开始 =====");

        // 注册用户
        registerUser();

        // 查询贷款产品
        LoanProduct selected = null;

        for (LoanProduct product :
                productDao.getAvailableProducts()) {

            if ("P001".equals(product.getProductId())) {
                selected = product;
                break;
            }
        }

        assertNotNull(selected);
        assertEquals(1, selected.getStatus());

        Log.i(TAG, "贷款产品查询成功");

        // 提交贷款申请
        double amount = 10000.0;

        assertTrue(amount >= selected.getMinAmount());
        assertTrue(amount <= selected.getMaxAmount());

        assertTrue(applicationDao.addApplication(
                createApplication(APPLY_ID, amount)));

        LoanApplication before = findApplication(APPLY_ID);

        assertNotNull(before);
        assertEquals("待审核", before.getStatus());

        Log.i(TAG, "申请提交成功，状态：待审核");

        // 模拟审批
        assertTrue(applicationDao.updateApplicationStatus(
                APPLY_ID, "已通过"));

        LoanApplication approved =
                findApplication(APPLY_ID);

        assertNotNull(approved);
        assertEquals("已通过", approved.getStatus());

        Log.i(TAG, "模拟审批成功，状态：已通过");

        // 生成合同
        Contract contract = new Contract();

        contract.setContractId(CONTRACT_ID);
        contract.setApplyId(approved.getApplyId());
        contract.setContractAmount(approved.getApplyAmount());
        contract.setStatus(0);
        contract.setSignTime(null);

        assertTrue(contractDao.AddContract(contract));

        Contract unsigned =
                contractDao.getContractByApplyId(APPLY_ID);

        assertNotNull(unsigned);
        assertEquals(0, unsigned.getStatus());

        Log.i(TAG, "合同生成成功，状态：未签约");

        // 确认签约
        String signTime = "2026-11-28 10:30:00";

        assertTrue(contractDao.signContract(
                CONTRACT_ID, signTime));

        Contract signed =
                contractDao.getContractByApplyId(APPLY_ID);

        assertNotNull(signed);
        assertEquals(1, signed.getStatus());
        assertEquals(signTime, signed.getSignTime());

        // 验证数据一致性
        assertEquals(approved.getApplyId(),
                signed.getApplyId());

        assertEquals(approved.getApplyAmount(),
                signed.getContractAmount(), 0.001);

        assertEquals(USER_ID, approved.getUserId());

        Log.i(TAG, "合同签约成功，状态：已签约");
        Log.i(TAG, "申请与合同数据一致");
        Log.i(TAG, "===== 完整贷款流程测试通过 =====");
    }

    // 2. 模拟审批拒绝流程
    @Test
    public void testRejectedLoanProcess() {

        registerUser();

        assertTrue(applicationDao.addApplication(
                createApplication(APPLY_ID, 10000)));

        assertTrue(applicationDao.updateApplicationStatus(
                APPLY_ID, "已拒绝"));

        LoanApplication result =
                findApplication(APPLY_ID);

        assertNotNull(result);
        assertEquals("已拒绝", result.getStatus());

        assertNull(contractDao.getContractByApplyId(
                APPLY_ID));

        Log.i(TAG, "拒绝流程测试通过，未生成合同");
    }

    // 3. 同一用户提交多笔贷款申请
    @Test
    public void testMultipleApplications() {

        registerUser();

        assertTrue(applicationDao.addApplication(
                createApplication(APPLY_ID, 10000)));

        assertTrue(applicationDao.addApplication(
                createApplication(APPLY_ID_2, 20000)));

        List<LoanApplication> list =
                applicationDao.getApplicationsByUserId(
                        USER_ID);

        assertEquals(2, list.size());

        assertTrue(applicationDao.updateApplicationStatus(
                APPLY_ID, "已通过"));

        LoanApplication first = findApplication(APPLY_ID);
        LoanApplication second = findApplication(APPLY_ID_2);

        assertNotNull(first);
        assertNotNull(second);

        assertEquals("已通过", first.getStatus());
        assertEquals("待审核", second.getStatus());

        Log.i(TAG, "多笔申请独立状态更新测试通过");
    }

    // 4. 数据库重新连接后的持久化验证
    @Test
    public void testPersistenceAfterReopen() {

        registerUser();

        assertTrue(applicationDao.addApplication(
                createApplication(APPLY_ID, 10000)));

        assertTrue(applicationDao.updateApplicationStatus(
                APPLY_ID, "已通过"));

        // 重新创建DAO对象
        UserDao newUserDao = new UserDao(context);

        ApplicationDao newApplicationDao =
                new ApplicationDao(context);

        User user = newUserDao.getUserByPhone(PHONE);

        assertNotNull(user);
        assertEquals(USER_ID, user.getUserId());

        List<LoanApplication> list =
                newApplicationDao.getApplicationsByUserId(
                        USER_ID);

        assertEquals(1, list.size());

        assertEquals(APPLY_ID,
                list.get(0).getApplyId());

        assertEquals("已通过",
                list.get(0).getStatus());

        Log.i(TAG, "数据库重新连接后数据保持一致");
    }

    // 清理专用测试数据
    private void cleanTestData() {

        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            // 先删除合同
            db.delete("contract",
                    "contract_id = ?",
                    new String[]{CONTRACT_ID});

            // 再删除贷款申请
            db.delete("loan_apply",
                    "apply_id = ? OR apply_id = ?",
                    new String[]{APPLY_ID, APPLY_ID_2});

            // 最后删除用户
            db.delete("user",
                    "user_id = ?",
                    new String[]{USER_ID});

        } finally {
            helper.close();
        }
    }

    @After
    public void tearDown() {
        cleanTestData();
    }
}

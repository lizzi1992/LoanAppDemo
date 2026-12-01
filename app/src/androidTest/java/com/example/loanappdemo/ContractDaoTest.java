
package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.ContractDao;
import com.example.loanappdemo.db.DatabaseHelper;
import com.example.loanappdemo.model.Contract;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ContractDaoTest {

    private Context context;
    private ContractDao contractDao;

    private final String TEST_ID = "TEST_CONTRACT_001";
    private final String TEST_APPLY = "TEST_CONTRACT_APPLY";
    private final String SIGN_TIME = "2026-11-28 10:00:00";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        contractDao = new ContractDao(context);
        cleanTestData();
    }

    // 构造测试合同
    private Contract createContract() {
        Contract contract = new Contract();

        contract.setContractId(TEST_ID);
        contract.setApplyId(TEST_APPLY);
        contract.setContractAmount(10000.0);
        contract.setSignTime(null);
        contract.setStatus(0);

        return contract;
    }

    // 1. 正常新增合同
    @Test
    public void testAddContract() {
        assertTrue(contractDao.AddContract(
                createContract()));

        Log.i("DAO_TEST", "新增合同测试通过");
    }

    // 2. 重复合同编号
    @Test
    public void testDuplicateContract() {
        assertTrue(contractDao.AddContract(
                createContract()));

        assertFalse(contractDao.AddContract(
                createContract()));

        Log.i("DAO_TEST", "重复合同编号检测通过");
    }

    // 3. 根据申请编号查询合同
    @Test
    public void testGetContractByApplyId() {
        assertTrue(contractDao.AddContract(
                createContract()));

        Contract result =
                contractDao.getContractByApplyId(TEST_APPLY);

        assertNotNull(result);
        assertEquals(TEST_ID, result.getContractId());

        Log.i("DAO_TEST", "合同查询测试通过");
    }

    // 4. 查询不存在的合同
    @Test
    public void testContractNotFound() {
        assertNull(contractDao.getContractByApplyId(
                TEST_APPLY));

        Log.i("DAO_TEST", "不存在合同查询测试通过");
    }

    // 5. 初始合同状态
    @Test
    public void testInitialContractStatus() {
        assertTrue(contractDao.AddContract(
                createContract()));

        Contract result =
                contractDao.getContractByApplyId(TEST_APPLY);

        assertNotNull(result);
        assertEquals(0, result.getStatus());

        Log.i("DAO_TEST", "初始未签约状态正确");
    }

    // 6. 正常签约
    @Test
    public void testSignContract() {
        assertTrue(contractDao.AddContract(
                createContract()));

        Contract before =
                contractDao.getContractByApplyId(TEST_APPLY);

        assertNotNull(before);
        assertEquals(0, before.getStatus());

        Log.i("CONTRACT_TEST",
                "签约前状态：" + before.getStatus());

        assertTrue(contractDao.signContract(
                TEST_ID, SIGN_TIME));

        Contract after =
                contractDao.getContractByApplyId(TEST_APPLY);

        assertNotNull(after);
        assertEquals(1, after.getStatus());
        assertEquals(SIGN_TIME, after.getSignTime());

        Log.i("CONTRACT_TEST",
                "签约后状态：" + after.getStatus());

        Log.i("CONTRACT_TEST",
                "签约时间：" + after.getSignTime());
    }

    // 7. 防止重复签约
    @Test
    public void testRepeatedSigning() {
        assertTrue(contractDao.AddContract(
                createContract()));

        assertTrue(contractDao.signContract(
                TEST_ID, SIGN_TIME));

        assertFalse(contractDao.signContract(
                TEST_ID, "2026-11-28 11:00:00"));

        Contract result =
                contractDao.getContractByApplyId(TEST_APPLY);

        assertNotNull(result);
        assertEquals(1, result.getStatus());
        assertEquals(SIGN_TIME, result.getSignTime());

        Log.i("DAO_TEST", "重复签约拦截测试通过");
    }

    // 8. 签约不存在的合同
    @Test
    public void testSignNonexistentContract() {
        assertFalse(contractDao.signContract(
                TEST_ID, SIGN_TIME));

        Log.i("DAO_TEST", "不存在合同签约测试通过");
    }

    // 9. 合同数据一致性
    @Test
    public void testContractDataConsistency() {
        Contract contract = createContract();

        assertTrue(contractDao.AddContract(contract));

        Contract result =
                contractDao.getContractByApplyId(TEST_APPLY);

        assertNotNull(result);

        assertEquals(contract.getContractId(),
                result.getContractId());

        assertEquals(contract.getApplyId(),
                result.getApplyId());

        assertEquals(contract.getContractAmount(),
                result.getContractAmount(), 0.001);

        assertEquals(contract.getStatus(),
                result.getStatus());

        assertEquals(contract.getSignTime(),
                result.getSignTime());

        Log.i("DAO_TEST", "合同数据一致性测试通过");
    }

    // 清理指定测试合同
    private void cleanTestData() {
        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            db.delete("contract",
                    "contract_id = ?",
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

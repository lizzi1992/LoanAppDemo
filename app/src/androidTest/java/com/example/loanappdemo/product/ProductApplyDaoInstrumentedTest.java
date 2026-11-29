package com.example.loanappdemo.product;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.ApplicationDao;
import com.example.loanappdemo.dao.ProductDao;
import com.example.loanappdemo.db.DatabaseHelper;
import com.example.loanappdemo.model.LoanApplication;
import com.example.loanappdemo.model.LoanProduct;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.Locale;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ProductApplyDaoInstrumentedTest {

    private static final String TAG_PERF = "PERF_TEST";
    private static final String TEST_USER_ID = "U_TEST_GAO_001";

    private Context appContext;
    private ProductDao productDao;
    private ApplicationDao applicationDao;

    @Before
    public void setUp() {
        appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        productDao = new ProductDao(appContext);
        applicationDao = new ApplicationDao(appContext);
        cleanTestApplications();
    }

    @After
    public void tearDown() {
        cleanTestApplications();
    }

    private void cleanTestApplications() {
        DatabaseHelper helper = new DatabaseHelper(appContext);
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_APPLY, "user_id = ?", new String[]{TEST_USER_ID});
        db.close();
    }

    @Test
    public void testGetAvailableProducts_containsDefaultP001() {
        List<LoanProduct> products = productDao.getAvailableProducts();
        assertNotNull(products);
        assertFalse(products.isEmpty());

        boolean foundP001 = false;
        for (LoanProduct p : products) {
            assertEquals(1, p.getStatus());
            if ("P001".equals(p.getProductId())) {
                foundP001 = true;
                assertEquals("极速贷", p.getProductName());
                assertEquals(1000.0, p.getMinAmount(), 0.001);
                assertEquals(50000.0, p.getMaxAmount(), 0.001);
            }
        }
        assertTrue("未找到默认初始化产品 P001", foundP001);
    }

    @Test
    public void testAddApplication_successAndDefaultStatus() {
        LoanApplication app = LoanApplyValidator.buildApplication(TEST_USER_ID, "P001", 10000.0, 12);
        boolean added = applicationDao.addApplication(app);
        assertTrue(added);

        List<LoanApplication> savedList = applicationDao.getApplicationsByUserId(TEST_USER_ID);
        assertNotNull(savedList);
        assertEquals(1, savedList.size());
        assertEquals(app.getApplyId(), savedList.get(0).getApplyId());
        assertEquals("待审核", savedList.get(0).getStatus());
    }

    @Test
    public void testAddApplication_duplicateApplyIdRejected() {
        LoanApplication app = LoanApplyValidator.buildApplication(TEST_USER_ID, "P001", 5000.0, 6);
        assertTrue(applicationDao.addApplication(app));
        assertFalse("重复 apply_id 应插入失败", applicationDao.addApplication(app));
    }

    @Test
    public void testPerformance_productListAndApplySubmit() {
        int iterations = 100;

        long startProductNs = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            List<LoanProduct> list = productDao.getAvailableProducts();
            assertNotNull(list);
        }
        double totalProductMs = (System.nanoTime() - startProductNs) / 1_000_000.0;
        double avgProductMs = totalProductMs / iterations;
        Log.i(TAG_PERF, String.format(Locale.CHINA,
                "[仪器性能测试] 产品列表查询 %d 次：总耗时 %.3f ms，平均耗时 %.3f ms",
                iterations, totalProductMs, avgProductMs));

        long startApplyNs = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            LoanApplication app = LoanApplyValidator.buildApplication(TEST_USER_ID, "P001", 10000.0, 12);
            assertTrue(applicationDao.addApplication(app));
        }
        double totalApplyMs = (System.nanoTime() - startApplyNs) / 1_000_000.0;
        double avgApplyMs = totalApplyMs / iterations;
        Log.i(TAG_PERF, String.format(Locale.CHINA,
                "[仪器性能测试] 借款申请提交 %d 次：总耗时 %.3f ms，平均耗时 %.3f ms",
                iterations, totalApplyMs, avgApplyMs));

        assertTrue(avgProductMs <= 300.0);
        assertTrue(avgApplyMs <= 500.0);
    }
}

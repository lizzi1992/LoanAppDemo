
package com.example.loanappdemo;

import android.content.Context;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.ProductDao;
import com.example.loanappdemo.db.DatabaseHelper;
import com.example.loanappdemo.model.LoanProduct;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ProductDaoTest {

    private Context context;
    private ProductDao productDao;

    private final String TEST_ID = "TEST_PRODUCT_001";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        productDao = new ProductDao(context);
        cleanTestData();
    }

    // 测试返回列表不为null
    @Test
    public void testProductListNotNull() {
        List<LoanProduct> products =
                productDao.getAvailableProducts();

        assertNotNull(products);

        Log.i("DAO_TEST", "产品列表查询成功");
    }

    // 测试初始产品存在
    @Test
    public void testInitialProductExists() {
        LoanProduct product = findProduct("P001");

        assertNotNull(product);

        Log.i("DAO_TEST", "初始产品P001查询成功");
    }

    // 测试只返回上架产品
    @Test
    public void testOnlyAvailableProducts() {
        List<LoanProduct> products =
                productDao.getAvailableProducts();

        assertFalse(products.isEmpty());

        for (LoanProduct product : products) {
            assertEquals(1, product.getStatus());
        }

        Log.i("DAO_TEST", "上架产品筛选测试通过");
    }

    // 测试产品字段一致性
    @Test
    public void testProductDataConsistency() {
        insertTestProduct(1);

        LoanProduct product = findProduct(TEST_ID);

        assertNotNull(product);

        assertEquals(TEST_ID, product.getProductId());
        assertEquals("测试贷款产品", product.getProductName());
        assertEquals(1000.0, product.getMinAmount(), 0.001);
        assertEquals(50000.0, product.getMaxAmount(), 0.001);
        assertEquals(0.05, product.getInterestRate(), 0.001);
        assertEquals(12, product.getTerm());
        assertEquals(1, product.getStatus());

        Log.i("DAO_TEST", "产品数据一致性测试通过");
    }

    // 测试下架产品不会出现在列表中
    @Test
    public void testOfflineProductExcluded() {
        insertTestProduct(0);

        assertNull(findProduct(TEST_ID));

        Log.i("DAO_TEST", "下架产品过滤测试通过");
    }

    // 测试新增上架产品能够被查询
    @Test
    public void testNewAvailableProduct() {
        insertTestProduct(1);

        assertNotNull(findProduct(TEST_ID));

        Log.i("DAO_TEST", "新增上架产品查询成功");
    }

    // 从产品列表中查找指定产品
    private LoanProduct findProduct(String productId) {
        List<LoanProduct> products =
                productDao.getAvailableProducts();

        for (LoanProduct product : products) {
            if (productId.equals(product.getProductId())) {
                return product;
            }
        }

        return null;
    }

    // 插入专用测试产品
    private void insertTestProduct(int status) {
        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            ContentValues values = new ContentValues();

            values.put("product_id", TEST_ID);
            values.put("product_name", "测试贷款产品");
            values.put("min_amount", 1000);
            values.put("max_amount", 50000);
            values.put("interest_rate", 0.05);
            values.put("term", 12);
            values.put("status", status);

            long result = db.insert(
                    "loan_product", null, values);

            assertTrue(result != -1);

        } finally {
            helper.close();
        }
    }

    // 清理指定测试产品
    private void cleanTestData() {
        DatabaseHelper helper = new DatabaseHelper(context);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            db.delete("loan_product",
                    "product_id = ?",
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

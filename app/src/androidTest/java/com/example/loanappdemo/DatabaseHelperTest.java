
package com.example.loanappdemo;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.db.DatabaseHelper;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {

    private DatabaseHelper helper;
    private SQLiteDatabase db;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    // 测试数据库是否成功打开
    @Test
    public void testDatabaseOpen() {
        assertNotNull(db);
        assertTrue(db.isOpen());
        Log.i("DB_TEST", "数据库打开成功");
    }

    // 测试用户表
    @Test
    public void testUserTable() {
        assertTrue(tableExists("user"));
        Log.i("DB_TEST", "用户表创建成功");
    }

    // 测试贷款产品表
    @Test
    public void testProductTable() {
        assertTrue(tableExists("loan_product"));
        Log.i("DB_TEST", "贷款产品表创建成功");
    }

    // 测试贷款申请表
    @Test
    public void testApplyTable() {
        assertTrue(tableExists("loan_apply"));
        Log.i("DB_TEST", "贷款申请表创建成功");
    }

    // 测试合同表
    @Test
    public void testContractTable() {
        assertTrue(tableExists("contract"));
        Log.i("DB_TEST", "合同表创建成功");
    }

    // 测试初始化产品数据
    @Test
    public void testInitialProduct() {
        try (Cursor cursor = db.rawQuery(
                "SELECT * FROM loan_product WHERE product_id = ?",
                new String[]{"P001"})) {

            assertTrue(cursor.moveToFirst());

            Log.i("DB_TEST", "初始产品P001存在");
        }
    }

    // 判断指定数据表是否存在
    private boolean tableExists(String tableName) {
        try (Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master " +
                        "WHERE type='table' AND name=?",
                new String[]{tableName})) {

            return cursor.moveToFirst();
        }
    }

    @After
    public void tearDown() {
        if (helper != null) {
            helper.close();
        }
    }
}

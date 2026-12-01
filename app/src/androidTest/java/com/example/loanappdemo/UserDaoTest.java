
package com.example.loanappdemo;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loanappdemo.dao.UserDao;
import com.example.loanappdemo.db.DatabaseHelper;
import com.example.loanappdemo.model.User;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class UserDaoTest {

    private UserDao userDao;
    private Context context;

    private final String TEST_ID = "TEST_USER_001";
    private final String TEST_PHONE = "19900009901";

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        userDao = new UserDao(context);
        cleanTestData();
    }

    // 构造测试用户
    private User createUser() {
        User user = new User();
        user.setUserId(TEST_ID);
        user.setUserName("测试用户");
        user.setPhone(TEST_PHONE);
        user.setIdCard("110101200001010011");
        user.setStatus(0);
        return user;
    }

    // 测试正常新增用户
    @Test
    public void testAddUser() {
        assertTrue(userDao.addUser(createUser()));
        Log.i("DAO_TEST", "新增用户测试通过");
    }

    // 测试重复用户编号
    @Test
    public void testDuplicateUser() {
        assertTrue(userDao.addUser(createUser()));
        assertFalse(userDao.addUser(createUser()));

        Log.i("DAO_TEST", "重复用户测试通过");
    }

    // 测试根据手机号查询
    @Test
    public void testGetUserByPhone() {
        assertTrue(userDao.addUser(createUser()));

        User result = userDao.getUserByPhone(TEST_PHONE);

        assertNotNull(result);
        assertEquals(TEST_ID, result.getUserId());

        Log.i("DAO_TEST", "手机号查询测试通过");
    }

    // 测试查询不存在的用户
    @Test
    public void testUserNotFound() {
        assertNull(userDao.getUserByPhone(TEST_PHONE));

        Log.i("DAO_TEST", "不存在用户查询测试通过");
    }

    // 测试数据存储一致性
    @Test
    public void testUserDataConsistency() {
        User user = createUser();
        assertTrue(userDao.addUser(user));

        User result = userDao.getUserByPhone(TEST_PHONE);

        assertNotNull(result);
        assertEquals(user.getUserId(), result.getUserId());
        assertEquals(user.getUserName(), result.getUserName());
        assertEquals(user.getPhone(), result.getPhone());
        assertEquals(user.getIdCard(), result.getIdCard());
        assertEquals(user.getStatus(), result.getStatus());

        Log.i("DAO_TEST", "用户数据一致性测试通过");
    }

    // 测试冻结用户状态
    @Test
    public void testFrozenUser() {
        User user = createUser();
        user.setStatus(1);

        assertTrue(userDao.addUser(user));

        User result = userDao.getUserByPhone(TEST_PHONE);

        assertNotNull(result);
        assertEquals(1, result.getStatus());

        Log.i("DAO_TEST", "冻结状态存储测试通过");
    }

    // 仅清理指定测试用户
    private void cleanTestData() {
        DatabaseHelper helper = new DatabaseHelper(context);
        try {
            SQLiteDatabase db = helper.getWritableDatabase();

            db.delete("user",
                    "user_id = ?",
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

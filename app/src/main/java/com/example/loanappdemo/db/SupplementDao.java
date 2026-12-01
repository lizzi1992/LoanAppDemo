package com.example.loanappdemo.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.loanappdemo.db.SupplementDatabaseHelper;
import com.example.loanappdemo.model.Supplement;

public class SupplementDao {

    private final SupplementDatabaseHelper dbHelper;

    public SupplementDao(Context context) {

        dbHelper = new SupplementDatabaseHelper(context);
    }

    // 保存补充资料，初始状态为未确认
    public boolean addSupplement(Supplement supplement) {

        if (supplement == null
                || supplement.getSupplementId() == null
                || supplement.getApplyId() == null
                || supplement.getUserId() == null
                || supplement.getContent() == null
                || supplement.getContent().trim().isEmpty()
                || supplement.getSubmitTime() == null) {

            return false;
        }

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        try {

            ContentValues values = new ContentValues();

            values.put("supplement_id",
                    supplement.getSupplementId());

            values.put("apply_id",
                    supplement.getApplyId());

            values.put("user_id",
                    supplement.getUserId());

            values.put("content",
                    supplement.getContent());

            values.put("submit_time",
                    supplement.getSubmitTime());

            values.put("submit_status", 0);

            long rowId = db.insert(
                    SupplementDatabaseHelper.TABLE_SUPPLEMENT,
                    null,
                    values
            );

            return rowId != -1;

        } finally {

            db.close();
        }
    }

    // 更新补充资料的提交结果
    public boolean updateSubmitStatus(
            String supplementId,
            int status) {

        if (supplementId == null
                || (status != 1 && status != -1)) {

            return false;
        }

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        try {

            ContentValues values = new ContentValues();

            values.put("submit_status", status);

            int rows = db.update(
                    SupplementDatabaseHelper.TABLE_SUPPLEMENT,
                    values,
                    "supplement_id=? AND submit_status=0",
                    new String[]{supplementId}
            );

            return rows > 0;

        } finally {

            db.close();
        }
    }

    // 查询某个用户某笔申请最新提交成功的补件资料
    public Supplement getLatestSupplement(
            String applyId,
            String userId) {

        if (applyId == null || userId == null) {
            return null;
        }

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        Cursor cursor = null;

        try {

            cursor = db.query(
                    SupplementDatabaseHelper.TABLE_SUPPLEMENT,
                    null,
                    "apply_id=? AND user_id=? AND submit_status=1",
                    new String[]{applyId, userId},
                    null,
                    null,
                    "rowid DESC",
                    "1"
            );

            if (!cursor.moveToFirst()) {
                return null;
            }

            Supplement supplement = new Supplement();

            supplement.setSupplementId(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "supplement_id")));

            supplement.setApplyId(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "apply_id")));

            supplement.setUserId(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "user_id")));

            supplement.setContent(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "content")));

            supplement.setSubmitTime(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "submit_time")));

            return supplement;

        } finally {

            if (cursor != null) {
                cursor.close();
            }

            db.close();
        }
    }
}
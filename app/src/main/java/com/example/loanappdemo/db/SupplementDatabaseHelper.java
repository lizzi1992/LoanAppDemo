package com.example.loanappdemo.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SupplementDatabaseHelper
        extends SQLiteOpenHelper {

    private static final String DATABASE_NAME =
            "Supplement.db";

    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_SUPPLEMENT =
            "supplement";

    public SupplementDatabaseHelper(Context context) {
        super(context, DATABASE_NAME,
                null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE " + TABLE_SUPPLEMENT + " (" +
                        "supplement_id TEXT PRIMARY KEY, " +
                        "apply_id TEXT NOT NULL, " +
                        "user_id TEXT NOT NULL, " +
                        "content TEXT NOT NULL, " +
                        "submit_time TEXT NOT NULL, " +
                        "submit_status INTEGER DEFAULT 0" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {
        // 当前数据库为初始版本，暂不需要升级
    }
}
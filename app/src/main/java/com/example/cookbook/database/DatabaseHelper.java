package com.example.cookbook.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * [S] Tạo bảng, bật khóa ngoại, nâng version.
 * Mọi tên bảng/cột phải khai báo thành hằng số ở đây.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "cookbook.db";
    public static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // TODO(S): tạo 8 bảng theo README mục 5.3, sau đó gọi SeedData
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO(S): xử lý khi nâng DB_VERSION
    }
}

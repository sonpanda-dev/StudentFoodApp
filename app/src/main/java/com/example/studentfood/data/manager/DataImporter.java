package com.example.studentfood.data.manager;

import android.content.Context;

public class DataImporter {
    private static DataImporter instance;

    private DataImporter(Context context) {}

    public static synchronized DataImporter getInstance(Context context) {
        if (instance == null) instance = new DataImporter(context);
        return instance;
    }

    public boolean isDataImported() {
        return true;
    }

    public void importPosts() {}
    public void importComments() {}
}

package com.example.u_taste.repository;

import android.content.Context;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.dao.SaleDao;
import com.example.u_taste.model.Sale;

import java.util.concurrent.Executors;

public class SaleRepository {

    private final SaleDao saleDao;

    public SaleRepository(Context context) {
        saleDao = AppDatabase.getDatabase(context).saleDao();
    }

    public void insert(Sale sale, Runnable callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            saleDao.insert(sale);
            if (callback != null) callback.run();
        });
    }
}

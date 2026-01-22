package com.example.u_taste.utils;

import android.view.View;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Utils {


    public static void showActionMessage(View view, String action) {

        String dateTime = new SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.getDefault()).format(new Date());


        String message = "Successfull action : " + action + " — " + dateTime;


        Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG);


        snackbar.setBackgroundTint(0xFF323232);
        snackbar.setTextColor(0xFFFFFFFF);


        snackbar.show();
    }
}

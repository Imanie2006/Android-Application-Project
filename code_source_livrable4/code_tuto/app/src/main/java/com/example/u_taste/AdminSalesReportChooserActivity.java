package com.example.u_taste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.example.u_taste.dao.UserDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class AdminSalesReportChooserActivity extends BaseActivity {

    private TextView tvTitle;
    private ListView lvChoices;

    private AppDatabase db;
    private UserDao userDao;

    private final List<User> waiterList = new ArrayList<>();
    private final List<String> displayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_sales_report_chooser);

        tvTitle = findViewById(R.id.tvAdminChooserTitle);
        lvChoices = findViewById(R.id.lvAdminChoices);

        db = AppDatabase.getDatabase(this);
        userDao = db.userDao();

        loadWaiters();

        lvChoices.setOnItemClickListener((parent, view, position, id) -> {
            String selected = displayList.get(position);

            if (selected.equals("GLOBAL SALES SUMMARY")) {
                Intent i = new Intent(this, SalesSummaryActivity.class);
                i.putExtra("reportType", "GLOBAL");
                startActivity(i);
            } else {
                // A specific waiter was selected
                User waiter = waiterList.get(position - 1); // offset by 1 because global is first

                Intent i = new Intent(this, SalesSummaryActivity.class);
                i.putExtra("reportType", "WAITER_OTHER");
                i.putExtra("waiterUsername", waiter.getUsername());
                i.putExtra("waiterDisplayName", waiter.getFirstName());
                startActivity(i);
            }
        });
    }

    private void loadWaiters() {
        Executors.newSingleThreadExecutor().execute(() -> {

            List<User> allWaiters = userDao.getUsersByRole(UserRole.WAITER);

            waiterList.clear();
            displayList.clear();

            // Add the first main option
            displayList.add("GLOBAL SALES SUMMARY");

            // Add each waiter
            waiterList.addAll(allWaiters);
            for (User w : allWaiters) {
                displayList.add(w.getFirstName() + " Sales Summary");
            }

            runOnUiThread(() -> {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        R.layout.admin_chooser_list_item,
                        R.id.tvOptionText,
                        displayList
                );
                lvChoices.setAdapter(adapter);
            });
        });
    }
}

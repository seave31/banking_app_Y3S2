package com.example.banking_app_y3s2;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import com.example.banking_app_y3s2.utils.SessionManager;
import com.example.banking_app_y3s2.views.activity.DashboardActivity;
import com.example.banking_app_y3s2.views.activity.MainActivity;
import com.onesignal.Continue;
import com.onesignal.OneSignal;

import org.json.JSONObject;

public class BankingApplication extends Application {
    // Default OneSignal App ID constant (can also be configured in res/values/strings.xml)
    public static final String ONESIGNAL_APP_ID = "4675aecf-978b-44ab-a7e1-22aa295c8a65";

    @Override
    public void onCreate() {
        super.onCreate();

        OneSignal.initWithContext(
                this,
                ONESIGNAL_APP_ID
        );

        // Request notification permission prompt
        OneSignal.getNotifications().requestPermission(false, Continue.none());

        // Display notifications even when the app is running in the foreground (e.g. Money Received notifications)
        OneSignal.getNotifications().addForegroundLifecycleListener(event -> {
            Log.d("OneSignal", "Foreground Notification: " + event.getNotification().getTitle());
            event.getNotification().display();
        });

        // Handle notification user click (works both when app is running or closed)
        OneSignal.getNotifications().addClickListener(event -> {
            Log.d("OneSignal", "Notification Clicked: " + event.getNotification().getTitle());

            JSONObject additionalData = event.getNotification().getAdditionalData();
            if (additionalData != null) {
                Log.d("OneSignal", "Additional Data: " + additionalData);

                String type = additionalData.optString("type", "");
                String transactionId = additionalData.optString("transaction_id", "");

                // Check session login state
                SessionManager sessionManager = new SessionManager(getApplicationContext());
                String token = sessionManager.getToken();

                Intent intent;
                if (token != null && !token.isEmpty()) {
                    // Logged in: navigate to Dashboard Activity & History tab
                    intent = new Intent(getApplicationContext(), DashboardActivity.class);
                    if ("MONEY_RECEIVED".equalsIgnoreCase(type) || !transactionId.isEmpty()) {
                        intent.putExtra("open_fragment", "history");
                        intent.putExtra("transaction_id", transactionId);
                    }
                } else {
                    // Not logged in: navigate to Main Activity (Login screen)
                    intent = new Intent(getApplicationContext(), MainActivity.class);
                }

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });
    }
}

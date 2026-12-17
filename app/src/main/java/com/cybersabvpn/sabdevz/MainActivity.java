package com.cybersabvpn.sabdevz;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.cybersabvpn.sabdevz.activities.OpenVPNClient;
import com.cybersabvpn.sabdevz.activities.webActivity;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView menuimg;
    private boolean isImageRotated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        slideNavigationView();
        welcomeDialog();
    }

    private void slideNavigationView() {
        drawerLayout = findViewById(R.id.drawer);
        navigationView = findViewById(R.id.drawerNavigationView);
        menuimg = findViewById(R.id.btn_menu);
        menuimg.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(navigationView)) {
                drawerLayout.openDrawer(navigationView);
                menuimg.animate().rotation(90).setDuration(300).start();
                isImageRotated = true;
            } else {
                drawerLayout.closeDrawer(navigationView);
            }
        });
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_item_privacy) {
                startActivity(new Intent(MainActivity.this, webActivity.class).putExtra("mConfigPanelRenew", "https://sabrinavpn.store"));
            } else if (id == R.id.menu_telegeram) {
                String url = "https://t.me/your_telegram_channel";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }  // Handle settings action


            drawerLayout.closeDrawers();
            return true;
        });
        drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                // Called during sliding
            }

            @Override
            public void onDrawerOpened(View drawerView) {
                // Drawer is fully opened
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                // Reset image rotation to normal when drawer closes
                if (isImageRotated) {
                    menuimg.animate().rotation(0).setDuration(300).start();
                    isImageRotated = false;
                }
            }

            @Override
            public void onDrawerStateChanged(int newState) {
                // State changed (e.g., idle, dragging)
            }
        });
    }

    private void welcomeDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);

        dialogBuilder.setTitle("Join us on Telegram?")
                .setMessage("We have a Telegram channel")
                .setIcon(R.drawable.ic_app_icon)
                .setNegativeButton("LATER", null)
                .setPositiveButton("YES PLEASE", null)
                .setCancelable(true);

        AlertDialog dialog = dialogBuilder.create();

        dialog.show();

        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.colorAccent));
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = "https://t.me/your_telegram_channel";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
                dialog.dismiss();
            }
        });

        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.colorAccent));
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar item clicks
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayout.isDrawerOpen(navigationView)) {
                drawerLayout.closeDrawer(navigationView);
            } else {
                drawerLayout.openDrawer(navigationView);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
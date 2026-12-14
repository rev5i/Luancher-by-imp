package com.example.simplelauncher;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recycler;
    private LinearLayout dock;
    private GestureDetector gestures;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recycler = findViewById(R.id.recycler);
        dock = findViewById(R.id.dock);
        recycler.setLayoutManager(new GridLayoutManager(this, 4));

        gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (vy < -1000) {
                    showDrawer(true);
                    return true;
                }
                return false;
            }

            // ضغطة مطولة على الشاشة: تغيير الخلفية
            @Override
            public void onLongPress(MotionEvent e) {
                startActivity(Intent.createChooser(
                        new Intent(Intent.ACTION_SET_WALLPAPER), "الخلفية"));
            }
        });
        findViewById(R.id.root).setOnTouchListener((v, e) -> gestures.onTouchEvent(e));
    }

    @Override
    protected void onResume() {
        super.onResume();
        recycler.setAdapter(new AppAdapter(loadApps()));
        loadDock();
    }

    // الضغط على زر Home وإحنا داخل اللانشر: يقفل قائمة التطبيقات
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        showDrawer(false);
    }

    private void showDrawer(boolean show) {
        recycler.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void loadDock() {
        dock.removeAllViews();
        PackageManager pm = getPackageManager();
        Intent[] intents = {
                new Intent(Intent.ACTION_DIAL),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER),
                new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        };
        for (Intent i : intents) {
            ResolveInfo r = pm.resolveActivity(i, 0);
            if (r == null) continue;
            View v = getLayoutInflater().inflate(R.layout.item_app, dock, false);
            v.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            ((ImageView) v.findViewById(R.id.app_icon)).setImageDrawable(r.loadIcon(pm));
            ((TextView) v.findViewById(R.id.app_name)).setText(r.loadLabel(pm));
            v.setOnClickListener(x -> startActivity(i));
            dock.addView(v);
        }
    }

    private List<AppInfo> loadApps() {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<AppInfo> list = new ArrayList<>();
        for (ResolveInfo r : pm.queryIntentActivities(intent, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            list.add(new AppInfo(r.loadLabel(pm).toString(), pkg, r.loadIcon(pm)));
        }
        Collections.sort(list, (a, b) -> a.label.compareToIgnoreCase(b.label));
        return list;
    }

    @Override
    public void onBackPressed() {
        showDrawer(false);
    }
}

package com.example.simplelauncher;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AppAdapter extends RecyclerView.Adapter<AppAdapter.Holder> {
    private final List<AppInfo> apps;

    public AppAdapter(List<AppInfo> apps) {
        this.apps = apps;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_app, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        AppInfo app = apps.get(position);
        h.name.setText(app.label);
        h.icon.setImageDrawable(app.icon);

        // ضغطة: فتح التطبيق
        h.itemView.setOnClickListener(v -> {
            Context c = v.getContext();
            Intent i = c.getPackageManager().getLaunchIntentForPackage(app.packageName);
            if (i != null) c.startActivity(i);
        });

        // ضغطة مطولة: معلومات التطبيق (حذف / إعدادات)
        h.itemView.setOnLongClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:" + app.packageName));
            v.getContext().startActivity(i);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;

        Holder(View v) {
            super(v);
            icon = v.findViewById(R.id.app_icon);
            name = v.findViewById(R.id.app_name);
        }
    }
}

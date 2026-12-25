package com.example.launcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {
    private ListView list;
    private List<ResolveInfo> apps;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        list = new ListView(this);
        list.setOnItemClickListener((parent, view, position, id) -> {
            ResolveInfo app = apps.get(position);
            startActivity(new Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(new ComponentName(app.activityInfo.packageName, app.activityInfo.name))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        setContentView(list);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        apps = pm.queryIntentActivities(intent, 0);
        apps.removeIf(a -> a.activityInfo.packageName.equals(getPackageName()));
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));

        List<String> names = new ArrayList<>();
        for (ResolveInfo app : apps) names.add(app.loadLabel(pm).toString());
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    @Override
    public void onBackPressed() {
        // A home screen has nowhere to go back to.
    }
}

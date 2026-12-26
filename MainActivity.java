package com.kb13.launcher;

import android.app.ListActivity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends ListActivity {
    private List<ResolveInfo> apps;

    @Override
    protected void onResume() {
        super.onResume();
        PackageManager pm = getPackageManager();
        apps = pm.queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        apps.removeIf(a -> a.activityInfo.packageName.equals(getPackageName()));
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));

        List<CharSequence> names = new ArrayList<>();
        for (ResolveInfo app : apps) names.add(app.loadLabel(pm));
        setListAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    @Override
    protected void onListItemClick(ListView list, View view, int position, long id) {
        ResolveInfo app = apps.get(position);
        startActivity(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(app.activityInfo.packageName, app.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @Override
    public void onBackPressed() {
        // A home screen has nowhere to go back to.
    }
}

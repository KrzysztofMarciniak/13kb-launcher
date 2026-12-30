package com.kb13.launcher;                    // required: app identity

import android.app.ListActivity;              // screen with a built-in list
import android.content.Intent;                // find and open apps
import android.content.pm.PackageManager;     // ask what's installed
import android.content.pm.ResolveInfo;        // one app entry
import android.view.View;                     // required by click signature
import android.widget.ArrayAdapter;           // text to list rows
import android.widget.ListView;               // required by click signature
import java.util.List;                        // holds the apps

public class MainActivity extends ListActivity {   // no layout file needed
    private List<ResolveInfo> apps;                // needed on click

    @Override                                      // optional: typo check
    protected void onResume() {                    // refreshes after installs
        super.onResume();                          // required
        PackageManager pm = getPackageManager();   // used three times
        apps = pm.queryIntentActivities(           // launchable apps
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));   // A to Z
        setListAdapter(new ArrayAdapter<>(this,    // show names
                android.R.layout.simple_list_item_1,
                apps.stream().map(a -> a.loadLabel(pm)).toArray(CharSequence[]::new)));  // replaces loop
    }

    @Override
    protected void onListItemClick(ListView list, View view, int position, long id) {  // tap
        ResolveInfo app = apps.get(position);                   // tapped app
        startActivity(new Intent(Intent.ACTION_MAIN)            // open it
                .addCategory(Intent.CATEGORY_LAUNCHER)          // resumes like a normal launch
                .setClassName(app.activityInfo.packageName, app.activityInfo.name)  // target
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));      // its own task
    }

    @Override
    public void onBackPressed() {}   // stops older Android closing home
}

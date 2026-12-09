package com.obelus.brauzer;

import android.accounts.Account;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONObject;

/** Obelus Brauzer sites: мои сайты, создание, редактирование, удаление. */
public class SitesActivity extends Base {
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFFFFFFF);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 16);
        root.setPadding(p, p, p, p);
        sv.addView(root);
        root.addView(U.text(this, getString(R.string.sites_title), 22, true, 0xFF111111));
        Button add = U.btn(this, getString(R.string.new_site));
        add.setOnClickListener(v -> startActivity(new Intent(this, SiteBuilderActivity.class)));
        root.addView(add, U.lp(this, -1, U.dp(this, 52), 8));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        setContentView(sv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        list.removeAllViews();
        Account a = Acc.active(this);
        if (a == null) { list.addView(U.text(this, getString(R.string.need_account), 16, false, 0xFF666666)); return; }
        for (final JSONObject s : Sites.list(this)) {
            if (!s.optString("owner").equals(a.name)) continue;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(U.round(this, 0xFFF4F4FA, 16));
            row.setPadding(U.dp(this, 14), U.dp(this, 10), U.dp(this, 10), U.dp(this, 10));
            LinearLayout tx = new LinearLayout(this);
            tx.setOrientation(LinearLayout.VERTICAL);
            tx.addView(U.text(this, s.optString("title"), 17, true, 0xFF111111));
            tx.addView(U.text(this, Sites.address(s), 13, false, U.PURPLE));
            row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1));
            TextView del = U.text(this, "✕", 22, true, 0xFFB00020);
            del.setPadding(U.dp(this, 14), 0, U.dp(this, 8), 0);
            del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage(getString(R.string.delete) + "?")
                    .setPositiveButton(R.string.delete, (d, w) -> { Sites.remove(this, s.optString("id")); onResume(); })
                    .setNegativeButton(R.string.cancel, null).show());
            row.addView(del);
            row.setOnClickListener(v -> startActivity(new Intent(this, SiteBuilderActivity.class).putExtra("id", s.optString("id"))));
            list.addView(row, U.lp(this, -1, -2, 6));
        }
    }
}

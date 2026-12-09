package com.obelus.brauzer;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class AccountsActivity extends Base {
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
        root.addView(U.text(this, getString(R.string.accounts), 22, true, 0xFF111111));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        Button add = U.btn(this, getString(R.string.add_account));
        add.setOnClickListener(v -> startActivity(new Intent(this, AuthActivity.class)));
        root.addView(add, U.lp(this, -1, U.dp(this, 52), 8));
        setContentView(sv);
    }

    @Override protected void onResume() { super.onResume(); rebuild(); }

    private void rebuild() {
        list.removeAllViews();
        Account[] all = Acc.all(this);
        Account act = Acc.active(this);
        if (all.length == 0) list.addView(U.text(this, getString(R.string.no_accounts), 16, false, 0xFF666666), U.lp(this, -2, -2, 12));
        for (final Account a : all) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(U.round(this, 0xFFF4F4FA, 18));
            card.setPadding(U.dp(this, 12), U.dp(this, 12), U.dp(this, 12), U.dp(this, 12));

            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            ImageView ic = new ImageView(this);
            Bitmap b = U.fromDataUri(Acc.data(this, a, Const.K_ICON));
            String nm = Acc.data(this, a, Const.K_NAME);
            ic.setImageBitmap(b != null ? b : U.letter(nm.isEmpty() ? "?" : nm.substring(0, 1).toUpperCase(), 160));
            U.clipRound(ic, U.dp(this, 14));
            top.addView(ic, new LinearLayout.LayoutParams(U.dp(this, 52), U.dp(this, 52)));
            LinearLayout tx = new LinearLayout(this);
            tx.setOrientation(LinearLayout.VERTICAL);
            tx.setPadding(U.dp(this, 12), 0, 0, 0);
            boolean isAct = act != null && act.name.equals(a.name);
            tx.addView(U.text(this, nm + (isAct ? "  ● " + getString(R.string.active) : ""), 17, true, 0xFF111111));
            tx.addView(U.text(this, a.name, 13, false, 0xFF555555));
            String t = Acc.data(this, a, Const.K_TITLE);
            if (!t.isEmpty()) tx.addView(U.text(this, t, 13, false, U.PURPLE));
            top.addView(tx);
            card.addView(top);

            LinearLayout row = new LinearLayout(this);
            Button sw = U.btn(this, getString(R.string.switch_acc));
            sw.setOnClickListener(v -> { Acc.setActive(this, a); rebuild(); });
            Button aip = U.btn(this, getString(R.string.show_aip));
            aip.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("AIP")
                    .setMessage(Acc.data(this, a, Const.K_AIP)).setPositiveButton(R.string.ok, null).show());
            Button del = U.btn(this, getString(R.string.delete));
            del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage(R.string.confirm_delete)
                    .setPositiveButton(R.string.delete, (d, w) ->
                            AccountManager.get(this).removeAccount(a, this, f -> runOnUiThread(this::rebuild), null))
                    .setNegativeButton(R.string.cancel, null).show());
            for (Button bt : new Button[]{sw, aip, del}) row.addView(bt, new LinearLayout.LayoutParams(0, U.dp(this, 44), 1));
            card.addView(row, U.lp(this, -1, -2, 2));
            list.addView(card, U.lp(this, -1, -2, 6));
        }
    }
}

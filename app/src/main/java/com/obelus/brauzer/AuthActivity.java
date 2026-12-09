package com.obelus.brauzer;

import android.accounts.Account;
import android.accounts.AccountAuthenticatorActivity;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

/** Экран создания аккаунта. Работает и из браузера, и из «Настройки → Аккаунты → Добавить аккаунт». */
public class AuthActivity extends AccountAuthenticatorActivity {
    static final String[] APPS = {"Gmail", "Google", "Yandex", "Outlook", "Obelus"};
    static final String[] DOMAINS = {"gmail.com", "google.com", "yandex.ru", "outlook.com", "obelus.app"};

    private String aip = Acc.genAip();
    private String iconData = "";
    private ImageView iconView;

    @Override protected void attachBaseContext(Context c) { super.attachBaseContext(Base.wrap(c)); }

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        final String savedLang = getSharedPreferences(Const.PREFS, 0).getString("lang", "ru");

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFFFFFFF);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 18);
        root.setPadding(p, p, p, p);
        sv.addView(root);

        root.addView(U.text(this, getString(R.string.create_account), 24, true, 0xFF111111));

        root.addView(U.text(this, getString(R.string.choose_lang), 13, false, 0xFF666666), U.lp(this, -2, -2, 4));
        final Spinner lang = new Spinner(this);
        lang.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Const.LANG_NAMES));
        int sel = 0;
        for (int i = 0; i < Const.LANG_CODES.length; i++) if (Const.LANG_CODES[i].equals(savedLang)) sel = i;
        lang.setSelection(sel, false);
        lang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) {
                if (!Const.LANG_CODES[pos].equals(savedLang)) {
                    getSharedPreferences(Const.PREFS, 0).edit().putString("lang", Const.LANG_CODES[pos]).apply();
                    recreate();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> a) {}
        });
        root.addView(lang);

        final EditText email = U.edit(this, getString(R.string.email));
        root.addView(email, U.lp(this, -1, -2, 6));

        root.addView(U.text(this, getString(R.string.choose_app), 13, false, 0xFF666666), U.lp(this, -2, -2, 4));
        final Spinner app = new Spinner(this);
        app.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, APPS));
        root.addView(app);

        final EditText name = U.edit(this, getString(R.string.acc_name));
        root.addView(name, U.lp(this, -1, -2, 6));
        final EditText title = U.edit(this, getString(R.string.acc_title));
        root.addView(title, U.lp(this, -1, -2, 6));

        iconView = new ImageView(this);
        iconView.setImageResource(R.drawable.ic_account);
        U.clipRound(iconView, U.dp(this, 20));
        root.addView(iconView, U.lp(this, U.dp(this, 80), U.dp(this, 80), 6));
        Button pick = U.btn(this, getString(R.string.pick_icon));
        pick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*");
            startActivityForResult(i, 11);
        });
        root.addView(pick, U.lp(this, -2, U.dp(this, 44), 6));

        root.addView(U.text(this, getString(R.string.aip_label), 13, false, 0xFF666666), U.lp(this, -2, -2, 4));
        TextView aipView = U.text(this, aip, 20, true, U.PURPLE);
        aipView.setTextIsSelectable(true);
        root.addView(aipView, U.lp(this, -2, -2, 4));

        Button save = U.btn(this, getString(R.string.save));
        save.setOnClickListener(v -> {
            String em = email.getText().toString().trim();
            String nm = name.getText().toString().trim();
            if (em.isEmpty() || nm.isEmpty()) { toast(getString(R.string.fill_required)); return; }
            if (!em.contains("@")) em = em + "@" + DOMAINS[app.getSelectedItemPosition()];
            Account acc = new Account(em, Const.TYPE);
            Bundle ud = new Bundle();
            ud.putString(Const.K_NAME, nm);
            ud.putString(Const.K_TITLE, title.getText().toString().trim());
            ud.putString(Const.K_APP, APPS[app.getSelectedItemPosition()]);
            ud.putString(Const.K_ICON, iconData);
            ud.putString(Const.K_AIP, aip);
            ud.putString(Const.K_LANG, Const.LANG_CODES[lang.getSelectedItemPosition()]);
            AccountManager am = AccountManager.get(this);
            for (Account x : am.getAccountsByType(Const.TYPE)) if (x.name.equals(em)) { toast(getString(R.string.acc_exists)); return; }
            if (!am.addAccountExplicitly(acc, null, ud)) { toast(getString(R.string.acc_failed)); return; }
            Acc.setActive(this, acc);
            Bundle res = new Bundle();
            res.putString(AccountManager.KEY_ACCOUNT_NAME, acc.name);
            res.putString(AccountManager.KEY_ACCOUNT_TYPE, Const.TYPE);
            setAccountAuthenticatorResult(res); // ответ в системные настройки (AccountAuthenticatorResponse)
            setResult(RESULT_OK);
            finish();
        });
        root.addView(save, U.lp(this, -1, U.dp(this, 52), 10));
        setContentView(sv);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == 11 && res == RESULT_OK && data != null && data.getData() != null) {
            try {
                iconData = U.toDataUri(this, data.getData(), 96);
                Bitmap b = U.fromDataUri(iconData);
                if (b != null) iconView.setImageBitmap(b);
            } catch (Exception e) { toast(e.getMessage()); }
        }
    }

    private void toast(String t) { Toast.makeText(this, t, Toast.LENGTH_SHORT).show(); }
}

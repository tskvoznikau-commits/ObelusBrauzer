package com.obelus.brauzer;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

public class Base extends Activity {
    static Context wrap(Context c) {
        String l = c.getSharedPreferences(Const.PREFS, 0).getString("lang", "ru");
        Locale loc = Locale.forLanguageTag(l);
        Configuration cfg = new Configuration(c.getResources().getConfiguration());
        cfg.setLocale(loc);
        cfg.setLayoutDirection(loc);
        return c.createConfigurationContext(cfg);
    }

    @Override protected void attachBaseContext(Context c) { super.attachBaseContext(wrap(c)); }
}

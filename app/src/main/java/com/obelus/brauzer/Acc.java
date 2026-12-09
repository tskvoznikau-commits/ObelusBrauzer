package com.obelus.brauzer;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import java.security.SecureRandom;
import java.util.*;

final class Acc {
    static Account[] all(Context c) { return AccountManager.get(c).getAccountsByType(Const.TYPE); }

    static Account active(Context c) {
        Account[] a = all(c);
        String n = c.getSharedPreferences(Const.PREFS, 0).getString(Const.ACTIVE, null);
        for (Account x : a) if (x.name.equals(n)) return x;
        if (a.length > 0) { setActive(c, a[0]); return a[0]; }
        return null;
    }

    static void setActive(Context c, Account a) {
        c.getSharedPreferences(Const.PREFS, 0).edit().putString(Const.ACTIVE, a.name).apply();
    }

    static String data(Context c, Account a, String key) {
        String v = AccountManager.get(c).getUserData(a, key);
        return v == null ? "" : v;
    }

    /** 3 случайные буквы + 9 цифр + 5 спецзнаков, перемешанные. */
    static String genAip() {
        SecureRandom r = new SecureRandom();
        String L = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz", D = "0123456789", S = "!@#$%&*?+=-";
        List<Character> l = new ArrayList<>();
        for (int i = 0; i < 3; i++) l.add(L.charAt(r.nextInt(L.length())));
        for (int i = 0; i < 9; i++) l.add(D.charAt(r.nextInt(D.length())));
        for (int i = 0; i < 5; i++) l.add(S.charAt(r.nextInt(S.length())));
        Collections.shuffle(l, r);
        StringBuilder sb = new StringBuilder();
        for (char ch : l) sb.append(ch);
        return sb.toString();
    }
}

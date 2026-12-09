package com.obelus.brauzer;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Хранилище сайтов (локально на устройстве, SharedPreferences). */
final class Sites {
    static final String[] EXT = {"o", "bour", "bpi", "frtm"};

    static List<JSONObject> list(Context c) {
        List<JSONObject> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(c.getSharedPreferences(Const.PREFS, 0).getString("sites", "[]"));
            for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o != null) l.add(o); }
        } catch (JSONException ignored) {}
        return l;
    }

    private static void saveList(Context c, List<JSONObject> l) {
        c.getSharedPreferences(Const.PREFS, 0).edit().putString("sites", new JSONArray(l).toString()).apply();
    }

    static String address(JSONObject s) { return s.optString("name") + "." + s.optString("ext"); }

    static JSONObject byAddress(Context c, String ad) {
        ad = ad.trim().toLowerCase();
        for (JSONObject s : list(c)) if (address(s).equals(ad)) return s;
        return null;
    }

    static JSONObject byId(Context c, String id) {
        for (JSONObject s : list(c)) if (s.optString("id").equals(id)) return s;
        return null;
    }

    static void put(Context c, JSONObject site) {
        List<JSONObject> l = list(c);
        boolean found = false;
        for (int i = 0; i < l.size(); i++)
            if (l.get(i).optString("id").equals(site.optString("id"))) { l.set(i, site); found = true; }
        if (!found) l.add(site);
        saveList(c, l);
    }

    static void remove(Context c, String id) {
        List<JSONObject> l = list(c);
        for (Iterator<JSONObject> it = l.iterator(); it.hasNext(); ) if (it.next().optString("id").equals(id)) it.remove();
        saveList(c, l);
    }

    static boolean isSiteAddress(String s) {
        int i = s.lastIndexOf('.');
        if (i <= 0) return false;
        String e = s.substring(i + 1).toLowerCase();
        for (String x : EXT) if (x.equals(e)) return true;
        return false;
    }

    static String normName(String n) {
        return n.trim().toLowerCase().replaceAll("\\s+", "-").replaceAll("[^\\p{L}\\p{N}-]", "");
    }

    static String themesText(JSONObject s) {
        JSONArray t = s.optJSONArray("themes");
        StringBuilder sb = new StringBuilder();
        if (t != null) for (int i = 0; i < t.length(); i++) sb.append(i > 0 ? ", " : "").append(t.optString(i));
        return sb.toString();
    }

    /** Приблизительный поиск: вхождение слова или опечатка (расстояние Левенштейна). */
    static List<JSONObject> search(Context c, String q) {
        String[] toks = q.toLowerCase().trim().split("\\s+");
        final Map<JSONObject, Integer> score = new HashMap<>();
        for (JSONObject s : list(c)) {
            String hay = (s.optString("title") + " " + s.optString("name") + " " + themesText(s)).toLowerCase();
            String[] words = hay.split("[^\\p{L}\\p{N}]+");
            int sc = 0;
            for (String t : toks) {
                if (t.isEmpty()) continue;
                if (hay.contains(t)) { sc += 3; continue; }
                for (String w : words)
                    if (!w.isEmpty() && lev(t, w) <= Math.max(1, t.length() / 4)) { sc += 1; break; }
            }
            if (sc > 0) score.put(s, sc);
        }
        List<JSONObject> r = new ArrayList<>(score.keySet());
        Collections.sort(r, (a, b) -> score.get(b) - score.get(a));
        return r;
    }

    static int lev(String a, String b) {
        int[] p = new int[b.length() + 1], n = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) p[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            n[0] = i;
            for (int j = 1; j <= b.length(); j++)
                n[j] = Math.min(Math.min(n[j - 1] + 1, p[j] + 1), p[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            int[] t = p; p = n; n = t;
        }
        return p[b.length()];
    }
}

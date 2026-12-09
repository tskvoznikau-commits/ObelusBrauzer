package com.obelus.brauzer;

import android.accounts.Account;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.*;
import org.json.*;
import java.util.*;

/** Конструктор сайта: обложка, название, адрес, расширение, до 5 тем, элементы. */
public class SiteBuilderActivity extends Base {
    private String id, coverData = "", owner;
    private final List<JSONObject> items = new ArrayList<>();
    private EditText title, name, themes;
    private Spinner ext;
    private ImageView coverView;
    private LinearLayout itemsBox;
    private int pickTarget; // 1 = обложка, 2 = картинка в сайте

    @Override
    protected void onCreate(Bundle st) {
        super.onCreate(st);
        Account acc = Acc.active(this);
        if (acc == null) {
            Toast.makeText(this, R.string.need_account, Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }
        owner = acc.name;
        id = getIntent().getStringExtra("id");
        JSONObject site = id == null ? null : Sites.byId(this, id);
        if (site != null && !owner.equals(site.optString("owner"))) { finish(); return; }
        if (site == null) id = UUID.randomUUID().toString();

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFFFFFFF);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 16);
        root.setPadding(p, p, p, p);
        sv.addView(root);
        root.addView(U.text(this, getString(R.string.builder_title), 22, true, 0xFF111111));

        coverView = new ImageView(this);
        coverView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        coverView.setBackground(U.round(this, 0xFFE6E4F8, 18));
        U.clipRound(coverView, U.dp(this, 18));
        root.addView(coverView, U.lp(this, -1, U.dp(this, 150), 6));
        Button cb = U.btn(this, getString(R.string.cover));
        cb.setOnClickListener(v -> pick(1));
        root.addView(cb, U.lp(this, -1, U.dp(this, 46), 4));

        title = U.edit(this, getString(R.string.site_title));
        root.addView(title, U.lp(this, -1, -2, 6));
        name = U.edit(this, getString(R.string.site_name));
        root.addView(name, U.lp(this, -1, -2, 6));
        root.addView(U.text(this, getString(R.string.extension), 13, false, 0xFF666666), U.lp(this, -2, -2, 4));
        ext = new Spinner(this);
        String[] labels = {".o", ".bour", ".bpi", getString(R.string.ext_frtm)};
        ext.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        root.addView(ext);
        themes = U.edit(this, getString(R.string.themes_hint));
        root.addView(themes, U.lp(this, -1, -2, 6));

        itemsBox = new LinearLayout(this);
        itemsBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(itemsBox);

        addBtn(root, R.string.add_link, () -> ask(getString(R.string.add_link), new String[]{getString(R.string.label), getString(R.string.url)}, false, v -> addItem("link", v[0], v[1], "")));
        addBtn(root, R.string.add_download, () -> ask(getString(R.string.add_download), new String[]{getString(R.string.label), getString(R.string.file_url)}, false, v -> addItem("dl", v[0], v[1], "")));
        addBtn(root, R.string.add_image, () -> pick(2));
        addBtn(root, R.string.add_text, () -> ask(getString(R.string.add_text), new String[]{getString(R.string.text)}, true, v -> addItem("text", v[0], "", "")));
        addBtn(root, R.string.add_divider, () -> addItem("hr", "", "", ""));
        addBtn(root, R.string.add_space, () -> addItem("space", "", "", ""));
        addBtn(root, R.string.add_empty, () -> addItem("empty", "", "", ""));

        Button pub = U.btn(this, getString(site == null ? R.string.publish : R.string.update));
        pub.setOnClickListener(v -> publish());
        root.addView(pub, U.lp(this, -1, U.dp(this, 54), 12));
        setContentView(sv);

        if (site != null) {
            title.setText(site.optString("title"));
            name.setText(site.optString("name"));
            themes.setText(Sites.themesText(site));
            for (int i = 0; i < Sites.EXT.length; i++) if (Sites.EXT[i].equals(site.optString("ext"))) ext.setSelection(i);
            coverData = site.optString("cover");
            JSONArray ia = site.optJSONArray("items");
            if (ia != null) for (int i = 0; i < ia.length(); i++) if (ia.optJSONObject(i) != null) items.add(ia.optJSONObject(i));
        }
        refreshCover();
        refreshItems();
    }

    private interface Run { void go(); }
    private interface Vals { void got(String[] v); }

    private void addBtn(LinearLayout root, int res, final Run r) {
        Button b = new Button(this);
        b.setText(res);
        b.setAllCaps(false);
        b.setTextColor(U.PURPLE);
        b.setBackground(U.round(this, 0xFFE9E7FA, 14));
        b.setOnClickListener(v -> r.go());
        root.addView(b, U.lp(this, -1, U.dp(this, 46), 3));
    }

    private void ask(String ttl, String[] hints, boolean multi, final Vals cb) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 16);
        box.setPadding(p, p, p, 0);
        final EditText[] f = new EditText[hints.length];
        for (int i = 0; i < hints.length; i++) {
            f[i] = U.edit(this, hints[i]);
            if (multi) { f[i].setSingleLine(false); f[i].setMinLines(4); f[i].setGravity(Gravity.TOP); f[i].setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE); }
            box.addView(f[i], U.lp(this, -1, -2, 4));
        }
        new AlertDialog.Builder(this).setTitle(ttl).setView(box)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    String[] v = new String[f.length];
                    for (int i = 0; i < f.length; i++) v[i] = f[i].getText().toString().trim();
                    cb.got(v);
                }).setNegativeButton(R.string.cancel, null).show();
    }

    private void addItem(String t, String a, String b, String d) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", t); o.put("a", a); o.put("b", b); o.put("d", d);
            items.add(o);
        } catch (JSONException ignored) {}
        refreshItems();
    }

    private void pick(int target) {
        pickTarget = target;
        startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 21);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req != 21 || res != RESULT_OK || data == null || data.getData() == null) return;
        try {
            if (pickTarget == 1) { coverData = U.toDataUri(this, data.getData(), 1000); refreshCover(); }
            else addItem("img", "", "", U.toDataUri(this, data.getData(), 800));
        } catch (Exception e) { Toast.makeText(this, String.valueOf(e.getMessage()), Toast.LENGTH_LONG).show(); }
    }

    private void refreshCover() {
        Bitmap b = U.fromDataUri(coverData);
        if (b != null) coverView.setImageBitmap(b);
    }

    private String label(JSONObject o) {
        switch (o.optString("t")) {
            case "link": return "🔗 " + o.optString("a") + "  →  " + o.optString("b");
            case "dl": return "⬇ " + o.optString("a") + "  →  " + o.optString("b");
            case "img": return "🖼 " + getString(R.string.item_image);
            case "text": return "📝 " + o.optString("a");
            case "hr": return "— " + getString(R.string.item_divider);
            case "space": return "␣ " + getString(R.string.item_space);
            default: return "∅ " + getString(R.string.item_empty);
        }
    }

    private void refreshItems() {
        itemsBox.removeAllViews();
        for (int i = 0; i < items.size(); i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(U.round(this, 0xFFF4F4FA, 12));
            row.setPadding(U.dp(this, 10), U.dp(this, 6), U.dp(this, 6), U.dp(this, 6));
            TextView t = U.text(this, label(items.get(i)), 14, false, 0xFF111111);
            t.setMaxLines(2);
            row.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(mini("↑", () -> { if (idx > 0) { Collections.swap(items, idx, idx - 1); refreshItems(); } }));
            row.addView(mini("↓", () -> { if (idx < items.size() - 1) { Collections.swap(items, idx, idx + 1); refreshItems(); } }));
            row.addView(mini("✕", () -> { items.remove(idx); refreshItems(); }));
            itemsBox.addView(row, U.lp(this, -1, -2, 3));
        }
    }

    private TextView mini(String s, final Run r) {
        TextView t = U.text(this, s, 20, true, U.PURPLE);
        t.setPadding(U.dp(this, 12), U.dp(this, 6), U.dp(this, 12), U.dp(this, 6));
        t.setOnClickListener(v -> r.go());
        return t;
    }

    private void publish() {
        String ttl = title.getText().toString().trim();
        String nm = Sites.normName(name.getText().toString());
        if (coverData.isEmpty()) { Toast.makeText(this, R.string.cover_required, Toast.LENGTH_SHORT).show(); return; }
        if (ttl.isEmpty() || nm.isEmpty()) { Toast.makeText(this, R.string.fill_required, Toast.LENGTH_SHORT).show(); return; }
        List<String> th = new ArrayList<>();
        for (String x : themes.getText().toString().split(",")) if (!x.trim().isEmpty()) th.add(x.trim());
        if (th.size() > 5) { Toast.makeText(this, R.string.themes_max, Toast.LENGTH_SHORT).show(); return; }
        String ex = Sites.EXT[ext.getSelectedItemPosition()];
        JSONObject same = Sites.byAddress(this, nm + "." + ex);
        if (same != null && !same.optString("id").equals(id)) { Toast.makeText(this, R.string.address_taken, Toast.LENGTH_SHORT).show(); return; }
        try {
            JSONObject s = new JSONObject();
            s.put("id", id); s.put("owner", owner); s.put("title", ttl); s.put("name", nm); s.put("ext", ex);
            s.put("cover", coverData); s.put("themes", new JSONArray(th)); s.put("items", new JSONArray(items));
            s.put("updated", System.currentTimeMillis());
            Sites.put(this, s);
            notifyDone(ttl, nm + "." + ex);
        } catch (JSONException e) { Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show(); return; }
        Toast.makeText(this, R.string.published, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void notifyDone(String ttl, String addr) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel("sites", "Sites", NotificationManager.IMPORTANCE_DEFAULT));
            Notification n = new Notification.Builder(this, "sites").setSmallIcon(R.drawable.ic_account)
                    .setContentTitle(getString(R.string.published)).setContentText(ttl + " — " + addr).build();
            nm.notify((int) (System.currentTimeMillis() % 100000), n);
        } catch (Exception ignored) {}
    }
}

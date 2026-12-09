package com.obelus.brauzer;

import android.Manifest;
import android.accounts.Account;
import android.app.DownloadManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
import java.net.URLEncoder;
import java.util.List;

public class MainActivity extends Base {
    private EditText exact, fuzzy;
    private ScrollView home, resScroll;
    private LinearLayout homeList, results;
    private WebView web;
    private ImageView avatar;
    private Button fab;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        int p = U.dp(this, 12);
        root.setPadding(p, p, p, 0);

        // верхняя панель: аккаунт | название | Obelus Brauzer sites
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        avatar = new ImageView(this);
        U.clipRound(avatar, U.dp(this, 12));
        avatar.setOnClickListener(v -> startActivity(new Intent(this,
                Acc.all(this).length == 0 ? AuthActivity.class : AccountsActivity.class)));
        bar.addView(avatar, new LinearLayout.LayoutParams(U.dp(this, 42), U.dp(this, 42)));
        TextView title = U.text(this, getString(R.string.app_name), 18, true, 0xFF111111);
        title.setGravity(Gravity.CENTER);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        ImageView sitesBtn = new ImageView(this);
        sitesBtn.setImageResource(R.drawable.ic_account);
        sitesBtn.setContentDescription("Obelus Brauzer sites");
        sitesBtn.setOnClickListener(v -> startActivity(new Intent(this, SitesActivity.class)));
        bar.addView(sitesBtn, new LinearLayout.LayoutParams(U.dp(this, 42), U.dp(this, 42)));
        root.addView(bar);

        // маленькая шкала: точный адрес
        exact = U.edit(this, getString(R.string.exact_hint));
        exact.setTextSize(13);
        exact.setImeOptions(EditorInfo.IME_ACTION_GO);
        exact.setOnEditorActionListener((v, a, e) -> { doExact(); return true; });
        root.addView(exact, U.lp(this, -1, U.dp(this, 40), 0));
        // большая шкала: приблизительный поиск
        fuzzy = U.edit(this, getString(R.string.fuzzy_hint));
        fuzzy.setTextSize(17);
        fuzzy.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        fuzzy.setOnEditorActionListener((v, a, e) -> { doFuzzy(); return true; });
        LinearLayout.LayoutParams fp = U.lp(this, -1, U.dp(this, 54), 0);
        fp.topMargin = U.dp(this, 8);
        fp.bottomMargin = U.dp(this, 8);
        root.addView(fuzzy, fp);

        FrameLayout content = new FrameLayout(this);
        home = new ScrollView(this);
        homeList = new LinearLayout(this);
        homeList.setOrientation(LinearLayout.VERTICAL);
        home.addView(homeList);
        resScroll = new ScrollView(this);
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        resScroll.addView(results);
        web = new WebView(this);
        WebSettings ws = web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (url.startsWith("obelusdl:")) { download(Uri.decode(url.substring(9))); return true; }
                return false;
            }
            @Override public void onPageStarted(WebView v, String url, Bitmap f) {
                if (url.startsWith("http")) exact.setText(url);
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> download(url));
        content.addView(home);
        content.addView(resScroll);
        content.addView(web);
        fab = new Button(this);
        fab.setText("+");
        fab.setTextSize(28);
        fab.setTextColor(Color.WHITE);
        GradientDrawable oval = new GradientDrawable();
        oval.setShape(GradientDrawable.OVAL);
        oval.setColor(U.PURPLE);
        fab.setBackground(oval);
        fab.setOnClickListener(v -> startActivity(new Intent(this, SiteBuilderActivity.class)));
        FrameLayout.LayoutParams fl = new FrameLayout.LayoutParams(U.dp(this, 58), U.dp(this, 58), Gravity.BOTTOM | Gravity.END);
        fl.setMargins(0, 0, U.dp(this, 8), U.dp(this, 16));
        content.addView(fab, fl);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        show(home);
        askPermissions();
    }

    @Override protected void onResume() { super.onResume(); updateAvatar(); refreshHome(); }

    private void askPermissions() {
        android.content.SharedPreferences sp = getSharedPreferences(Const.PREFS, 0);
        if (sp.getBoolean("asked", false)) return;
        sp.edit().putBoolean("asked", true).apply();
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.READ_MEDIA_IMAGES}, 1);
        else requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
    }

    private void updateAvatar() {
        Account a = Acc.active(this);
        Bitmap b = null;
        String init = "?";
        if (a != null) {
            b = U.fromDataUri(Acc.data(this, a, Const.K_ICON));
            String n = Acc.data(this, a, Const.K_NAME);
            if (!n.isEmpty()) init = n.substring(0, 1).toUpperCase();
        }
        avatar.setImageBitmap(b != null ? b : U.letter(init, 120));
    }

    private void show(View v) {
        home.setVisibility(v == home ? View.VISIBLE : View.GONE);
        resScroll.setVisibility(v == resScroll ? View.VISIBLE : View.GONE);
        web.setVisibility(v == web ? View.VISIBLE : View.GONE);
        fab.setVisibility(v == home ? View.VISIBLE : View.GONE);
    }

    private void refreshHome() {
        homeList.removeAllViews();
        List<JSONObject> l = Sites.list(this);
        if (l.isEmpty()) homeList.addView(U.text(this, getString(R.string.no_sites), 16, false, 0xFF666666), U.lp(this, -2, -2, 12));
        for (int i = l.size() - 1; i >= 0; i--) homeList.addView(card(l.get(i), 140), U.lp(this, -1, -2, 6));
    }

    private View card(final JSONObject s, int coverDp) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(U.round(this, 0xFFF4F4FA, 18));
        U.clipRound(c, U.dp(this, 18));
        ImageView cv = new ImageView(this);
        cv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap b = U.fromDataUri(s.optString("cover"));
        if (b != null) cv.setImageBitmap(b);
        c.addView(cv, new LinearLayout.LayoutParams(-1, U.dp(this, coverDp)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 12);
        t.setPadding(p, p, p, p);
        t.addView(U.text(this, s.optString("title"), 17, true, 0xFF111111));
        t.addView(U.text(this, Sites.address(s), 13, false, U.PURPLE));
        t.addView(U.text(this, Sites.themesText(s), 12, false, 0xFF666666));
        c.addView(t);
        c.setOnClickListener(v -> openSite(s));
        return c;
    }

    private void openSite(JSONObject s) {
        web.loadDataWithBaseURL(null, SiteRenderer.render(s), "text/html", "utf-8", null);
        show(web);
        exact.setText(Sites.address(s));
    }

    private void doExact() {
        String q = exact.getText().toString().trim();
        if (q.isEmpty()) return;
        JSONObject s = Sites.byAddress(this, q);
        if (s != null) { openSite(s); return; }
        if (Sites.isSiteAddress(q)) { Toast.makeText(this, R.string.not_found, Toast.LENGTH_SHORT).show(); return; }
        if (!q.contains(" ") && q.contains(".")) { loadUrl(q.startsWith("http") ? q : "https://" + q); return; }
        fuzzy.setText(q);
        doFuzzy();
    }

    private void loadUrl(String u) { web.loadUrl(u); show(web); }

    private void doFuzzy() {
        final String q = fuzzy.getText().toString().trim();
        if (q.isEmpty()) { show(home); return; }
        results.removeAllViews();
        List<JSONObject> found = Sites.search(this, q);
        if (!found.isEmpty()) {
            results.addView(U.text(this, getString(R.string.local_results), 14, true, 0xFF666666), U.lp(this, -2, -2, 6));
            for (JSONObject s : found) results.addView(card(s, 90), U.lp(this, -1, -2, 6));
        }
        Button w = U.btn(this, getString(R.string.web_search, q));
        w.setOnClickListener(v -> {
            try { loadUrl("https://duckduckgo.com/?q=" + URLEncoder.encode(q, "UTF-8")); } catch (Exception ignored) {}
        });
        results.addView(w, U.lp(this, -1, U.dp(this, 50), 6));
        show(resScroll);
    }

    private void download(String url) {
        try {
            if (!url.startsWith("http")) return;
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
            String fn = URLUtil.guessFileName(url, null, null);
            r.setTitle(fn);
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fn);
            ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            Toast.makeText(this, R.string.downloading, Toast.LENGTH_SHORT).show();
        } catch (Exception e) { Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show(); }
    }

    @Override
    public void onBackPressed() {
        if (web.getVisibility() == View.VISIBLE && web.canGoBack()) web.goBack();
        else if (home.getVisibility() != View.VISIBLE) { show(home); exact.setText(""); }
        else super.onBackPressed();
    }
}

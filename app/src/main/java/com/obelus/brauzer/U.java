package com.obelus.brauzer;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.Base64;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.*;
import java.io.*;

final class U {
    static final int PURPLE = 0xFF5B4BDB;

    static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    static GradientDrawable round(Context c, int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static Button btn(Context c, String t) {
        Button b = new Button(c);
        b.setText(t);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackground(round(c, PURPLE, 14));
        return b;
    }

    static EditText edit(Context c, String hint) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextColor(0xFF111111);
        e.setHintTextColor(0xFF888888);
        e.setBackground(round(c, 0xFFF0F0F6, 14));
        e.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
        return e;
    }

    static TextView text(Context c, String t, int sp, boolean bold, int color) {
        TextView v = new TextView(c);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    static LinearLayout.LayoutParams lp(Context c, int w, int h, int margin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        int m = dp(c, margin);
        p.setMargins(m, m, m, m);
        return p;
    }

    static void clipRound(View v, final int radiusPx) {
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View x, Outline o) { o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), radiusPx); }
        });
        v.setClipToOutline(true);
    }

    static String toDataUri(Context c, Uri uri, int maxW) throws IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        try (InputStream in = c.getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in, null, o); }
        int s = 1;
        while (o.outWidth / s > maxW * 2) s *= 2;
        o = new BitmapFactory.Options();
        o.inSampleSize = s;
        Bitmap b;
        try (InputStream in = c.getContentResolver().openInputStream(uri)) { b = BitmapFactory.decodeStream(in, null, o); }
        if (b == null) throw new IOException("bad image");
        if (b.getWidth() > maxW) b = Bitmap.createScaledBitmap(b, maxW, Math.max(1, b.getHeight() * maxW / b.getWidth()), true);
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.JPEG, 80, bo);
        return "data:image/jpeg;base64," + Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP);
    }

    static Bitmap fromDataUri(String d) {
        try {
            if (d == null || !d.startsWith("data:")) return null;
            byte[] raw = Base64.decode(d.substring(d.indexOf(',') + 1), Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(raw, 0, raw.length);
        } catch (Exception e) { return null; }
    }

    static Bitmap letter(String s, int px) {
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF8E86E8);
        c.drawRoundRect(0, 0, px, px, px / 3f, px / 3f, p);
        p.setColor(Color.WHITE);
        p.setTextSize(px * 0.5f);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText(s, px / 2f, px / 2f - (p.descent() + p.ascent()) / 2, p);
        return b;
    }
}

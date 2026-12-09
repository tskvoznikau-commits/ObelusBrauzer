package com.obelus.brauzer;

import android.net.Uri;
import android.text.TextUtils;
import org.json.*;

final class SiteRenderer {
    private static String e(String s) { return TextUtils.htmlEncode(s == null ? "" : s); }

    private static String url(String u) {
        u = u == null ? "" : u.trim();
        if (u.startsWith("http://") || u.startsWith("https://")) return u;
        return "https://" + u;
    }

    static String render(JSONObject s) {
        StringBuilder h = new StringBuilder();
        h.append("<!doctype html><html><head><meta charset='utf-8'>")
                .append("<meta name='viewport' content='width=device-width,initial-scale=1'><style>")
                .append("body{margin:0;font-family:sans-serif;background:#f6f6fb;color:#1b1b2f}")
                .append(".w{max-width:640px;margin:0 auto;padding:16px}")
                .append(".cover{width:100%;height:200px;object-fit:cover;border-radius:22px}")
                .append("h1{font-size:26px}")
                .append(".btn{display:block;text-align:center;background:#5B4BDB;color:#fff;text-decoration:none;padding:14px;border-radius:14px;margin:10px 0;font-weight:600}")
                .append(".dl{background:#1f9d6b}img.i{width:100%;border-radius:16px;margin:10px 0}")
                .append("hr{border:0;border-top:2px solid #cfcfe6;margin:18px 0}p{line-height:1.5;white-space:pre-wrap}")
                .append("</style></head><body><div class='w'>");
        String cover = s.optString("cover");
        if (cover.startsWith("data:image/")) h.append("<img class='cover' src='").append(e(cover)).append("'>");
        h.append("<h1>").append(e(s.optString("title"))).append("</h1>");
        JSONArray items = s.optJSONArray("items");
        if (items != null) for (int i = 0; i < items.length(); i++) {
            JSONObject it = items.optJSONObject(i);
            if (it == null) continue;
            switch (it.optString("t")) {
                case "link":
                    h.append("<a class='btn' href='").append(e(url(it.optString("b")))).append("'>").append(e(it.optString("a"))).append("</a>");
                    break;
                case "dl":
                    h.append("<a class='btn dl' href='obelusdl:").append(e(Uri.encode(url(it.optString("b"))))).append("'>⬇ ")
                            .append(e(it.optString("a"))).append("</a>");
                    break;
                case "img":
                    if (it.optString("d").startsWith("data:image/")) h.append("<img class='i' src='").append(e(it.optString("d"))).append("'>");
                    break;
                case "text": h.append("<p>").append(e(it.optString("a"))).append("</p>"); break;
                case "hr": h.append("<hr>"); break;
                case "space": h.append("<div style='height:32px'></div>"); break;
                default: h.append("<div style='height:4px'></div>");
            }
        }
        h.append("</div></body></html>");
        return h.toString();
    }
}

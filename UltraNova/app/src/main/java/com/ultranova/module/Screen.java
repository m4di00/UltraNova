package com.ultranova.module;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Screen {
    private static GradientDrawable round(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(80);
        return d;
    }

    private static TextView text(Context c, String s, float size) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.parseColor("#E6E0E9"));
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 16, 0, 16);
        return t;
    }

    public View view(Context c) {
        // the app first calls this on a background thread to test the module: build no widgets there
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) return new View(c);
        final SharedPreferences prefs = c.getSharedPreferences("cat_game", 0);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(56, 56, 56, 56);
        box.setBackground(round(Color.parseColor("#211F26")));
        box.addView(text(c, "Новое: погладь кота", 22));
        final TextView cat = text(c, "\uD83D\uDC31", 96);
        final TextView score = text(c, "Поглажено: " + prefs.getInt("n", 0), 18);
        box.addView(cat);
        box.addView(score);
        Button b = new Button(c);
        b.setText("Погладить");
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor("#381E72"));
        b.setBackground(round(Color.parseColor("#D0BCFF")));
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                int n = prefs.getInt("n", 0) + 1;
                prefs.edit().putInt("n", n).apply();
                score.setText("Поглажено: " + n);
                cat.setText(n % 10 == 0 ? "\uD83D\uDE3B" : n % 2 == 0 ? "\uD83D\uDC31" : "\uD83D\uDE3A");
            }
        });
        box.addView(b);
        return box;
    }

    private static final String SB = com.ultranova.app.BuildVars.SUPABASE_URL + "/rest/v1/";
    private static final String KEY = com.ultranova.app.BuildVars.SUPABASE_PUBLISHABLE_KEY;

    private static String pref(Context c, String k) {
        return c.getSharedPreferences("ultranova", 0).getString(k, "");
    }

    private static String http(Context c, String method, String path, String body) throws Exception {
        java.net.HttpURLConnection h = (java.net.HttpURLConnection) new java.net.URL(SB + path).openConnection();
        h.setRequestMethod(method);
        h.setConnectTimeout(15000);
        h.setReadTimeout(15000);
        String token = pref(c, "access");
        h.setRequestProperty("apikey", KEY);
        h.setRequestProperty("Authorization", "Bearer " + (token.isEmpty() ? KEY : token));
        h.setRequestProperty("Content-Type", "application/json");
        if (body != null) {
            h.setDoOutput(true);
            h.getOutputStream().write(body.getBytes("UTF-8"));
        }
        if (h.getResponseCode() >= 300) throw new Exception("HTTP " + h.getResponseCode());
        java.util.Scanner in = new java.util.Scanner(h.getInputStream(), "UTF-8").useDelimiter("\\A");
        return in.hasNext() ? in.next() : "";
    }

    /** A real vector icon: heart (filled when liked) or reply arrow. */
    private static android.graphics.drawable.Drawable icon(Context c, boolean heart, boolean filled, int color) {
        int n = (int) (17 * c.getResources().getDisplayMetrics().density);
        android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(n, n, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas g = new android.graphics.Canvas(b);
        g.scale(n / 24f, n / 24f);
        android.graphics.Paint paint = new android.graphics.Paint(1);
        paint.setColor(color);
        paint.setStrokeWidth(2);
        paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        paint.setStyle(filled ? android.graphics.Paint.Style.FILL_AND_STROKE : android.graphics.Paint.Style.STROKE);
        android.graphics.Path path = new android.graphics.Path();
        if (heart) {
            path.moveTo(12, 20);
            path.cubicTo(5, 15, 3, 12, 3, 8.5f);
            path.cubicTo(3, 4, 9, 3, 12, 7);
            path.cubicTo(15, 3, 21, 4, 21, 8.5f);
            path.cubicTo(21, 12, 19, 15, 12, 20);
            path.close();
        } else {
            path.moveTo(9, 6);
            path.lineTo(4, 11);
            path.lineTo(9, 16);
            path.moveTo(4, 11);
            path.lineTo(14, 11);
            path.cubicTo(18, 11, 20, 14, 20, 19);
        }
        g.drawPath(path, paint);
        return new android.graphics.drawable.BitmapDrawable(c.getResources(), b);
    }

    private static TextView pill(Context c, String label, android.graphics.drawable.Drawable icon, int color, String back) {
        float dp = c.getResources().getDisplayMetrics().density;
        TextView t = text(c, label, 13);
        t.setTextColor(color);
        t.setBackground(round(Color.parseColor(back)));
        t.setPadding((int) (12 * dp), (int) (6 * dp), (int) (14 * dp), (int) (6 * dp));
        t.setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null);
        t.setCompoundDrawablePadding((int) (6 * dp));
        return t;
    }

    /** The comment list of the normal comments window, with likes and replies. */
    public View comments(final Context c, final String videoId) {
        final LinearLayout list = new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(32, 16, 32, 16);
        android.widget.ScrollView scroll = new android.widget.ScrollView(c);
        scroll.addView(list);
        list.addView(text(c, "Загрузка…", 15));
        list.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            final Runnable tick = new Runnable() {
                public void run() {
                    load(c, videoId, list);
                    list.postDelayed(this, 4000);
                }
            };
            public void onViewAttachedToWindow(View v) { tick.run(); }
            public void onViewDetachedFromWindow(View v) { list.removeCallbacks(tick); }
        });
        return scroll;
    }

    private void load(final Context c, final String videoId, final LinearLayout list) {
        new Thread() {
            public void run() {
                try {
                    final org.json.JSONArray rows = new org.json.JSONArray(http(c, "GET",
                        "comments?select=id,user_id,username,text,parent_id,comment_likes(user_id)&order=created_at.asc&video_id=eq." + videoId, null));
                    StringBuilder ids = new StringBuilder();
                    for (int i = 0; i < rows.length(); i++) ids.append(i == 0 ? "" : ",").append(rows.getJSONObject(i).optString("user_id"));
                    if (rows.length() > 0) {
                        org.json.JSONArray people = new org.json.JSONArray(http(c, "GET", "profiles?select=id,username&id=in.(" + ids + ")", null));
                        for (int i = 0; i < rows.length(); i++)
                            for (int j = 0; j < people.length(); j++)
                                if (people.getJSONObject(j).optString("id").equals(rows.getJSONObject(i).optString("user_id")))
                                    rows.getJSONObject(i).put("username", people.getJSONObject(j).optString("username"));
                    }
                    final String state = rows.toString();
                    list.post(new Runnable() { public void run() {
                        if (state.equals(list.getTag())) return;
                        list.setTag(state);
                        draw(c, videoId, list, rows);
                    } });
                } catch (Exception e) {
                    toast(c, list, "Не удалось загрузить комментарии");
                }
            }
        }.start();
    }

    private static void toast(final Context c, View v, final String s) {
        v.post(new Runnable() { public void run() { android.widget.Toast.makeText(c, s, 0).show(); } });
    }

    private void send(final Context c, final String videoId, final LinearLayout list, final String method, final String path, final String body) {
        new Thread() {
            public void run() {
                try {
                    if (body != null && path.equals("comments")) {
                        org.json.JSONObject o = new org.json.JSONObject(body);
                        o.put("username", new org.json.JSONArray(http(c, "GET", "profiles?select=username&id=eq." + pref(c, "uid"), null)).getJSONObject(0).getString("username"));
                        http(c, method, path, o.toString());
                    } else {
                        http(c, method, path, body);
                    }
                    load(c, videoId, list);
                } catch (Exception e) {
                    toast(c, list, "Не получилось. Войдите и подтвердите почту");
                }
            }
        }.start();
    }

    private void draw(final Context c, final String videoId, final LinearLayout list, org.json.JSONArray rows) {
        list.removeAllViews();
        if (rows.length() == 0) list.addView(text(c, "Пока нет комментариев", 15));
        for (int i = 0; i < rows.length(); i++) {
            org.json.JSONObject m = rows.optJSONObject(i);
            if (!m.isNull("parent_id")) continue;
            row(c, videoId, list, m, false);
            for (int j = 0; j < rows.length(); j++) {
                org.json.JSONObject r = rows.optJSONObject(j);
                if (m.optString("id").equals(r.optString("parent_id"))) row(c, videoId, list, r, true);
            }
        }
    }

    private void row(final Context c, final String videoId, final LinearLayout list, final org.json.JSONObject m, boolean reply) {
        final String me = pref(c, "uid");
        final String id = m.optString("id");
        final String top = reply ? m.optString("parent_id") : id;
        boolean found = false;
        org.json.JSONArray likes = m.optJSONArray("comment_likes");
        for (int i = 0; likes != null && i < likes.length(); i++)
            if (me.equals(likes.optJSONObject(i).optString("user_id"))) found = true;
        final boolean liked = found;

        float dp = c.getResources().getDisplayMetrics().density;
        LinearLayout line = new LinearLayout(c);
        line.setPadding((int) ((reply ? 48 : 0) * dp), (int) (7 * dp), 0, (int) (7 * dp));
        String author = m.optString("username", "user");
        TextView avatar = text(c, author.isEmpty() ? "?" : author.substring(0, 1).toUpperCase(), 15);
        avatar.setBackground(round(Color.parseColor("#4F378B")));
        avatar.setPadding(0, 0, 0, 0);
        int size = (int) ((reply ? 28 : 36) * dp);
        line.addView(avatar, new LinearLayout.LayoutParams(size, size));
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding((int) (12 * dp), 0, 0, 0);
        TextView who = text(c, author, 13);
        who.setTextColor(Color.parseColor("#D0BCFF"));
        who.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView body = text(c, m.optString("text"), 14);
        who.setGravity(Gravity.START);
        body.setGravity(Gravity.START);
        who.setPadding(0, 0, 0, 0);
        body.setPadding(0, (int) (2 * dp), 0, 0);
        box.addView(who);
        box.addView(body);
        LinearLayout actions = new LinearLayout(c);
        int red = Color.parseColor(liked ? "#FFB4AB" : "#CAC4D0");
        TextView like = pill(c, String.valueOf(likes == null ? 0 : likes.length()), icon(c, true, liked, red), red, liked ? "#5C2B33" : "#2B2930");
        int violet = Color.parseColor("#D0BCFF");
        TextView answer = pill(c, "Ответить", icon(c, false, false, violet), violet, "#2B2930");
        actions.setPadding(0, (int) (8 * dp), 0, 0);
        actions.addView(like);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-2, -2);
        gap.leftMargin = (int) (8 * dp);
        actions.addView(answer, gap);
        box.addView(actions);
        line.addView(box, new LinearLayout.LayoutParams(0, -2, 1));
        list.addView(line);

        like.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (me.isEmpty()) { toast(c, list, "Войдите в аккаунт"); return; }
                if (liked) send(c, videoId, list, "DELETE", "comment_likes?comment_id=eq." + id + "&user_id=eq." + me, null);
                else send(c, videoId, list, "POST", "comment_likes", "{\"comment_id\":\"" + id + "\",\"user_id\":\"" + me + "\"}");
            }
        });
        answer.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (me.isEmpty()) { toast(c, list, "Войдите в аккаунт"); return; }
                final android.widget.EditText input = new android.widget.EditText(c);
                input.setText("@" + m.optString("username") + " ");
                input.setSelection(input.length());
                new android.app.AlertDialog.Builder(c).setTitle("Ответ").setView(input).setNegativeButton("Отмена", null)
                    .setPositiveButton("Отправить", new android.content.DialogInterface.OnClickListener() {
                        public void onClick(android.content.DialogInterface d, int w) {
                            String s = input.getText().toString().trim();
                            if (s.isEmpty()) return;
                            try {
                                org.json.JSONObject o = new org.json.JSONObject().put("video_id", videoId).put("user_id", me)
                                    .put("text", s).put("parent_id", top).put("is_reply", true);
                                send(c, videoId, list, "POST", "comments", o.toString());
                            } catch (org.json.JSONException e) {
                                toast(c, list, "Не получилось");
                            }
                        }
                    }).show();
            }
        });
    }
}

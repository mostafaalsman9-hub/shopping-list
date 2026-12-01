package com.mano.shoplist;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import org.json.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#07140C"), CARD = Color.parseColor("#102A1A"), ACC = Color.parseColor("#4ADE80"),
            TXT = Color.parseColor("#EAFFF1"), SUB = Color.parseColor("#86B99B"), RED = Color.parseColor("#F87171");
    SharedPreferences sp; LinearLayout body; JSONArray arr = new JSONArray(); EditText in, qty; TextView cnt;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { arr = new JSONArray(sp.getString("c", "[]")); } catch (Exception e) { arr = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🛒 قائمة المشتريات", 28, ACC, true));
        cnt = tv("", 14, SUB, false); c.addView(cnt);
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        in = new EditText(this); in.setHint("اكتب الصنف"); in.setTextColor(TXT); in.setHintTextColor(SUB); in.setSingleLine(true); in.setImeOptions(EditorInfo.IME_ACTION_DONE); r.addView(in, new LinearLayout.LayoutParams(0, -2, 1));
        qty = new EditText(this); qty.setHint("الكمية"); qty.setTextColor(TXT); qty.setHintTextColor(SUB); qty.setSingleLine(true); qty.setInputType(InputType.TYPE_CLASS_TEXT); r.addView(qty, new LinearLayout.LayoutParams(dp(80), -2));
        TextView add = tv("＋", 22, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setBackground(bg(ACC, 12)); LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(dp(48), dp(44)); ap.setMarginStart(dp(8)); r.addView(add, ap);
        add.setOnClickListener(v -> add()); in.setOnEditorActionListener((v, a, e) -> { add(); return true; });
        c.addView(r, lp(12));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(6));
        setContentView(sv); render();
    }

    void save() { sp.edit().putString("c", arr.toString()).apply(); render(); }

    void add() {
        String s = in.getText().toString().trim(); if (s.isEmpty()) return;
        try { JSONObject o = new JSONObject(); o.put("n", s); o.put("q", qty.getText().toString().trim()); o.put("x", false); arr.put(o); } catch (Exception e) {}
        in.setText(""); qty.setText(""); save();
    }

    void render() {
        body.removeAllViews();
        int left = 0, tot = arr.length();
        for (int i = 0; i < tot; i++) if (!arr.optJSONObject(i).optBoolean("x")) left++;
        cnt.setText(tot == 0 ? "القائمة فاضية" : "فاضل " + left + " من " + tot);
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < tot; i++) {
            final JSONObject o = arr.optJSONObject(i); if (o == null) continue;
            boolean x = o.optBoolean("x"); if ((pass == 0) == x) continue;
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(12), dp(8), dp(12), dp(8)); c.setBackground(bg(CARD, 12));
            CheckBox cb = new CheckBox(this); cb.setChecked(x); cb.setOnClickListener(v -> { try { o.put("x", !o.optBoolean("x")); } catch (Exception e) {} save(); }); c.addView(cb);
            TextView t = tv(o.optString("n") + (o.optString("q").isEmpty() ? "" : "  ×" + o.optString("q")), 17, x ? SUB : TXT, true); if (x) t.setPaintFlags(t.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            c.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            TextView d = tv("✕", 16, RED, true); d.setPadding(dp(10), dp(6), dp(6), dp(6)); final int idx = i; d.setOnClickListener(v -> { arr.remove(idx); save(); }); c.addView(d);
            body.addView(c, lp(6));
        }
        if (tot > 0) {
            LinearLayout r = new LinearLayout(this);
            TextView sh = tv("📤 مشاركة القائمة", 14, Color.BLACK, true), cl = tv("🧹 مسح اللي اشتريته", 14, TXT, true);
            for (TextView t : new TextView[]{sh, cl}) { t.setGravity(Gravity.CENTER); t.setPadding(dp(8), dp(12), dp(8), dp(12)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); r.addView(t, p); }
            sh.setBackground(bg(ACC, 12)); cl.setBackground(bg(CARD, 12));
            sh.setOnClickListener(v -> { StringBuilder sb = new StringBuilder("قائمة المشتريات:\n"); for (int i = 0; i < arr.length(); i++) { JSONObject o = arr.optJSONObject(i); if (!o.optBoolean("x")) sb.append("• ").append(o.optString("n")).append(o.optString("q").isEmpty() ? "" : " ×" + o.optString("q")).append("\n"); } Intent it = new Intent(Intent.ACTION_SEND); it.setType("text/plain"); it.putExtra(Intent.EXTRA_TEXT, sb.toString()); startActivity(Intent.createChooser(it, "مشاركة")); });
            cl.setOnClickListener(v -> { JSONArray n = new JSONArray(); for (int i = 0; i < arr.length(); i++) if (!arr.optJSONObject(i).optBoolean("x")) n.put(arr.optJSONObject(i)); arr = n; save(); });
            body.addView(r, lp(14));
        }
    }
}

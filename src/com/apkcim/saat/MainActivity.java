package com.apkcim.saat;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkcim.uikit.Ui;

import java.util.Calendar;

/**
 * Saat ve Tarih — giriş/çıkış saatinden net süre (gece vardiyası dahil), iki tarih arasındaki gün farkı.
 * APKCIM, com.apkcim.saat. Çevrimdışı, reklamsız.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFFD62839, C2 = 0xFFF0544F;
    private static final int DARK = 0xFF102A33, GOLD = 0xFFFFC857;

    private Ui ui;
    private EditText giris, cikis, mola, tarih1, tarih2;
    private LinearLayout out;
    private int mode = 0; // 0 saat, 1 tarih
    private final TextView[] tabs = new TextView[2];

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKCIM · Zaman", "Saat ve Tarih",
                "Giriş ve çıkış saatinden net çalışma süresini, iki tarih arasındaki gün farkını hesaplayın. Gece yarısını geçen vardiyalar da çalışır.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout tr = ui.row();
        String[] ts = {"Saat farkı", "Tarih farkı"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(ts[i], i == 0, ui.kirmizi);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { mode = idx; paint(); } });
            tabs[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            tr.addView(c, lp);
        }
        body.addView(tr, ui.match(4));

        LinearLayout cSaat = ui.card();
        LinearLayout r1 = ui.row();
        LinearLayout a = ui.col(), b = ui.col(), c = ui.col();
        a.addView(ui.tv("Giriş (SS:DD)", 13, ui.muted, false));
        giris = (EditText) ui.input("09:00", false);
        a.addView(giris, ui.match(6));
        b.addView(ui.tv("Çıkış (SS:DD)", 13, ui.muted, false));
        cikis = (EditText) ui.input("18:00", false);
        b.addView(cikis, ui.match(6));
        c.addView(ui.tv("Mola (dk)", 13, ui.muted, false));
        mola = (EditText) ui.input("0", false);
        c.addView(mola, ui.match(6));
        LinearLayout.LayoutParams l1 = ui.weight(1f), l2 = ui.weight(1f), l3 = ui.weight(1f);
        l1.rightMargin = ui.dp(8); l2.rightMargin = ui.dp(8);
        r1.addView(a, l1); r1.addView(b, l2); r1.addView(c, l3);
        cSaat.addView(r1);
        cSaat.setId(1001);
        body.addView(cSaat);

        LinearLayout cTarih = ui.card();
        LinearLayout r2 = ui.row();
        LinearLayout d1 = ui.col(), d2 = ui.col();
        d1.addView(ui.tv("Başlangıç tarihi", 13, ui.muted, false));
        tarih1 = (EditText) ui.input("GG.AA.YYYY — ör. 01.01.2026", false);
        d1.addView(tarih1, ui.match(6));
        d2.addView(ui.tv("Bitiş tarihi", 13, ui.muted, false));
        tarih2 = (EditText) ui.input("GG.AA.YYYY — ör. 31.12.2026", false);
        d2.addView(tarih2, ui.match(6));
        LinearLayout.LayoutParams l4 = ui.weight(1f), l5 = ui.weight(1f);
        l4.rightMargin = ui.dp(8);
        r2.addView(d1, l4); r2.addView(d2, l5);
        cTarih.addView(r2);
        cTarih.setId(1002);
        body.addView(cTarih);

        TextView calc = ui.button("Hesapla", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout tip = ui.card();
        tip.addView(ui.tv("Kullanım notları", 16, ui.ink, true));
        tip.addView(ui.tv("Saat farkı: çıkış saati girişten küçükse vardiya gece yarısını geçmiş sayılır ve 24 saat eklenir. Mola dakikaları toplam süreden düşülür. Tarih farkı: iki tarih arasındaki gün sayısı (bitiş − başlangıç), ayrıca hafta ve gün olarak gösterilir. Fazla mesai ücreti için haftalık 45 saati aşan süre 1,5 katıyla hesaplanır; bu uygulama yalnızca süre hesabı yapar.", 13, ui.muted, false), ui.match(8));
        body.addView(tip);

        setContentView(ui.scroll(root));
        paint();
    }

    private void paint() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == mode;
            tabs[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            tabs[i].setBackground(on ? ui.rd(ui.kirmizi, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            tabs[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        }
        View v1 = findViewById(1001), v2 = findViewById(1002);
        if (v1 != null) v1.setVisibility(mode == 0 ? View.VISIBLE : View.GONE);
        if (v2 != null) v2.setVisibility(mode == 1 ? View.VISIBLE : View.GONE);
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, 0xFFB9CBD0, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(android.view.Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private int minutes(String s) {
        s = s.trim().replace('.', ':').replace(',', ':');
        int i = s.indexOf(':');
        if (i <= 0) {
            double h = Ui.parse(s);
            if (Double.isNaN(h) || h < 0 || h >= 24) return -1;
            return (int) Math.round(h * 60);
        }
        String hs = s.substring(0, i).trim(), ms = s.substring(i + 1).trim();
        try {
            int h = Integer.parseInt(hs), m = Integer.parseInt(ms);
            if (h < 0 || h > 23 || m < 0 || m > 59) return -1;
            return h * 60 + m;
        } catch (Exception e) { return -1; }
    }

    private Calendar date(String s) {
        s = s.trim().replace('-', '.').replace('/', '.');
        String[] p = s.split("\\.");
        if (p.length != 3) return null;
        try {
            int d = Integer.parseInt(p[0].trim()), mo = Integer.parseInt(p[1].trim()), y = Integer.parseInt(p[2].trim());
            if (y < 1900) y += 2000;
            if (mo < 1 || mo > 12 || d < 1 || d > 31) return null;
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(y, mo - 1, d, 0, 0, 0);
            if (c.get(Calendar.DAY_OF_MONTH) != d || c.get(Calendar.MONTH) != mo - 1) return null;
            return c;
        } catch (Exception e) { return null; }
    }

    private void calc() {
        out.removeAllViews();
        if (mode == 0) {
            int g = minutes(giris.getText().toString()), c = minutes(cikis.getText().toString());
            if (g < 0 || c < 0) { ui.toast("Saati SS:DD biçiminde girin (ör. 09:00)"); return; }
            String ms = mola.getText().toString().trim();
            double mk = ms.length() == 0 ? 0 : Ui.parse(ms);
            if (Double.isNaN(mk) || mk < 0 || mk > 600) { ui.toast("Molayı dakika olarak girin (0–600)"); return; }
            int span = c - g; if (span < 0) span += 24 * 60;
            double net = span - mk;
            if (net < 0) { ui.toast("Mola, çalışma süresinden uzun olamaz"); return; }
            int nn = (int) Math.round(net);
            LinearLayout panel = ui.panel(DARK, 26, 18);
            panel.setLayoutParams(ui.match(16));
            panel.addView(ui.tv("NET ÇALIŞMA SÜRESİ", 11.5f, 0xFFB9CBD0, true));
            panel.addView(ui.tv((nn / 60) + " sa " + (nn % 60) + " dk", 32, GOLD, true));
            panel.addView(ui.divider());
            kv(panel, "Giriş → çıkış", (span / 60) + " sa " + (span % 60) + " dk", 0xFFFFFFFF, false);
            kv(panel, "Düşülen mola", ((int) Math.round(mk)) + " dk", 0xFFFFFFFF, false);
            kv(panel, "Ondalık saat", Ui.num(nn / 60.0, 2) + " saat", GOLD, true);
            kv(panel, "Toplam dakika", nn + " dk", 0xFFFFFFFF, false);
            if (c - g < 0) kv(panel, "Gece yarısı", "Vardiya ertesi güne taşıyor (+24 sa)", 0xFFFFC857, true);
            out.addView(panel);
            LinearLayout tc = ui.card();
            tc.addView(ui.tv("Sık sorulan", 15.5f, ui.ink, true));
            tc.addView(ui.tv("Haftalık 45 saati aşan çalışma fazla mesaidir ve saatlik ücretin %50 fazlasıyla (1,5 kat) ödenir. Hafta tatili, resmî tatil ve gece çalışmalarında farklı katsayılar uygulanır; bordro için İK biriminizin hesabı esastır.", 12.5f, ui.muted, false), ui.match(6));
            out.addView(tc);
        } else {
            Calendar c1 = date(tarih1.getText().toString()), c2 = date(tarih2.getText().toString());
            if (c1 == null || c2 == null) { ui.toast("Tarihi GG.AA.YYYY biçiminde girin (ör. 01.01.2026)"); return; }
            long diff = Math.round((c2.getTimeInMillis() - c1.getTimeInMillis()) / 86400000.0);
            boolean neg = diff < 0;
            long ad = Math.abs(diff);
            LinearLayout panel = ui.panel(DARK, 26, 18);
            panel.setLayoutParams(ui.match(16));
            panel.addView(ui.tv("İKİ TARİH ARASI", 11.5f, 0xFFB9CBD0, true));
            panel.addView(ui.tv((neg ? "−" : "") + ad + " gün", 34, GOLD, true));
            panel.addView(ui.divider());
            kv(panel, "Hafta + gün", (ad / 7) + " hafta " + (ad % 7) + " gün", 0xFFFFFFFF, true);
            kv(panel, "Ay (30 gün)", Ui.num(ad / 30.0, 1) + " ay", 0xFFFFFFFF, false);
            kv(panel, "Saat", (ad * 24) + " saat", 0xFFFFFFFF, false);
            kv(panel, "Başlangıç → bitiş", neg ? "Bitiş, başlangıçtan önce" : "İleri tarih", 0xFFFFFFFF, false);
            out.addView(panel);
        }
        out.requestFocus();
    }
}

package com.guge.water.core;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

public class Db {
    public static Db I;

    public static final String DEFAULT_TEXT = "该喝水啦，起来喝一杯水吧～";
    private SharedPreferences sp;

    public ArrayList<Rec> records = new ArrayList<>();
    public ArrayList<Drink> drinks = new ArrayList<>();
    public ArrayList<Integer> cups = new ArrayList<>();

    public int goal = 2000;
    public int weight = 60;
    public boolean remindOn = true;
    public int intervalMin = 60;
    public int startHour = 8;
    public int endHour = 22;
    public boolean allDay = true;   // 默认全天提醒，避免夜间设置后闹钟被排到次日
    public boolean dndOn = false;
    public int dndStart = 12;
    public int dndEnd = 14;
    public boolean sound = true;
    public boolean vibrate = true;
    public int vibrateStrength = 2;
    public String remindText = DEFAULT_TEXT;
    public String defaultDrink = "water";
    public int defaultCup = 250;
    public boolean drinkSound = true;
    public ArrayList<WRec> weights = new ArrayList<>();
    public ArrayList<PRange> periods = new ArrayList<>();

    public static class WRec {
        public long day;
        public int kg10;
        public WRec(long day, int kg10) { this.day = day; this.kg10 = kg10; }
    }

    public static class PRange {
        public long start, end; // end < 0 表示进行中
        public PRange(long start, long end) { this.start = start; this.end = end; }
    }

    public static class Rec {
        public long t;
        public int ml;
        public String drink;

        public Rec(long t, int ml, String drink) {
            this.t = t; this.ml = ml; this.drink = drink;
        }

        public JSONObject json() throws Exception {
            JSONObject o = new JSONObject();
            o.put("t", t); o.put("ml", ml); o.put("d", drink);
            return o;
        }

        public static Rec of(JSONObject o) {
            return new Rec(o.optLong("t", 0), o.optInt("ml", 0), o.optString("d", "water"));
        }
    }

    public static class Drink {
        public String id, name, emoji;
        public int color, ml;

        public Drink(String id, String name, String emoji, int color, int ml) {
            this.id = id; this.name = name; this.emoji = emoji; this.color = color; this.ml = ml;
        }

        public JSONObject json() throws Exception {
            JSONObject o = new JSONObject();
            o.put("id", id); o.put("n", name); o.put("e", emoji); o.put("c", color); o.put("ml", ml);
            return o;
        }

        public static Drink of(JSONObject o) {
            return new Drink(o.optString("id", "x"), o.optString("n", "饮品"),
                    o.optString("e", "cup"), o.optInt("c", 0xFF38A9EE), o.optInt("ml", 250));
        }
    }

    public static void init(Context c) {
        if (I != null) return;
        Db d = new Db();
        d.sp = c.getApplicationContext().getSharedPreferences("water_db", Context.MODE_PRIVATE);
        d.read();
        I = d;
    }

    private void read() {
        String s = sp.getString("data", null);
        if (s == null) { defaults(); write(); return; }
        try { parse(new JSONObject(s)); }
        catch (Exception e) { defaults(); write(); }
    }

    private void defaults() {
        records.clear(); drinks.clear(); cups.clear();
        drinks.add(new Drink("water", "白开水", "water", 0xFF38A9EE, 250));
        drinks.add(new Drink("tea", "茶", "tea", 0xFF8CC47A, 200));
        drinks.add(new Drink("milk", "牛奶", "milk", 0xFFF2C879, 250));
        drinks.add(new Drink("coffee", "咖啡", "coffee", 0xFFB5835A, 200));
        drinks.add(new Drink("juice", "果汁", "juice", 0xFFF79A5B, 250));
        drinks.add(new Drink("soy", "豆浆", "soy", 0xFFE5B96B, 250));
        drinks.add(new Drink("milktea", "奶茶", "milktea", 0xFFC69C7A, 300));
        drinks.add(new Drink("soda", "汽水", "soda", 0xFFF27C8C, 300));
        cups.addAll(Arrays.asList(100, 150, 200, 250, 300, 500));
        goal = 2000; weight = 60;
        remindOn = true; intervalMin = 60; startHour = 8; endHour = 22; allDay = true;
        dndOn = false; dndStart = 12; dndEnd = 14;
        sound = true; vibrate = true; vibrateStrength = 2; remindText = DEFAULT_TEXT;
        defaultDrink = "water"; defaultCup = 250;
        drinkSound = true;
        weights.clear();
        periods.clear();
    }

    public JSONObject toJson() throws Exception {
        JSONObject o = new JSONObject();
        o.put("v", 1);
        JSONArray rs = new JSONArray();
        for (Rec r : records) rs.put(r.json());
        o.put("records", rs);
        JSONArray ds = new JSONArray();
        for (Drink d : drinks) ds.put(d.json());
        o.put("drinks", ds);
        JSONArray cs = new JSONArray();
        for (Integer i : cups) cs.put(i);
        o.put("cups", cs);
        o.put("goal", goal); o.put("weight", weight);
        o.put("remindOn", remindOn); o.put("interval", intervalMin);
        o.put("startHour", startHour); o.put("endHour", endHour);
        o.put("allDay", allDay);
        o.put("dndOn", dndOn); o.put("dndStart", dndStart); o.put("dndEnd", dndEnd);
        o.put("sound", sound); o.put("vibrate", vibrate);
        o.put("vibrateStrength", vibrateStrength);
        o.put("text", remindText);
        o.put("defaultDrink", defaultDrink); o.put("defaultCup", defaultCup);
        o.put("drinkSound", drinkSound);
        JSONArray ws = new JSONArray();
        for (WRec w : weights) {
            JSONObject x = new JSONObject();
            x.put("d", w.day); x.put("k", w.kg10);
            ws.put(x);
        }
        o.put("weights", ws);
        JSONArray ps = new JSONArray();
        for (PRange p : periods) {
            JSONObject x = new JSONObject();
            x.put("s", p.start); x.put("e", p.end);
            ps.put(x);
        }
        o.put("periods", ps);
        return o;
    }

    private void parse(JSONObject o) throws Exception {
        records.clear(); drinks.clear(); cups.clear();
        JSONArray rs = o.optJSONArray("records");
        if (rs != null) for (int i = 0; i < rs.length(); i++) records.add(Rec.of(rs.getJSONObject(i)));
        JSONArray ds = o.optJSONArray("drinks");
        if (ds != null) for (int i = 0; i < ds.length(); i++) drinks.add(Drink.of(ds.getJSONObject(i)));
        if (drinks.isEmpty()) {
            Db tmp = new Db(); tmp.defaults(); drinks.addAll(tmp.drinks);
        }
        JSONArray cs = o.optJSONArray("cups");
        if (cs != null) for (int i = 0; i < cs.length(); i++) cups.add(cs.optInt(i));
        if (cups.isEmpty()) cups.addAll(Arrays.asList(100, 150, 200, 250, 300, 500));
        goal = o.optInt("goal", 2000);
        weight = o.optInt("weight", 60);
        remindOn = o.optBoolean("remindOn", true);
        intervalMin = o.optInt("interval", 60);
        startHour = o.optInt("startHour", 8);
        endHour = o.optInt("endHour", 22);
        // 旧备份没有该字段 → 默认全天，避免老用户仍被 08:00–22:00 时段挡住
        allDay = o.optBoolean("allDay", true);
        dndOn = o.optBoolean("dndOn", false);
        dndStart = o.optInt("dndStart", 12);
        dndEnd = o.optInt("dndEnd", 14);
        sound = o.optBoolean("sound", true);
        vibrate = o.optBoolean("vibrate", true);
        vibrateStrength = o.optInt("vibrateStrength", 2);
        remindText = o.optString("text", DEFAULT_TEXT);
        defaultDrink = o.optString("defaultDrink", "water");
        defaultCup = o.optInt("defaultCup", 250);
        drinkSound = o.optBoolean("drinkSound", true);
        weights.clear();
        JSONArray ws = o.optJSONArray("weights");
        if (ws != null) for (int i = 0; i < ws.length(); i++) {
            JSONObject x = ws.getJSONObject(i);
            weights.add(new WRec(x.optLong("d", 0), x.optInt("k", 600)));
        }
        periods.clear();
        JSONArray ps = o.optJSONArray("periods");
        if (ps != null) for (int i = 0; i < ps.length(); i++) {
            JSONObject x = ps.getJSONObject(i);
            periods.add(new PRange(x.optLong("s", 0), x.optLong("e", -1)));
        }
        sortRecords();
    }

    public void write() {
        try { sp.edit().putString("data", toJson().toString()).apply(); }
        catch (Exception ignored) { }
    }

    public String exportJson() {
        try { return toJson().toString(2); } catch (Exception e) { return "{}"; }
    }

    public boolean importJson(String s) {
        try { parse(new JSONObject(s)); write(); return true; }
        catch (Exception e) { return false; }
    }

    private void sortRecords() {
        Collections.sort(records, new Comparator<Rec>() {
            public int compare(Rec a, Rec b) { return Long.compare(b.t, a.t); }
        });
    }

    public void add(int ml, String drink, long t) {
        if (ml <= 0) return;
        records.add(new Rec(t, ml, drink));
        sortRecords();
        write();
    }

    public void remove(Rec r) { records.remove(r); write(); }

    public Drink drink(String id) {
        for (Drink d : drinks) if (d.id.equals(id)) return d;
        return drinks.isEmpty() ? new Drink("water", "白开水", "water", 0xFF38A9EE, 250) : drinks.get(0);
    }

    public static long today() { return LocalDate.now().toEpochDay(); }

    public static long startMillis(long day) {
        return LocalDate.ofEpochDay(day).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public int sumDay(long day) {
        long s = startMillis(day), e = startMillis(day + 1);
        int sum = 0;
        for (Rec r : records) if (r.t >= s && r.t < e) sum += r.ml;
        return sum;
    }

    public ArrayList<Rec> recDay(long day) {
        long s = startMillis(day), e = startMillis(day + 1);
        ArrayList<Rec> out = new ArrayList<>();
        for (Rec r : records) if (r.t >= s && r.t < e) out.add(r);
        return out;
    }

    public int streak() {
        long d = today();
        if (sumDay(d) < goal) d--;
        int n = 0;
        while (sumDay(d) >= goal && n < 3650) { n++; d--; }
        return n;
    }

    public int totalMl() {
        int s = 0;
        for (Rec r : records) s += r.ml;
        return s;
    }

    public int daysReached() {
        java.util.HashMap<Long, Integer> map = new java.util.HashMap<>();
        for (Rec r : records) {
            long d = Instant.ofEpochMilli(r.t).atZone(ZoneId.systemDefault())
                    .toLocalDate().toEpochDay();
            Integer v = map.get(d);
            map.put(d, (v == null ? 0 : v) + r.ml);
        }
        int n = 0;
        for (int v : map.values()) if (v >= goal) n++;
        return n;
    }

    public void addWeight(double kg, long day) {
        int k = (int) Math.round(kg * 10);
        for (WRec w : weights) {
            if (w.day == day) { w.kg10 = k; write(); return; }
        }
        weights.add(new WRec(day, k));
        java.util.Collections.sort(weights, new Comparator<WRec>() {
            public int compare(WRec a, WRec b) { return Long.compare(a.day, b.day); }
        });
        write();
    }

    public void periodStart(long day) {
        if (!periods.isEmpty() && periods.get(periods.size() - 1).end < 0)
            periods.get(periods.size() - 1).end = day;
        periods.add(new PRange(day, -1));
        write();
    }

    public void periodEnd(long day) {
        for (int i = periods.size() - 1; i >= 0; i--) {
            if (periods.get(i).end < 0) { periods.get(i).end = day; break; }
        }
        write();
    }

    public String weightInfo() {
        if (weights.isEmpty()) return "还没有记录体重";
        WRec w = weights.get(weights.size() - 1);
        float kg = w.kg10 / 10f;
        String s = dateText(w.day) + " · " + kg + " kg";
        if (weights.size() > 1) {
            float d = kg - weights.get(weights.size() - 2).kg10 / 10f;
            s += "（" + (d >= 0 ? "+" : "") + String.format(java.util.Locale.CHINA, "%.1f", d) + " kg）";
        }
        return s;
    }

    public String periodInfo() {
        if (periods.isEmpty()) return "还没有记录";
        PRange p = periods.get(periods.size() - 1);
        String s = "上次 " + dateText(p.start) + (p.end < 0 ? " 开始 · 进行中" : " ~ " + dateText(p.end));
        return s + " · 预计下次 " + dateText(p.start + 28);
    }

    public int avgLast(int days) {
        int s = 0;
        for (int i = 0; i < days; i++) s += sumDay(today() - i);
        return s / days;
    }

    public int[] lastValues(int days) {
        int[] v = new int[days];
        for (int i = 0; i < days; i++) v[days - 1 - i] = sumDay(today() - i);
        return v;
    }

    public static String hhmm(long t) {
        return DateTimeFormatter.ofPattern("HH:mm").format(
                LocalDateTime.ofInstant(Instant.ofEpochMilli(t), ZoneId.systemDefault()));
    }

    public static String dateText(long day) {
        LocalDate d = LocalDate.ofEpochDay(day);
        return DateTimeFormatter.ofPattern("M月d日").format(d);
    }
}

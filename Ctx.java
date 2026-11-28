package mxmod;

import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class Ctx {
    private static final long CATALOG_TTL = 86400000;
    public static final int DEFAULT_SLIDER = 50000;
    private static final long PICK_TTL = 180000;
    private static final long SENT_TTL = 600000;
    private static Map<String, Long> catalog;
    private static String pendKey;
    public static final String[] ROLE = {"write", "memory", "agent"};
    private static final long[] pickAt = new long[3];
    private static final String[] pickId = new String[3];
    private static String lastUsageKey = "";
    private static long lastUsageVal = -1;

    public static final class Preset {
        public String id = "";
        public String name = "";
        public String model = "";
        public String client = "";
    }

    public static final class Reading {
        public long at;
        public long tokens = -1;
        public int pct = -1;
        public String src = "";
    }

    public static final class Win {
        public long size;
        public String src = "";
    }

    private Ctx() {
    }

    private static SharedPreferences p() {
        return Env.ctx().getSharedPreferences("mxmod_ctx", 0);
    }

    private static void put(String str, long j7, int i7, String str2) {
        try {
            p().edit().putString("r:" + str, j7 + "|" + i7 + "|" + str2 + "|" + System.currentTimeMillis()).apply();
        } catch (Throwable th) {
        }
    }

    public static Reading get(String str) {
        try {
            String string = p().getString("r:" + str, null);
            if (string == null) {
                return null;
            }
            String[] split = string.split("\\|");
            Reading reading = new Reading();
            reading.tokens = Long.parseLong(split[0]);
            reading.pct = Integer.parseInt(split[1]);
            reading.src = split[2];
            reading.at = Long.parseLong(split[3]);
            return reading;
        } catch (Throwable th) {
            return null;
        }
    }

    public static synchronized void picked(String str, int i7) {
        synchronized (Ctx.class) {
            if (str != null) {
                try {
                    if (str.length() != 0 && i7 >= 0 && i7 <= 2) {
                        long currentTimeMillis = System.currentTimeMillis();
                        String presetId = presetId(str);
                        pickId[i7] = presetId;
                        pickAt[i7] = currentTimeMillis;
                        p().edit().putLong("used:" + i7 + ":" + presetId, currentTimeMillis).apply();
                        bump("pick" + i7);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    private static String presetId(String str) {
        try {
            List<Preset> known = known();
            Iterator<Preset> it = known.iterator();
            while (true) {
                if (it.hasNext()) {
                    Preset next = it.next();
                    if (next.id.equals(str)) {
                        str = next.id;
                        break;
                    }
                } else {
                    for (Preset preset : known) {
                        if (preset.client.length() > 0 && preset.client.equals(str)) {
                            str = preset.id;
                            break;
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
        return str;
    }

    private static void bump(String str) {
        try {
            SharedPreferences p4 = p();
            p4.edit().putInt("dbg:" + str, p4.getInt("dbg:" + str, 0) + 1).apply();
        } catch (Throwable th) {
        }
    }

    private static void note(String str, String str2) {
        try {
            SharedPreferences.Editor edit = p().edit();
            String str3 = "dbg:" + str;
            if (str2 == null) {
                str2 = "";
            }
            edit.putString(str3, str2).apply();
        } catch (Throwable th) {
        }
    }

    public static String diagnostics() {
        try {
            SharedPreferences p4 = p();
            return p4.getInt("dbg:pick0", 0) + "/" + p4.getInt("dbg:pick1", 0) + "/" + p4.getInt("dbg:pick2", 0) + "|" + p4.getInt("dbg:sent", 0) + "|" + p4.getInt("dbg:match", 0) + "|" + p4.getInt("dbg:usage", 0) + "|" + p4.getString("dbg:lastsent", "") + "|" + p4.getString("dbg:miss", "");
        } catch (Throwable th) {
            return "";
        }
    }

    public static synchronized void gauge(long j7, int i7) {
        synchronized (Ctx.class) {
            try {
                put("chat", -1L, i7, "janitor");
                p().edit().putLong("chatId", j7).apply();
                String str = pickId[0];
                if (str != null && System.currentTimeMillis() - pickAt[0] < PICK_TTL) {
                    put(key(str, 0), -1L, i7, "janitor");
                }
            } catch (Throwable th) {
            }
        }
    }

    static void fromUsage(String str, JSONObject jSONObject, int i7) {
        long j7 = -1;
        try {
            String str2 = "usage";
            JSONObject optJSONObject = jSONObject.optJSONObject("usage");
            if (optJSONObject != null) {
                j7 = optJSONObject.optLong("prompt_tokens", -1L);
                if (j7 < 0) {
                    j7 = optJSONObject.optLong("input_tokens", -1L);
                }
            }
            if (j7 < 0) {
                j7 = Math.round(i7 / 3.5d);
                str2 = "est";
            }
            put("mm", j7, -1, str2);
        } catch (Throwable th) {
        }
    }

    public static String key(String str, int i7) {
        return "p:" + str + ":" + i7;
    }

    private static boolean matches(String str, String str2) {
        String str3 = null;
        for (Preset preset : known()) {
            str3 = preset.id.equals(str) ? preset.model : str3;
        }
        if (str3 == null || str3.trim().length() == 0) {
            return true;
        }
        String norm = norm(str3);
        String norm2 = norm(str2);
        if (norm.length() == 0 || norm2.length() == 0) {
            return true;
        }
        return norm.equals(norm2) || (norm.length() >= 4 && norm2.startsWith(norm)) || (norm2.length() >= 4 && norm.startsWith(norm2));
    }

    private static long textLen(Object obj) {
        if (obj instanceof String) {
            return ((String) obj).length();
        }
        long j7 = 0;
        if (!(obj instanceof JSONArray)) {
            return 0L;
        }
        JSONArray jSONArray = (JSONArray) obj;
        for (int i7 = 0; i7 < jSONArray.length(); i7++) {
            if (jSONArray.optJSONObject(i7) != null) {
                j7 += r1.optString("text", "").length();
            }
        }
        return j7;
    }

    public static synchronized void sent(Object obj) {
        synchronized (Ctx.class) {
            try {
                pendKey = null;
                if (obj != null) {
                    JSONObject jSONObject = new JSONObject(obj.toString());
                    String optString = jSONObject.optString("model", "");
                    bump("sent");
                    note("lastsent", optString);
                    long currentTimeMillis = System.currentTimeMillis();
                    int i7 = -1;
                    long j7 = 0;
                    for (int i8 = 0; i8 < 3; i8++) {
                        if (pickId[i8] != null && currentTimeMillis - pickAt[i8] < SENT_TTL && pickAt[i8] > j7 && matches(pickId[i8], optString)) {
                            j7 = pickAt[i8];
                            i7 = i8;
                        }
                    }
                    if (i7 < 0) {
                        note("miss", optString + " (picks: " + pickId[0] + ", " + pickId[1] + ", " + pickId[2] + ")");
                    } else {
                        bump("match");
                        String key = key(pickId[i7], i7);
                        pendKey = key;
                        lastUsageKey = "";
                        long j8 = 0;
                        int i9 = 0;
                        JSONArray optJSONArray = jSONObject.optJSONArray("messages");
                        if (optJSONArray != null) {
                            for (int i10 = 0; i10 < optJSONArray.length(); i10++) {
                                JSONObject optJSONObject = optJSONArray.optJSONObject(i10);
                                if (optJSONObject != null) {
                                    j8 += textLen(optJSONObject.opt("content"));
                                    i9++;
                                }
                            }
                        }
                        long round = (i9 * 4) + Math.round(j8 / 3.5d);
                        Reading reading = get(key);
                        if (reading == null || reading.src.equals("est") || currentTimeMillis - reading.at >= SENT_TTL) {
                            put(key, round, -1, "est");
                        }
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    private static void usageTokens(long j7) {
        if (j7 <= 0 || pendKey == null) {
            return;
        }
        if (j7 != lastUsageVal || !pendKey.equals(lastUsageKey)) {
            lastUsageVal = j7;
            lastUsageKey = pendKey;
            bump("usage");
            put(pendKey, j7, -1, "usage");
        }
    }

    public static void usage(Object obj) {
        if (obj != null) {
            try {
                if (pendKey != null) {
                    String obj2 = obj.toString();
                    if (obj2.length() >= 3 && !obj2.equals("null")) {
                        JSONObject jSONObject = new JSONObject(obj2);
                        long optLong = jSONObject.optLong("prompt_tokens", -1L);
                        if (optLong < 0) {
                            optLong = jSONObject.optLong("input_tokens", -1L);
                        }
                        usageTokens(optLong);
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    public static void claudeStart(Object obj) {
        JSONObject optJSONObject;
        if (obj != null) {
            try {
                if (pendKey != null && (optJSONObject = new JSONObject(obj.toString()).optJSONObject("usage")) != null) {
                    usageTokens(optJSONObject.optLong("cache_creation_input_tokens", 0L) + optJSONObject.optLong("input_tokens", 0L) + optJSONObject.optLong("cache_read_input_tokens", 0L));
                }
            } catch (Throwable th) {
            }
        }
    }

    public static int slider() {
        try {
            return p().getInt("slider", DEFAULT_SLIDER);
        } catch (Throwable th) {
            return DEFAULT_SLIDER;
        }
    }

    public static void setSlider(int i7) {
        try {
            p().edit().putInt("slider", Math.max(Card.MAX_TEXT, i7)).apply();
        } catch (Throwable th) {
        }
    }

    public static long usedAt(int i7, String str) {
        try {
            return p().getLong("used:" + i7 + ":" + str, 0L);
        } catch (Throwable th) {
            return 0L;
        }
    }

    private static SharedPreferences pool() {
        return Env.ctx().getSharedPreferences("model_pool", 0);
    }

    public static List<Preset> known() {
        ArrayList arrayList = new ArrayList();
        try {
            String string = pool().getString("known", "");
            if (string != null && string.length() != 0) {
                for (String str : string.split("\u001e")) {
                    String[] split = str.split("\u001f", -1);
                    if (split.length >= 1 && split[0].length() != 0) {
                        Preset preset = new Preset();
                        preset.id = split[0];
                        if (split.length > 1) {
                            preset.name = split[1];
                        }
                        if (split.length > 2) {
                            preset.model = split[2];
                        }
                        if (split.length > 3) {
                            preset.client = split[3];
                        }
                        arrayList.add(preset);
                    }
                }
            }
        } catch (Throwable th) {
        }
        return arrayList;
    }

    public static List<String> selected(int i7) {
        ArrayList arrayList = new ArrayList();
        try {
            String string = pool().getString("pool_" + ROLE[i7], null);
            if (string != null && string.length() != 0) {
                String[] split = string.split("\u001e");
                for (String str : split) {
                    if (str.length() > 0 && !arrayList.contains(str)) {
                        arrayList.add(str);
                    }
                }
            }
        } catch (Throwable th) {
        }
        return arrayList;
    }

    public static Win window(String str) {
        long j7;
        Win win = new Win();
        if (str == null || str.trim().length() == 0) {
            return win;
        }
        String trim = str.trim();
        try {
            j7 = p().getLong("win:" + trim.toLowerCase(Locale.US), 0L);
        } catch (Throwable th) {
        }
        if (j7 > 0) {
            win.size = j7;
            win.src = "manual";
            return win;
        }
        Map<String, Long> catalog2 = catalog();
        String norm = norm(trim);
        if (norm.length() > 0 && catalog2.size() > 0) {
            Long l7 = catalog2.get(norm);
            if (l7 != null && l7.longValue() > 0) {
                win.size = l7.longValue();
                win.src = "catalog";
                return win;
            }
            String str2 = null;
            for (String str3 : catalog2.keySet()) {
                if (str3.length() < 4 || !norm.startsWith(str3) || (str2 != null && str3.length() <= str2.length())) {
                    str3 = str2;
                }
                str2 = str3;
            }
            if (str2 != null) {
                win.size = catalog2.get(str2).longValue();
                win.src = "catalog~";
                return win;
            }
        }
        long guess = guess(trim);
        if (guess > 0) {
            win.size = guess;
            win.src = "guess";
        }
        return win;
    }

    public static void setWindow(String str, long j7) {
        if (str != null) {
            try {
                String str2 = "win:" + str.trim().toLowerCase(Locale.US);
                SharedPreferences.Editor edit = p().edit();
                if (j7 > 0) {
                    edit.putLong(str2, j7);
                } else {
                    edit.remove(str2);
                }
                edit.apply();
            } catch (Throwable th) {
            }
        }
    }

    private static String norm(String str) {
        String lowerCase = str.toLowerCase(Locale.US);
        int lastIndexOf = lowerCase.lastIndexOf(47);
        if (lastIndexOf >= 0) {
            lowerCase = lowerCase.substring(lastIndexOf + 1);
        }
        int indexOf = lowerCase.indexOf(58);
        if (indexOf >= 0) {
            lowerCase = lowerCase.substring(0, indexOf);
        }
        StringBuilder sb = new StringBuilder();
        for (int i7 = 0; i7 < lowerCase.length(); i7++) {
            char charAt = lowerCase.charAt(i7);
            if (Character.isLetterOrDigit(charAt)) {
                sb.append(charAt);
            }
        }
        return sb.toString();
    }

    private static synchronized Map<String, Long> catalog() {
        Map<String, Long> hashMap;
        synchronized (Ctx.class) {
            if (catalog != null) {
                hashMap = catalog;
            } else {
                hashMap = new HashMap<>();
                try {
                    String string = p().getString("orcache", "");
                    if (string != null && string.length() > 0) {
                        for (String str : string.split("\n")) {
                            int indexOf = str.indexOf(9);
                            if (indexOf > 0) {
                                try {
                                    hashMap.put(str.substring(0, indexOf), Long.valueOf(Long.parseLong(str.substring(indexOf + 1).trim())));
                                } catch (Throwable th) {
                                }
                            }
                        }
                    }
                } catch (Throwable th2) {
                }
                catalog = hashMap;
            }
        }
        return hashMap;
    }

    public static boolean catalogStale() {
        try {
            return System.currentTimeMillis() - p().getLong("orcache_ts", 0L) > CATALOG_TTL;
        } catch (Throwable th) {
            return true;
        }
    }

    public static boolean refreshCatalog() {
        HttpURLConnection httpURLConnection;
        Throwable th;
        HttpURLConnection httpURLConnection2 = null;
        try {
            httpURLConnection = (HttpURLConnection) new URL("https://openrouter.ai/api/v1/models").openConnection();
        } catch (Throwable th2) {
            httpURLConnection = null;
        }
        try {
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(30000);
            if (httpURLConnection.getResponseCode() != 200) {
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                return false;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[8192];
            while (true) {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, read);
            }
            inputStream.close();
            JSONArray jSONArray = new JSONObject(new String(byteArrayOutputStream.toByteArray(), "UTF-8")).getJSONArray("data");
            HashMap hashMap = new HashMap();
            StringBuilder sb = new StringBuilder();
            for (int i7 = 0; i7 < jSONArray.length(); i7++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i7);
                String norm = norm(jSONObject.optString("id", ""));
                long optLong = jSONObject.optLong("context_length", 0L);
                if (norm.length() != 0 && optLong > 0 && !hashMap.containsKey(norm)) {
                    hashMap.put(norm, Long.valueOf(optLong));
                    sb.append(norm).append('\t').append(optLong).append('\n');
                }
            }
            if (hashMap.size() == 0) {
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                return false;
            }
            p().edit().putString("orcache", sb.toString()).putLong("orcache_ts", System.currentTimeMillis()).apply();
            synchronized (Ctx.class) {
                catalog = null;
            }
            if (httpURLConnection != null) {
                httpURLConnection.disconnect();
            }
            return true;
        } catch (Throwable th3) {
            th = th3;
            httpURLConnection2 = httpURLConnection;
            if (httpURLConnection2 != null) {
                httpURLConnection2.disconnect();
            }
            throw th;
        }
    }

    private static long guess(String str) {
        String lowerCase = str.toLowerCase(Locale.US);
        if (lowerCase.contains("gemini")) {
            return 1048576L;
        }
        if (lowerCase.contains("gpt-4.1") || lowerCase.contains("gpt-4-1")) {
            return 1047576L;
        }
        if (lowerCase.contains("gpt-5")) {
            return 400000L;
        }
        if (lowerCase.contains("gpt-4o") || lowerCase.contains("gpt-4-turbo")) {
            return 128000L;
        }
        if (lowerCase.contains("claude")) {
            return 200000L;
        }
        if (lowerCase.contains("grok-4")) {
            return 256000L;
        }
        if (lowerCase.contains("grok")) {
            return 131072L;
        }
        if (lowerCase.contains("kimi") || lowerCase.contains("moonshot")) {
            return 262144L;
        }
        return (lowerCase.contains("deepseek") || lowerCase.contains("qwen") || lowerCase.contains("glm") || lowerCase.contains("llama") || lowerCase.contains("mistral") || lowerCase.contains("mixtral")) ? 131072L : 0L;
    }
}

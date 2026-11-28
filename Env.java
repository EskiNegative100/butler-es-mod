package mxmod;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import mxmod.Gen;

/* loaded from: classes2.dex */
public final class Env {
    public static final int DEFAULT_BUDGET = 2500;
    public static final int DEFAULT_EVERY = 30;
    public static final String LANG = "en";
    public static final int MAX_BATCHES = 8;
    public static final int MAX_LINES = 500;
    public static final int MAX_PINNED = 12;
    private static volatile Context app;
    private static Store store;
    private static final Set<Long> running = Collections.synchronizedSet(new HashSet());
    private static volatile long lastFailToast = 0;

    public static final class ChatRef {
        public long id;
        public String name = "";
        public String character = "";
        public String persona = "";
    }

    public interface Done {
        void done(int i7, String str);
    }

    private Env() {
    }

    public static void init(Context context) {
        if (context != null && app == null) {
            Context applicationContext = context.getApplicationContext();
            if (applicationContext != null) {
                context = applicationContext;
            }
            app = context;
        }
    }

    public static Context ctx() {
        Context context = app;
        if (context == null) {
            try {
                Object invoke = Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, new Object[0]);
                if (invoke instanceof Context) {
                    app = (Context) invoke;
                    return app;
                }
            } catch (Throwable th) {
            }
            throw new IllegalStateException("no context");
        }
        return context;
    }

    public static String t(String str, String str2) {
        return LANG.equals("es") ? str : str2;
    }

    public static synchronized Store store() {
        Store store2;
        synchronized (Env.class) {
            if (store == null) {
                store = new Store(new File(ctx().getFilesDir(), "mxmod"));
            }
            store2 = store;
        }
        return store2;
    }

    private static SharedPreferences p() {
        return ctx().getSharedPreferences("mxmod_prefs", 0);
    }

    public static boolean enabled() {
        return p().getBoolean("enabled", true);
    }

    public static void setEnabled(boolean z6) {
        p().edit().putBoolean("enabled", z6).apply();
    }

    public static boolean auto() {
        return p().getBoolean("auto", false);
    }

    public static void setAuto(boolean z6) {
        p().edit().putBoolean("auto", z6).apply();
    }

    public static int every() {
        return clamp(p().getInt("every", 30), 6, 500);
    }

    public static void setEvery(int i7) {
        p().edit().putInt("every", clamp(i7, 6, 500)).apply();
    }

    public static int budget() {
        return clamp(p().getInt("budget", DEFAULT_BUDGET), 500, 20000);
    }

    public static void setBudget(int i7) {
        p().edit().putInt("budget", clamp(i7, 500, 20000)).apply();
    }

    public static String url() {
        return p().getString("url", "");
    }

    public static String key() {
        return p().getString("key", "");
    }

    public static String model() {
        return p().getString("model", "");
    }

    public static void setApi(String str, String str2, String str3) {
        p().edit().putString("url", str.trim()).putString("key", str2.trim()).putString("model", str3.trim()).apply();
    }

    public static long lastChat() {
        return p().getLong("lastChat", 0L);
    }

    public static void setLastChat(long j7) {
        p().edit().putLong("lastChat", j7).apply();
    }

    static int lastCount(long j7) {
        return p().getInt("last_" + j7, -1);
    }

    static void setLastCount(long j7, int i7) {
        p().edit().putInt("last_" + j7, i7).apply();
    }

    private static int clamp(int i7, int i8, int i9) {
        return Math.max(i8, Math.min(i9, i7));
    }

    public static boolean apiReady() {
        return url().trim().length() > 0 && model().trim().length() > 0;
    }

    private static SQLiteDatabase db() {
        return SQLiteDatabase.openDatabase(ctx().getDatabasePath("butler.db").getPath(), null, 1);
    }

    public static List<ChatRef> chats() {
        Throwable th;
        SQLiteDatabase sQLiteDatabase;
        SQLiteDatabase db;
        SQLiteDatabase sQLiteDatabase2 = null;
        ArrayList arrayList = new ArrayList();
        try {
            db = db();
        } catch (Throwable th2) {
            th = th2;
            sQLiteDatabase = null;
        }
        try {
            Cursor rawQuery = db.rawQuery("SELECT id, characterName, chatName, personaName FROM chats ORDER BY COALESCE(lastMessageAt, 0) DESC LIMIT 300", null);
            while (rawQuery.moveToNext()) {
                try {
                    ChatRef chatRef = new ChatRef();
                    chatRef.id = rawQuery.getLong(0);
                    chatRef.character = rawQuery.isNull(1) ? "" : rawQuery.getString(1);
                    String string = rawQuery.isNull(2) ? "" : rawQuery.getString(2);
                    chatRef.persona = rawQuery.isNull(3) ? "" : rawQuery.getString(3);
                    if (string.trim().length() <= 0) {
                        string = chatRef.character;
                    }
                    chatRef.name = string;
                    arrayList.add(chatRef);
                } finally {
                    rawQuery.close();
                }
            }
            if (db != null) {
                db.close();
            }
        } catch (Throwable th3) {
            sQLiteDatabase2 = db;
            if (sQLiteDatabase2 != null) {
                sQLiteDatabase2.close();
            }
            return arrayList;
        }
        return arrayList;
    }

    public static ChatRef chat(long j7) {
        for (ChatRef chatRef : chats()) {
            if (chatRef.id == j7) {
                return chatRef;
            }
        }
        return null;
    }

    public static int messageCount(long j7) {
        int i7;
        SQLiteDatabase sQLiteDatabase = null;
        try {
            sQLiteDatabase = db();
            Cursor rawQuery = sQLiteDatabase.rawQuery("SELECT COUNT(*) FROM messages WHERE chatId = ? AND isBot = 0 AND serverId IS NOT NULL", new String[]{String.valueOf(j7)});
            try {
                i7 = rawQuery.moveToFirst() ? rawQuery.getInt(0) * 2 : 0;
                if (sQLiteDatabase != null) {
                    sQLiteDatabase.close();
                }
            } finally {
                rawQuery.close();
            }
        } catch (Throwable th) {
            if (sQLiteDatabase != null) {
                sQLiteDatabase.close();
            }
            throw th;
        }
        return i7;
    }

    public static List<Gen.Line> transcript(long j7) {
        SQLiteDatabase sQLiteDatabase;
        SQLiteDatabase sQLiteDatabase2 = null;
        ArrayList arrayList = new ArrayList();
        try {
            sQLiteDatabase = db();
            try {
                Cursor rawQuery = sQLiteDatabase.rawQuery("SELECT isBot, isMain, text FROM messages WHERE chatId = ? AND serverId IS NOT NULL ORDER BY createdAt, localId", new String[]{String.valueOf(j7)});
                String str = null;
                String str2 = null;
                while (rawQuery.moveToNext()) {
                    try {
                        boolean z6 = rawQuery.getInt(0) != 0;
                        boolean z7 = rawQuery.getInt(1) != 0;
                        String string = rawQuery.isNull(2) ? "" : rawQuery.getString(2);
                        if (z6) {
                            if (z7) {
                                str2 = string;
                            }
                            if (string.length() <= 0) {
                                string = str;
                            }
                        } else {
                            if (str2 == null) {
                                str2 = str;
                            }
                            if (str2 != null) {
                                arrayList.add(new Gen.Line(true, str2));
                            }
                            arrayList.add(new Gen.Line(false, string));
                            string = null;
                            str2 = null;
                        }
                        str = string;
                    } finally {
                        rawQuery.close();
                    }
                }
                if (str2 != null) {
                    str = str2;
                }
                if (str != null) {
                    arrayList.add(new Gen.Line(true, str));
                }
                if (sQLiteDatabase != null) {
                    sQLiteDatabase.close();
                }
            } catch (Throwable th) {
                th = th;
                if (sQLiteDatabase != null) {
                    sQLiteDatabase.close();
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            sQLiteDatabase = null;
        }
        return arrayList;
    }

    public static boolean isRunning(long j7) {
        return running.contains(Long.valueOf(j7));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void failToast(String str) {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - lastFailToast >= 300000) {
            lastFailToast = currentTimeMillis;
            Toast.makeText(ctx(), t("Memory Matrix falló: ", "Memory Matrix failed: ") + str, 1).show();
        }
    }

    public static boolean generate(final long j7, final boolean z6, final Done done) {
        if (!running.add(Long.valueOf(j7))) {
            return false;
        }
        final Handler handler = new Handler(Looper.getMainLooper());
        Thread thread = new Thread(new Runnable() { // from class: mxmod.Env.1
            @Override // java.lang.Runnable
            public void run() {
                final String message;
                final int i7;
                int i8;
                try {
                    try {
                    } catch (Throwable th) {
                        message = th.getMessage();
                        if (message == null || message.length() == 0) {
                            message = th.getClass().getSimpleName();
                        }
                        i7 = -1;
                        Env.running.remove(Long.valueOf(j7));
                    }
                    if (!Env.apiReady()) {
                        throw new Exception(Env.t("Falta la URL o el modelo en Ajustes.", "URL or model missing in Settings."));
                    }
                    int max = Math.max(0, Env.messageCount(j7));
                    List<Gen.Line> transcript = Env.transcript(j7);
                    int lastCount = Env.lastCount(j7);
                    List<Gen.Line> subList = transcript.subList(Math.max(0, transcript.size() - Math.max(z6 ? 30 : 6, Math.min(500, (lastCount < 0 || lastCount > max) ? 30 : max - lastCount))), transcript.size());
                    if (subList.isEmpty()) {
                        throw new Exception(Env.t("No encontré mensajes de este chat.", "No messages found for this chat."));
                    }
                    List<Card> load = Env.store().load(j7);
                    ArrayList arrayList = new ArrayList();
                    Iterator<Card> it = load.iterator();
                    while (it.hasNext()) {
                        arrayList.add(it.next().title);
                    }
                    ChatRef chat = Env.chat(j7);
                    String str = chat == null ? "" : chat.character;
                    String str2 = chat == null ? "" : chat.persona;
                    List<List<Gen.Line>> batches = Gen.batches(subList);
                    if (batches.size() > 8) {
                        batches = batches.subList(batches.size() - 8, batches.size());
                    }
                    Iterator<List<Gen.Line>> it2 = batches.iterator();
                    i7 = 0;
                    while (it2.hasNext()) {
                        List<Card> parse = Gen.parse(Gen.complete(Env.url(), Env.key(), Env.model(), Gen.systemPrompt(), Gen.userPrompt(str, str2, arrayList, it2.next())), max);
                        List<Card> load2 = Env.store().load(j7);
                        int i9 = 0;
                        for (Card card : parse) {
                            if (Store.addIfNew(load2, card)) {
                                i9++;
                                arrayList.add(card.title);
                            }
                            i9 = i9;
                        }
                        if (i9 > 0) {
                            Env.store().save(j7, load2);
                            i8 = i7 + i9;
                        } else {
                            i8 = i7;
                        }
                        i7 = i8;
                    }
                    Env.setLastCount(j7, max);
                    Env.running.remove(Long.valueOf(j7));
                    message = null;
                    handler.post(new Runnable() { // from class: mxmod.Env.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                if (done != null) {
                                    done.done(i7, message);
                                } else if (i7 > 0) {
                                    Toast.makeText(Env.ctx(), "Memory Matrix: +" + i7, 1).show();
                                } else if (i7 < 0) {
                                    Env.failToast(message);
                                }
                            } catch (Throwable th2) {
                            }
                        }
                    });
                } catch (Throwable th2) {
                    Env.running.remove(Long.valueOf(j7));
                    throw th2;
                }
            }
        }, "mxmod-gen");
        thread.setDaemon(true);
        thread.start();
        return true;
    }
}

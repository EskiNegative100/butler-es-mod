package com.cherry.butler.es;

import L2.o5;
import L2.q5;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import mxmod.Card;
import mxmod.Ctx;

/* loaded from: classes.dex */
public final class Pool {
    public static final int AGENT = 2;
    private static final String FSEP = "\u001f";
    public static final int MEMORY = 1;
    private static final String SEP = "\u001e";
    public static final int WRITE = 0;
    private static volatile Context app;
    private static volatile SharedPreferences prefs;
    private static final String[] KEYS = {"write", "memory", "agent"};
    private static final int[] counters = new int[3];
    private static volatile WeakReference<Activity> top = new WeakReference<>(null);

    public static final class Preset {
        public String id = "";
        public String name = "";
        public String model = "";
        public String client = "";
    }

    private Pool() {
    }

    public static void init(Context context) {
        if (context != null) {
            try {
                if (app == null) {
                    Context applicationContext = context.getApplicationContext();
                    if (applicationContext == null) {
                        applicationContext = context;
                    }
                    app = applicationContext;
                    prefs = app.getSharedPreferences("model_pool", 0);
                    Random random = new Random();
                    for (int i7 = 0; i7 < counters.length; i7++) {
                        counters[i7] = random.nextInt(Card.MAX_TEXT);
                    }
                    if (context instanceof Application) {
                        ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() { // from class: com.cherry.butler.es.Pool.1
                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivityResumed(Activity activity) {
                                WeakReference unused = Pool.top = new WeakReference(activity);
                            }

                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivityPaused(Activity activity) {
                                if (Pool.top.get() == activity) {
                                    WeakReference unused = Pool.top = new WeakReference(null);
                                }
                            }

                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivityCreated(Activity activity, Bundle bundle) {
                            }

                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivityStarted(Activity activity) {
                            }

                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivityStopped(Activity activity) {
                            }

                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
                            }

                            @Override // android.app.Application.ActivityLifecycleCallbacks
                            public void onActivityDestroyed(Activity activity) {
                            }
                        });
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    public static List<Preset> known() {
        ArrayList arrayList = new ArrayList();
        try {
            SharedPreferences sharedPreferences = prefs;
            String string = sharedPreferences != null ? sharedPreferences.getString("known", null) : null;
            if (string != null && string.length() != 0) {
                String[] split = string.split(SEP);
                for (String str : split) {
                    String[] split2 = str.split(FSEP, -1);
                    if (split2.length >= 3 && split2[0].length() != 0) {
                        Preset preset = new Preset();
                        preset.id = split2[0];
                        preset.name = split2[1];
                        preset.model = split2[2];
                        preset.client = split2.length >= 4 ? split2[3] : "";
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
            SharedPreferences sharedPreferences = prefs;
            String string = sharedPreferences != null ? sharedPreferences.getString("pool_" + KEYS[i7], null) : null;
            if (string != null && string.length() != 0) {
                String[] split = string.split(SEP);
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

    public static void setSelected(int i7, List<String> list) {
        try {
            SharedPreferences sharedPreferences = prefs;
            if (sharedPreferences != null) {
                SharedPreferences.Editor edit = sharedPreferences.edit();
                if (list == null || list.isEmpty()) {
                    edit.remove("pool_" + KEYS[i7]);
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i8 = 0; i8 < list.size(); i8++) {
                        if (i8 > 0) {
                            sb.append(SEP);
                        }
                        sb.append(list.get(i8));
                    }
                    edit.putString("pool_" + KEYS[i7], sb.toString());
                }
                edit.apply();
            }
        } catch (Throwable th) {
        }
    }

    public static void seen(List<?> list) {
        int i7;
        try {
            SharedPreferences sharedPreferences = prefs;
            if (sharedPreferences != null && list != null && !list.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                int i8 = 0;
                for (Object obj : list) {
                    String field = field(obj, "a");
                    if (field == null || field.length() == 0) {
                        i7 = i8;
                    } else {
                        String field2 = field(obj, "b");
                        String field3 = field(obj, "d");
                        String field4 = field(obj, "f");
                        i7 = i8 + 1;
                        if (i8 > 0) {
                            sb.append(SEP);
                        }
                        sb.append(clean(field)).append(FSEP).append(clean(field2)).append(FSEP).append(clean(field3)).append(FSEP).append(clean(field4));
                    }
                    i8 = i7;
                }
                if (i8 > 0) {
                    sharedPreferences.edit().putString("known", sb.toString()).apply();
                }
            }
        } catch (Throwable th) {
        }
    }

    public static q5 pickWrite(q5 q5Var) {
        return pick(q5Var, 0);
    }

    public static q5 pickMemory(q5 q5Var) {
        return pick(q5Var, 1);
    }

    public static o5 pickAgent(o5 o5Var) {
        try {
            String next = next(2);
            Ctx.picked(next, 2);
            if (next != null) {
                return new o5(next, null);
            }
            return o5Var;
        } catch (Throwable th) {
            return o5Var;
        }
    }

    private static q5 pick(q5 q5Var, int i7) {
        try {
            String next = next(i7);
            Ctx.picked(next, i7);
            if (next != null) {
                return new o5(next, null);
            }
            return q5Var;
        } catch (Throwable th) {
            return q5Var;
        }
    }

    private static String next(int i7) {
        if (prefs == null) {
            return null;
        }
        List<String> selected = selected(i7);
        if (selected.isEmpty()) {
            return null;
        }
        List<Preset> known = known();
        if (!known.isEmpty()) {
            ArrayList arrayList = new ArrayList();
            for (String str : selected) {
                Iterator<Preset> it = known.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    if (it.next().id.equals(str)) {
                        arrayList.add(str);
                        break;
                    }
                }
            }
            if (arrayList.isEmpty()) {
                return null;
            }
            selected = arrayList;
        }
        int[] iArr = counters;
        int i8 = iArr[i7];
        iArr[i7] = i8 + 1;
        String str2 = selected.get((Integer.MAX_VALUE & i8) % selected.size());
        for (Preset preset : known) {
            if (preset.id.equals(str2) && preset.client.length() != 0) {
                return preset.client;
            }
        }
        return str2;
    }

    public static void open() {
        try {
            Activity activity = top.get();
            Intent intent = new Intent();
            if (activity != null) {
                intent.setClassName(activity, "com.cherry.butler.es.PoolActivity");
                activity.startActivity(intent);
            } else {
                Context context = app;
                intent.setClassName(context, "com.cherry.butler.es.PoolActivity");
                intent.addFlags(268435456);
                context.startActivity(intent);
            }
        } catch (Throwable th) {
            try {
                Toast.makeText(app, "Model pools: " + th.getClass().getSimpleName(), 1).show();
            } catch (Throwable th2) {
            }
        }
    }

    private static String field(Object obj, String str) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            Object obj2 = declaredField.get(obj);
            return obj2 == null ? "" : String.valueOf(obj2);
        } catch (Throwable th) {
            return "";
        }
    }

    private static String clean(String str) {
        return str == null ? "" : str.replace(SEP, " ").replace(FSEP, " ");
    }
}

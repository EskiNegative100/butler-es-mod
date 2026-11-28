package mxmod;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Locale;

/* loaded from: classes2.dex */
public final class Hook {
    private static volatile WeakReference<Activity> top = new WeakReference<>(null);

    private Hook() {
    }

    public static void init(Context context) {
        try {
            Env.init(context);
            if (context instanceof Application) {
                ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() { // from class: mxmod.Hook.1
                    @Override // android.app.Application.ActivityLifecycleCallbacks
                    public void onActivityResumed(Activity activity) {
                        WeakReference unused = Hook.top = new WeakReference(activity);
                    }

                    @Override // android.app.Application.ActivityLifecycleCallbacks
                    public void onActivityPaused(Activity activity) {
                        if (Hook.top.get() == activity) {
                            WeakReference unused = Hook.top = new WeakReference(null);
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
        } catch (Throwable th) {
        }
    }

    public static void openCtx() {
        try {
            Activity activity = top.get();
            Intent intent = new Intent();
            if (activity != null) {
                intent.setClassName(activity, "mxmod.CtxActivity");
                activity.startActivity(intent);
            } else {
                Context ctx = Env.ctx();
                intent.setClassName(ctx, "mxmod.CtxActivity");
                intent.addFlags(268435456);
                ctx.startActivity(intent);
            }
        } catch (Throwable th) {
            try {
                Toast.makeText(Env.ctx(), "Context: " + th.getClass().getSimpleName(), 1).show();
            } catch (Throwable th2) {
            }
        }
    }

    public static void openMatrix() {
        try {
            Activity activity = top.get();
            Intent intent = new Intent();
            intent.putExtra("fromChat", true);
            if (activity != null) {
                intent.setClassName(activity, "mxmod.MatrixActivity");
                activity.startActivity(intent);
            } else {
                Context ctx = Env.ctx();
                intent.setClassName(ctx, "mxmod.MatrixActivity");
                intent.addFlags(268435456);
                ctx.startActivity(intent);
            }
        } catch (Throwable th) {
            try {
                Toast.makeText(Env.ctx(), "Memory Matrix: " + th.getClass().getSimpleName(), 1).show();
            } catch (Throwable th2) {
            }
        }
    }

    public static String compose(long j7, String str, Object obj, Object obj2) {
        try {
            if (Env.enabled()) {
                String upperCase = String.valueOf(obj).toUpperCase(Locale.ROOT);
                if (!upperCase.contains("SUMMARY")) {
                    if (upperCase.contains("NEW") || upperCase.contains("ALTERNATIVE") || upperCase.contains("CONTINUE")) {
                        maybeGenerate(j7);
                    }
                    return Compose.join(str, Compose.block(Env.store().load(j7), Env.budget()));
                }
                return str;
            }
            return str;
        } catch (Throwable th) {
            return str;
        }
    }

    private static void maybeGenerate(long j7) {
        int messageCount;
        try {
            if (Env.auto() && Env.apiReady() && !Env.isRunning(j7) && (messageCount = Env.messageCount(j7)) >= 0) {
                int lastCount = Env.lastCount(j7);
                if (lastCount < 0 || lastCount > messageCount) {
                    Env.setLastCount(j7, messageCount);
                } else if (messageCount - lastCount >= Env.every()) {
                    Env.generate(j7, false, null);
                }
            }
        } catch (Throwable th) {
        }
    }
}

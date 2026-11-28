package netfix;

import Z5.C1454l;

/* loaded from: classes3.dex */
public final class Net {
    public static volatile C1454l pool;

    public static void fresh() {
        try {
            C1454l c1454l = pool;
            if (c1454l != null) {
                c1454l.a();
            }
        } catch (Throwable th) {
        }
    }
}

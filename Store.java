package mxmod;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;

/* loaded from: classes2.dex */
public final class Store {
    public static final int MAX_CARDS = 500;
    private final File dir;

    public Store(File file) {
        this.dir = file;
        file.mkdirs();
    }

    private File file(long j7) {
        return new File(this.dir, "chat_" + j7 + ".json");
    }

    public synchronized List<Card> load(long j7) {
        ArrayList arrayList;
        synchronized (this) {
            arrayList = new ArrayList();
            File file = file(j7);
            if (file.exists()) {
                try {
                    FileInputStream fileInputStream = new FileInputStream(file);
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[8192];
                    while (true) {
                        int read = fileInputStream.read(bArr);
                        if (read <= 0) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, read);
                    }
                    fileInputStream.close();
                    JSONArray jSONArray = new JSONArray(new String(byteArrayOutputStream.toByteArray(), "UTF-8"));
                    for (int i7 = 0; i7 < jSONArray.length() && arrayList.size() < 500; i7++) {
                        Card fromJson = Card.fromJson(jSONArray.getJSONObject(i7));
                        if (fromJson.id == 0) {
                            fromJson.id = nextId(arrayList);
                        }
                        arrayList.add(fromJson);
                    }
                } catch (Throwable th) {
                    file.renameTo(new File(this.dir, "chat_" + j7 + ".broken." + System.currentTimeMillis()));
                }
            }
        }
        return arrayList;
    }

    public synchronized void save(long j7, List<Card> list) throws Exception {
        JSONArray jSONArray = new JSONArray();
        Iterator<Card> it = list.iterator();
        while (it.hasNext()) {
            jSONArray.put(it.next().toJson());
        }
        File file = new File(this.dir, "chat_" + j7 + ".tmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        fileOutputStream.write(jSONArray.toString().getBytes("UTF-8"));
        fileOutputStream.getFD().sync();
        fileOutputStream.close();
        File file2 = file(j7);
        if (!file.renameTo(file2)) {
            file2.delete();
            if (!file.renameTo(file2)) {
                throw new IOException("could not save cards");
            }
        }
    }

    public synchronized Map<String, float[]> loadPos(long j7) {
        Map<String, float[]> hashMap;
        File file = new File(this.dir, "graph_" + j7 + ".json");
        if (file.exists()) {
            try {
                FileInputStream fileInputStream = new FileInputStream(file);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[8192];
                while (true) {
                    int read = fileInputStream.read(bArr);
                    if (read <= 0) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, read);
                }
                fileInputStream.close();
                hashMap = GraphModel.fromJson(new String(byteArrayOutputStream.toByteArray(), "UTF-8"));
            } catch (Throwable th) {
                hashMap = new HashMap<>();
            }
        } else {
            hashMap = new HashMap<>();
        }
        return hashMap;
    }

    public synchronized void savePos(long j7, Map<String, float[]> map) {
        try {
            File file = new File(this.dir, "graph_" + j7 + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(GraphModel.toJson(map).getBytes("UTF-8"));
            fileOutputStream.close();
            File file2 = new File(this.dir, "graph_" + j7 + ".json");
            if (!file.renameTo(file2)) {
                file2.delete();
                file.renameTo(file2);
            }
        } catch (Throwable th) {
        }
    }

    public static long nextId(List<Card> list) {
        long j7 = 0;
        Iterator<Card> it = list.iterator();
        while (true) {
            long j8 = j7;
            if (!it.hasNext()) {
                return 1 + j8;
            }
            Card next = it.next();
            j7 = next.id > j8 ? next.id : j8;
        }
    }

    public static int pinnedCount(List<Card> list) {
        int i7 = 0;
        Iterator<Card> it = list.iterator();
        while (true) {
            int i8 = i7;
            if (!it.hasNext()) {
                return i8;
            }
            Card next = it.next();
            if (next.pinned && next.active) {
                i8++;
            }
            i7 = i8;
        }
    }

    public static boolean addIfNew(List<Card> list, Card card) {
        if (list.size() >= 500) {
            return false;
        }
        Iterator<Card> it = list.iterator();
        while (it.hasNext()) {
            if (it.next().title.equalsIgnoreCase(card.title)) {
                return false;
            }
        }
        if (card.id == 0) {
            card.id = nextId(list);
        }
        if (card.createdAt == 0) {
            card.createdAt = System.currentTimeMillis();
        }
        list.add(card);
        return true;
    }
}

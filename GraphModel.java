package mxmod;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class GraphModel {
    public static final float CARD_H = 46.0f;
    public static final float CARD_W = 150.0f;
    public static final float CHAR_R = 30.0f;
    private static final float IDEAL = 230.0f;
    public final List<Node> nodes = new ArrayList();
    public final List<int[]> edges = new ArrayList();

    public static final class Node {
        public final Card card;

        /* renamed from: h, reason: collision with root package name */
        public final float f22984h;
        public final boolean isChar;
        public final String key;
        public final String name;
        public boolean placed;

        /* renamed from: w, reason: collision with root package name */
        public final float f22985w;

        /* renamed from: x, reason: collision with root package name */
        public float f22986x;

        /* renamed from: y, reason: collision with root package name */
        public float f22987y;

        Node(Card card, String str) {
            this.isChar = card == null;
            this.card = card;
            this.name = str;
            this.key = this.isChar ? "n:" + GraphModel.norm(str) : "c" + card.id;
            this.f22985w = this.isChar ? 60.0f : 150.0f;
            this.f22984h = this.isChar ? 60.0f : 46.0f;
        }

        float radius() {
            return ((float) Math.sqrt((this.f22985w * this.f22985w) + (this.f22984h * this.f22984h))) / 2.0f;
        }
    }

    static String norm(String str) {
        return str == null ? "" : str.trim().toLowerCase(Locale.ROOT);
    }

    static boolean sameName(String str, String str2) {
        String norm = norm(str);
        String norm2 = norm(str2);
        if (norm.length() == 0 || norm2.length() == 0) {
            return false;
        }
        return norm.equals(norm2) || norm.startsWith(new StringBuilder().append(norm2).append(" ").toString()) || norm2.startsWith(new StringBuilder().append(norm).append(" ").toString());
    }

    public static List<String> namesOf(Card card) {
        ArrayList arrayList = new ArrayList();
        if (card.characters != null) {
            for (String str : card.characters.split("[,;]")) {
                String trim = str.trim();
                if (trim.length() > 0 && trim.length() <= 40) {
                    arrayList.add(trim);
                }
            }
        }
        return arrayList;
    }

    public static GraphModel build(List<Card> list, List<String> list2, Map<String, float[]> map) {
        GraphModel graphModel = new GraphModel();
        ArrayList arrayList = new ArrayList();
        if (list2 != null) {
            for (String str : list2) {
                if (str != null && str.trim().length() > 0) {
                    charNode(graphModel, arrayList, str);
                }
            }
        }
        for (Card card : list) {
            Node node = new Node(card, null);
            int size = graphModel.nodes.size();
            graphModel.nodes.add(node);
            ArrayList arrayList2 = new ArrayList();
            Iterator<String> it = namesOf(card).iterator();
            while (it.hasNext()) {
                int indexOf = graphModel.nodes.indexOf(charNode(graphModel, arrayList, it.next()));
                if (!arrayList2.contains(Integer.valueOf(indexOf))) {
                    arrayList2.add(Integer.valueOf(indexOf));
                    graphModel.edges.add(new int[]{size, indexOf});
                }
            }
        }
        if (map != null) {
            for (Node node2 : graphModel.nodes) {
                float[] fArr = map.get(node2.key);
                if (fArr != null) {
                    node2.f22986x = fArr[0];
                    node2.f22987y = fArr[1];
                    node2.placed = true;
                }
            }
        }
        return graphModel;
    }

    private static Node charNode(GraphModel graphModel, List<Node> list, String str) {
        for (Node node : list) {
            if (sameName(node.name, str)) {
                return node;
            }
        }
        Node node2 = new Node(null, str.trim());
        list.add(node2);
        graphModel.nodes.add(node2);
        return node2;
    }

    private List<Integer> neighbours(int i7) {
        ArrayList arrayList = new ArrayList();
        for (int[] iArr : this.edges) {
            if (iArr[0] == i7) {
                arrayList.add(Integer.valueOf(iArr[1]));
            } else if (iArr[1] == i7) {
                arrayList.add(Integer.valueOf(iArr[0]));
            }
        }
        return arrayList;
    }

    public void layout(boolean z6, int i7) {
        int i8;
        int size = this.nodes.size();
        if (size != 0) {
            boolean[] zArr = new boolean[size];
            int i9 = 0;
            int i10 = 0;
            while (i10 < size) {
                zArr[i10] = z6 || !this.nodes.get(i10).placed;
                int i11 = zArr[i10] ? i9 + 1 : i9;
                i10++;
                i9 = i11;
            }
            if (i9 != 0) {
                float sqrt = (90.0f * ((float) Math.sqrt(size))) + 200.0f;
                for (int i12 = 0; i12 < size; i12++) {
                    if (zArr[i12]) {
                        Node node = this.nodes.get(i12);
                        Random random = new Random((node.key.hashCode() * 31) + size);
                        float f7 = 0.0f;
                        float f8 = 0.0f;
                        int i13 = 0;
                        if (!z6) {
                            Iterator<Integer> it = neighbours(i12).iterator();
                            while (true) {
                                i8 = i13;
                                if (!it.hasNext()) {
                                    break;
                                }
                                Node node2 = this.nodes.get(it.next().intValue());
                                if (node2.placed) {
                                    f7 += node2.f22986x;
                                    f8 += node2.f22987y;
                                    i13 = i8 + 1;
                                } else {
                                    i13 = i8;
                                }
                            }
                        } else {
                            i8 = 0;
                        }
                        double nextDouble = random.nextDouble() * 3.141592653589793d * 2.0d;
                        if (i8 > 0) {
                            float nextFloat = 150.0f + (random.nextFloat() * 100.0f);
                            node.f22986x = (f7 / i8) + (((float) Math.cos(nextDouble)) * nextFloat);
                            node.f22987y = (nextFloat * ((float) Math.sin(nextDouble))) + (f8 / i8);
                        } else {
                            float nextFloat2 = (0.25f + (0.75f * random.nextFloat())) * sqrt;
                            node.f22986x = ((float) Math.cos(nextDouble)) * nextFloat2;
                            node.f22987y = nextFloat2 * ((float) Math.sin(nextDouble));
                        }
                    }
                }
                float[] fArr = new float[size];
                float[] fArr2 = new float[size];
                int i14 = 0;
                while (true) {
                    int i15 = i14;
                    if (i15 >= i7) {
                        break;
                    }
                    float f9 = ((z6 ? 60.0f : 20.0f) * (1.0f - (i15 / i7))) + 2.0f;
                    Arrays.fill(fArr, 0.0f);
                    Arrays.fill(fArr2, 0.0f);
                    for (int i16 = 0; i16 < size; i16++) {
                        if (zArr[i16]) {
                            Node node3 = this.nodes.get(i16);
                            for (int i17 = 0; i17 < size; i17++) {
                                if (i17 != i16) {
                                    Node node4 = this.nodes.get(i17);
                                    float f10 = node3.f22986x - node4.f22986x;
                                    float f11 = node3.f22987y - node4.f22987y;
                                    float f12 = (f10 * f10) + (f11 * f11);
                                    if (f12 < 0.01f) {
                                        f10 = (i16 - i17) * 0.1f;
                                        f11 = 0.1f;
                                        f12 = (f10 * f10) + (0.1f * 0.1f);
                                    }
                                    float sqrt2 = (float) Math.sqrt(f12);
                                    if (sqrt2 <= 700.0f) {
                                        float f13 = 7000.0f / sqrt2;
                                        float radius = (node4.radius() + node3.radius()) * 0.85f;
                                        float f14 = sqrt2 < radius ? ((radius - sqrt2) * 3.0f) + f13 : f13;
                                        fArr[i16] = fArr[i16] + ((f10 / sqrt2) * f14);
                                        fArr2[i16] = (f14 * (f11 / sqrt2)) + fArr2[i16];
                                    }
                                }
                            }
                            fArr[i16] = fArr[i16] - (node3.f22986x * 0.012f);
                            fArr2[i16] = fArr2[i16] - (node3.f22987y * 0.012f);
                        }
                    }
                    for (int[] iArr : this.edges) {
                        Node node5 = this.nodes.get(iArr[0]);
                        Node node6 = this.nodes.get(iArr[1]);
                        float f15 = node6.f22986x - node5.f22986x;
                        float f16 = node6.f22987y - node5.f22987y;
                        float sqrt3 = ((float) Math.sqrt((f15 * f15) + (f16 * f16))) + 0.01f;
                        float f17 = (sqrt3 - IDEAL) * 0.09f;
                        if (zArr[iArr[0]]) {
                            int i18 = iArr[0];
                            fArr[i18] = fArr[i18] + ((f15 / sqrt3) * f17);
                            int i19 = iArr[0];
                            fArr2[i19] = fArr2[i19] + ((f16 / sqrt3) * f17);
                        }
                        if (zArr[iArr[1]]) {
                            int i20 = iArr[1];
                            fArr[i20] = fArr[i20] - ((f15 / sqrt3) * f17);
                            int i21 = iArr[1];
                            fArr2[i21] = fArr2[i21] - ((f16 / sqrt3) * f17);
                        }
                    }
                    for (int i22 = 0; i22 < size; i22++) {
                        if (zArr[i22]) {
                            float sqrt4 = (float) Math.sqrt((fArr[i22] * fArr[i22]) + (fArr2[i22] * fArr2[i22]));
                            if (sqrt4 > f9) {
                                fArr[i22] = (fArr[i22] / sqrt4) * f9;
                                fArr2[i22] = (fArr2[i22] / sqrt4) * f9;
                            }
                            this.nodes.get(i22).f22986x += fArr[i22];
                            this.nodes.get(i22).f22987y += fArr2[i22];
                        }
                    }
                    i14 = i15 + 1;
                }
                Iterator<Node> it2 = this.nodes.iterator();
                while (it2.hasNext()) {
                    it2.next().placed = true;
                }
            }
        }
    }

    public static float snap(float f7, float f8) {
        return Math.round(f7 / f8) * f8;
    }

    public Map<String, float[]> positions() {
        HashMap hashMap = new HashMap();
        for (Node node : this.nodes) {
            hashMap.put(node.key, new float[]{node.f22986x, node.f22987y});
        }
        return hashMap;
    }

    public static String toJson(Map<String, float[]> map) throws Exception {
        JSONObject jSONObject = new JSONObject();
        Iterator<Map.Entry<String, float[]>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            jSONObject.put(it.next().getKey(), new JSONArray().put(r0.getValue()[0]).put(r0.getValue()[1]));
        }
        return jSONObject.toString();
    }

    public static Map<String, float[]> fromJson(String str) {
        HashMap hashMap = new HashMap();
        try {
            JSONObject jSONObject = new JSONObject(str);
            Iterator<String> keys = jSONObject.keys();
            while (keys.hasNext()) {
                String next = keys.next();
                JSONArray optJSONArray = jSONObject.optJSONArray(next);
                if (optJSONArray != null && optJSONArray.length() >= 2) {
                    float optDouble = (float) optJSONArray.optDouble(0, Double.NaN);
                    float optDouble2 = (float) optJSONArray.optDouble(1, Double.NaN);
                    if (!Float.isNaN(optDouble) && !Float.isNaN(optDouble2) && !Float.isInfinite(optDouble) && !Float.isInfinite(optDouble2)) {
                        hashMap.put(next, new float[]{optDouble, optDouble2});
                    }
                }
            }
        } catch (Throwable th) {
        }
        return hashMap;
    }
}

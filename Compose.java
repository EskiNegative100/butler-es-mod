package mxmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public final class Compose {
    private static final Comparator<Card> NEWEST_FIRST = new Comparator<Card>() { // from class: mxmod.Compose.1
        @Override // java.util.Comparator
        public int compare(Card card, Card card2) {
            if (card.turn != card2.turn) {
                return card.turn < card2.turn ? 1 : -1;
            }
            if (card.id >= card2.id) {
                return card.id > card2.id ? -1 : 0;
            }
            return 1;
        }
    };

    private Compose() {
    }

    static String line(Card card) {
        StringBuilder sb = new StringBuilder("- ");
        if (card.title.length() > 0) {
            sb.append(card.title).append(": ");
        }
        sb.append(card.text.replace('\n', ' '));
        if (card.characters.length() > 0) {
            sb.append(" (").append(card.characters).append(")");
        }
        return sb.toString();
    }

    public static String block(List<Card> list, int i7) {
        int i8;
        ArrayList arrayList = new ArrayList();
        ArrayList<Card> arrayList2 = new ArrayList();
        for (Card card : list) {
            if (card.active && card.text.trim().length() != 0) {
                (card.pinned ? arrayList : arrayList2).add(card);
            }
        }
        if (arrayList.isEmpty() && arrayList2.isEmpty()) {
            return "";
        }
        Collections.sort(arrayList, NEWEST_FIRST);
        Collections.reverse(arrayList);
        Collections.sort(arrayList2, NEWEST_FIRST);
        int length = "[Memory Matrix]".length();
        StringBuilder sb = new StringBuilder();
        Iterator it = arrayList.iterator();
        while (true) {
            i8 = length;
            if (!it.hasNext()) {
                break;
            }
            String line = line((Card) it.next());
            if (line.length() + i8 + 1 > i7 && sb.length() > 0) {
                break;
            }
            sb.append('\n').append(line);
            length = line.length() + 1 + i8;
        }
        ArrayList arrayList3 = new ArrayList();
        for (Card card2 : arrayList2) {
            String line2 = line(card2);
            if (line2.length() + i8 + 1 <= i7) {
                arrayList3.add(card2);
                i8 += line2.length() + 1;
            }
        }
        Collections.reverse(arrayList3);
        StringBuilder sb2 = new StringBuilder("[Memory Matrix]");
        sb2.append((CharSequence) sb);
        Iterator it2 = arrayList3.iterator();
        while (it2.hasNext()) {
            sb2.append('\n').append(line((Card) it2.next()));
        }
        return sb2.toString();
    }

    public static String join(String str, String str2) {
        return str2.length() == 0 ? str == null ? "" : str : (str == null || str.trim().length() == 0) ? str2 : str + "\n\n" + str2;
    }
}

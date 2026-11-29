package com.rg.player;

import java.util.Comparator;

/**
 * 自然排序：阿拉伯数字与中文数字都按数值比较，避免
 * 0,1,10,2 以及 第一季,第三季,第二季 这种按字符编码排序的问题。
 */
public class NaturalComparator implements Comparator<String> {

    public static final NaturalComparator INSTANCE = new NaturalComparator();

    /** 中文数字字符。 */
    private static final String CJK_DIGITS = "零〇一二两三四五六七八九";
    private static final int[] CJK_VALUES = {0, 0, 1, 2, 2, 3, 4, 5, 6, 7, 8, 9};
    private static final String CJK_UNITS = "十百千";

    @Override
    public int compare(String a, String b) {
        if (a == null) return b == null ? 0 : -1;
        if (b == null) return 1;
        int i = 0, j = 0;
        while (i < a.length() && j < b.length()) {
            char ca = a.charAt(i);
            char cb = b.charAt(j);
            if (isNumberChar(ca) && isNumberChar(cb)) {
                int si = i, sj = j;
                while (i < a.length() && isNumberChar(a.charAt(i))) i++;
                while (j < b.length() && isNumberChar(b.charAt(j))) j++;
                String na = a.substring(si, i);
                String nb = b.substring(sj, j);
                long va = numberValue(na);
                long vb = numberValue(nb);
                if (va != vb) return va < vb ? -1 : 1;
                // 数值相同（如 1 与 01、一 与 01）时按原串保证稳定
                int c = na.compareTo(nb);
                if (c != 0) return c;
            } else {
                char la = Character.toLowerCase(ca);
                char lb = Character.toLowerCase(cb);
                if (la != lb) return la - lb;
                i++;
                j++;
            }
        }
        return (a.length() - i) - (b.length() - j);
    }

    private static boolean isNumberChar(char c) {
        return Character.isDigit(c) || CJK_DIGITS.indexOf(c) >= 0
                || CJK_UNITS.indexOf(c) >= 0 || c == '万' || c == '亿';
    }

    private static int digitValue(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        int k = CJK_DIGITS.indexOf(c);
        return k < 0 ? -1 : CJK_VALUES[k];
    }

    private static long unitValue(char c) {
        switch (c) {
            case '十': return 10L;
            case '百': return 100L;
            case '千': return 1000L;
            default: return 0L;
        }
    }

    /** 把一段数字串（阿拉伯 / 中文混合）转成数值，中文按 十百千万亿 的读法计算。 */
    static long numberValue(String s) {
        long total = 0L, section = 0L, num = 0L;
        for (int k = 0; k < s.length(); k++) {
            char c = s.charAt(k);
            int dv = digitValue(c);
            if (dv >= 0) {
                num = num * 10 + dv;
                continue;
            }
            long unit = unitValue(c);
            if (unit > 0) {
                section += (num == 0 ? 1 : num) * unit;
                num = 0;
            } else if (c == '万' || c == '亿') {
                long base = c == '万' ? 10000L : 100000000L;
                section += num;
                total += (section == 0 ? 1 : section) * base;
                section = 0;
                num = 0;
            }
        }
        return total + section + num;
    }
}

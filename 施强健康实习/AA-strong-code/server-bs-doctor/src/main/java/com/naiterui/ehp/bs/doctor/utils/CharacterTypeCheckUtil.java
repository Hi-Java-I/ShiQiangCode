package com.naiterui.ehp.bs.doctor.utils;

public class CharacterTypeCheckUtil {
    public static boolean isChinese(String str) {
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if ((ch >= 0x4E00 && ch <= 0x9FFF)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isEnglish(String str) {
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (!((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z'))) {
                return false;
            }
        }
        return true;
    }
}

package com.naiterui.ehp.bs.doctor.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.util.ClassUtils;

/**
 * 将汉字翻译成拼音
 * @author chenlin
 * @since 1.0.0
 */
public class PinYinUtil {

    private static class LazyHolder {
        private static final PinYinUtil INSTANCE = new PinYinUtil();
    }

    public static PinYinUtil getInstance() {
        return LazyHolder.INSTANCE;
    }

    private PinYinUtil() {
        try {
            this.loadContent();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.parseChars();
    }

    private String charsContent = "";
    private static char[] TC_TO_SC_CODE_MAP;
    private Map<String, String> wordsDict = new HashMap<>();

    private static final int WORD_MAX_LEN = 10;
    private static final char SEP = ',';
    private static final char REP = 7;

    private void loadContent() throws IOException {
        InputStream isChars = ClassUtils.getDefaultClassLoader().getResourceAsStream("pinyin/chars.csv");
        this.charsContent = this.inputStream2String(isChars).trim();
        BufferedReader br = new BufferedReader(new InputStreamReader(ClassUtils.getDefaultClassLoader().getResourceAsStream("pinyin/TSCodeMapping.dat"), StandardCharsets.UTF_16));
        char[] buf = new char[0x10000];
        int len = 0;
        len = br.read(buf);
        br.close();
        TC_TO_SC_CODE_MAP = new char[len];
        System.arraycopy(buf, 0, TC_TO_SC_CODE_MAP, 0, len);
    }

    private String inputStream2String(InputStream in) throws IOException {
        StringBuilder out = new StringBuilder();
        byte[] b = new byte[4096];
        for (int n; (n = in.read(b)) != -1;) {
            out.append(new String(b, 0, n));
        }
        return out.toString();
    }

    private void parseChars() {
        String[] charsArr = this.charsContent.split("\n");
        for (String charStr : charsArr) {
            String[] charEle = charStr.split(",");
            this.wordsDict.put(charEle[0].trim(), SEP + charEle[1].trim());
        }
    }

    private String translatePinyin(String content) {
        content = content.replaceAll(SEP + "", REP + "");
        String result = "";
        int len = 0;
        int tailStartIdx = 0;
        int tailEndIdx = 0;
        int leftEndIdx = 0;
        String tail = "";
        String left = content;
        for (; left.length() > 0;) {
            if (tail.length() == 0) {
                len = left.length();
                int cutLen = (len > WORD_MAX_LEN) ? WORD_MAX_LEN : len;
                tailStartIdx = len - cutLen;
                tailEndIdx = len;
                leftEndIdx = tailStartIdx;
                tail = content.substring(tailStartIdx, tailEndIdx);
                left = content.substring(0, leftEndIdx);
            }
            for (; tail.length() > 1;) {
                String value = this.wordsDict.get(tail);
                if (value != null && !value.equals("")) {
                    result = value + result;
                    tail = "";
                    break;
                } else {
                    left = left + tail.charAt(0);
                    tail = tail.substring(1);
                }
            }
            if (tail.length() > 0) {
                String value = this.wordsDict.get(tail);
                value = (value != null) ? value : SEP + tail;
                result = value + result;
                tail = "";
            }
        }
        if (result.charAt(0) == SEP) {
            result = result.substring(1);
        }
        return result;
    }

    /**
     * 拼音，带分隔符
     * @param content 内容
     * @param sep 分隔符
     * @return
     */
    public String translateWithSep(String content, String sep) {
        String result = this.translatePinyin(content);
        result = result.replaceAll(REP + "", sep);
        return result;
    }

    /**
     * 拼音，带分隔符,默认逗号
     * @param content 内容
     * @return
     */
    public String translateWithSep(String content) {
        String result = this.translatePinyin(content);
        result = result.replaceAll(REP + "", ",");
        return result;
    }

    /**
     * 拼音数组，带分隔符
     * @param content
     * @return
     */
    public String[] translateInArray(String content) {
        String result = this.translatePinyin(content);
        String[] resultArray = result.split(SEP + "");
        for (int idx = 0; idx < resultArray.length; idx++) {
            String element = resultArray[idx];
            resultArray[idx] = element.replace(REP, SEP);
        }
        return resultArray;
    }

    /**
     * 将汉字翻译成拼音
     * @param content 内容
     * @return
     */
    public String translate(String content) {
        String result = this.translatePinyin(content);
        result = result.replaceAll(SEP + "", "");
        result = result.replaceAll(REP + "", SEP + "");
        return result;
    }

    /**
     * 除去音调
     * @param content
     * @return
     */
    private String unMark(String content) {
        content = content.replaceAll("ā", "a");
        content = content.replaceAll("á", "a");
        content = content.replaceAll("ǎ", "a");
        content = content.replaceAll("à", "a");

        content = content.replaceAll("ō", "o");
        content = content.replaceAll("ó", "o");
        content = content.replaceAll("ǒ", "o");
        content = content.replaceAll("ò", "o");

        content = content.replaceAll("ē", "e");
        content = content.replaceAll("é", "e");
        content = content.replaceAll("ě", "e");
        content = content.replaceAll("è", "e");

        content = content.replaceAll("ī", "i");
        content = content.replaceAll("í", "i");
        content = content.replaceAll("ǐ", "i");
        content = content.replaceAll("ì", "i");

        content = content.replaceAll("ū", "u");
        content = content.replaceAll("ú", "u");
        content = content.replaceAll("ǔ", "u");
        content = content.replaceAll("ù", "u");

        content = content.replaceAll("ǖ", "ü");
        content = content.replaceAll("ǘ", "ü");
        content = content.replaceAll("ǚ", "ü");
        content = content.replaceAll("ǜ", "ü");

        return content;
    }

    /**
     * 不带音调拼音，带分隔符
     * @param content 内容
     * @param sep 分割符
     * @return
     */
    public String translateWithSepNoMark(String content, String sep) {
        String result = this.translateWithSep(content, sep);
        return this.unMark(result);
    }

    /**
     * 不带音调拼音，带分隔符, 默认逗号
     * @param content
     * @return
     */
    public String translateWithSepNoMark(String content) {
        String result = this.translateWithSep(content, ",");
        return this.unMark(result);
    }

    /**
     * 不带音调拼音
     * @param content
     * @return
     */
    public String translateNoMark(String content) {
        String result = this.translate(content);
        return this.unMark(result);
    }

    /**
     * 不带音调拼音数组，带分隔符
     * @param content
     * @return
     */
    private String[] translateInArrayNoMark(String content) {
        String result = this.translatePinyin(content);
        String[] resultArray = result.split(SEP + "");
        for (int idx = 0; idx < resultArray.length; idx++) {
            String element = resultArray[idx];
            element = this.unMark(element);
            resultArray[idx] = element.replace(REP, SEP);
        }
        return resultArray;
    }

    /**
     * 翻译为拼音首字母
     * @param content
     * @return
     */
    public String translateFirstChar(String content) {
        String[] result = this.translateInArrayNoMark(content);
        String chars = "";
        for (String element : result) {
            chars = chars + element.charAt(0);
        }
        return chars;
    }

    public String translateFirstCharUpper(String content) {
        String str = this.tradToSimp(content);
        return this.translateFirstChar(str).toUpperCase();
    }

    private String tradToSimp(String str) {
        Reader in = new StringReader(str);
        Writer writer = new StringWriter();
        int c;
        try {
            while ((c = in.read()) != -1) {
                char ch = (char) c;
                if (Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS.equals(Character.UnicodeBlock.of(ch))) { // 字符映射
                    writer.write(TC_TO_SC_CODE_MAP[ch - '\u4E00']);
                } else {
                    writer.write(ch);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return writer.toString();
    }

}

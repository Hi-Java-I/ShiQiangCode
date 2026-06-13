package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/16 17:40
 */
public class RecommendPrescriptionUtils {

    private RecommendPrescriptionUtils() {

    }


    public static String getSuggestionCycleStr(Integer suggestionCycleBegin, Integer suggestionCycleEnd) {
        String content;
        if (!judgeNum(suggestionCycleBegin) && !judgeNum(suggestionCycleEnd)) {
            return null;
        }

        if (Objects.equals(suggestionCycleBegin, suggestionCycleEnd)) {
            return String.format("%s", suggestionCycleBegin);
        }

        if (!judgeNum(suggestionCycleBegin)) {
            suggestionCycleBegin = null;
        }

        if (!judgeNum(suggestionCycleEnd)) {
            suggestionCycleEnd = null;
        }

        content = String.format("%s-%s", suggestionCycleBegin, suggestionCycleEnd);
        if (content.contains("null")) {
            content = CharSequenceUtil.removeAny(content, "-", "null");
        }

        return content;
    }

    public static boolean judgeNum(Integer suggestionCycle) {
        return null != suggestionCycle && 0 != suggestionCycle;
    }
}

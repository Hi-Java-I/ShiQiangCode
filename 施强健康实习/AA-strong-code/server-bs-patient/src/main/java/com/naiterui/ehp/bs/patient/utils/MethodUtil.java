package com.naiterui.ehp.bs.patient.utils;

import com.naiterui.ehp.bp.utils.date.DateUtil;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author yiren
 * @date 2018-06-30
 */
public class MethodUtil {
    public static Integer toInteger(String string){
        if (StringUtils.isNotEmpty(string)){
            return Integer.valueOf(string);
        }
        return 0;
    }


    /**
     * 获取前多少天的日期
     * @param date
     * @param beforeDays
     * @return
     */
    public static String[] getDays(Date date, String format, int beforeDays){
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        String[] result = new String[beforeDays];
        for (int i = 0; i < beforeDays; i++){
            result[i] = sdf.format(DateUtil.addDays(date, -(i+1)));
        }
        return result;
    }

    public static <T>Set<T> merge(Set<T> set1, Set<T> set2){
        Set<T> result = new HashSet<>();
        if (set1 != null){
            result.addAll(set1);
        }
        if (set2 != null){
            result.addAll(set2);
        }
        return result;
    }
    public static Set<Long> convert(Set<String> set){
        return Optional.ofNullable(set).orElseGet(HashSet::new)
                .stream().map(s -> Long.valueOf(s))
                .collect(Collectors.toSet());
    }

}

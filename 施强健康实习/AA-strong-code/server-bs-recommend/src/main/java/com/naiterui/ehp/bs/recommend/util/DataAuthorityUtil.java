package com.naiterui.ehp.bs.recommend.util;

import com.drstrong.health.common.model.Result;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;


public class DataAuthorityUtil {

    public static Set<Long> resultChangeToSet(Result<String> dataAuthResult) {
        Set<Long> authId = new HashSet<>();
        if (dataAuthResult != null) {
            String authStr = dataAuthResult.getData();
            authStr = authStr.substring(1, authStr.length() -1);
            if (Objects.equals(authStr, "")) {
                return authId;
            } else {
                String[] authArr = authStr.split(",");
                authId = Arrays.stream(authArr).map(item -> Long.parseLong(item.trim())).collect(Collectors.toSet());
            }
        }
        return authId;
    }

    public static List<Long> resultChangeToList(Result<String> dataAuthResult) {
        List<Long> authId = new ArrayList<>();
        if (dataAuthResult == null) {
            return authId;
        }

        String authStr = dataAuthResult.getData();
        if (StringUtils.isNotBlank(authStr) && !Objects.equals("null", authStr)) {
            authStr = authStr.substring(1, authStr.length() - 1);
            if (Objects.equals(authStr, "")) {
                return authId;
            } else {
                String[] authArr = authStr.split(",");
                authId = Arrays.stream(authArr).map(item -> Long.parseLong(item.trim())).collect(Collectors.toList());
            }
        }

        return authId;
    }

}

//package com.naiterui.ehp.bs.cms.common.interceptor;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.web.servlet.HandlerInterceptor;
//
//import com.google.common.collect.Lists;
//import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;
//import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
//
///**
// * <pre>
// *   sql 攻击拦截器
// * </pre>
// *
// * @author 王泽浩
// * @date 2019-06-22 11:23
// * @since 1.0.0
// */
//public class SqlInjectInterceptor implements HandlerInterceptor {
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(SqlInjectInterceptor.class);
//
//    @Override
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        Map<String, String[]> parameterMap = request.getParameterMap();
//        for (String[] strings : parameterMap.values()) {
//            for (String s : strings) {
//                if (this.sqlValidate(s)) {
//                    LOGGER.error("当前请求存在sql注入攻击 {}  请求参数：{}", request.getRequestURI(), JsonMapper.toJson(parameterMap));
//                    response.setContentType("application/json;charset=utf-8");
//                    response.getWriter().println(JsonMapper.toJson(ResponseEntity.error("当前请求存在非法字符！")));
//                    return false;
//                }
//            }
//        }
//        return true;
//    }
//
//    // 效验
//    private boolean sqlValidate(String str) {
//        if (Lists.newArrayList("orderNum", "createdAt", "order_status").contains(str)) {
//            return false;
//        }
//        // 统一转为小写
//        str = str.toLowerCase();
//        // 过滤掉的sql关键字，可以手动添加
//        String badStr = "'|and|exec|execute|insert|select|delete|update|count|drop|*|%|chr|mid|master|truncate|" + "char|declare|sitename|net user|xp_cmdshell|;|or|-|+|,|like'|and|exec|execute|insert|create|drop|" + "table|from|grant|use|group_concat|column_name|" + "information_schema.columns|table_schema|union|where|select|delete|update|order|by|count|*|" + "chr|mid|master|truncate|char|declare|or|;|-|--|+|,|like|//|/|%|#";
//        String[] badStrs = badStr.split("\\|");
//        List<String> collect = Arrays.stream(badStrs).collect(Collectors.toList());
//        for (String s : collect) {
//            if (str.contains(s)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//}

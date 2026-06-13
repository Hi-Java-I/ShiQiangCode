package com.drstrong.health.satoken.config;

import cn.dev33.satoken.action.SaTokenActionDefaultImpl;
import cn.dev33.satoken.util.SaFoxUtil;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/7/29 17:42
 */
public class MyTokenStyle extends SaTokenActionDefaultImpl {
    @Override
    public String createToken(Object loginId, String loginType) {
        return String.format("%s-%s", SaFoxUtil.getRandomString(32), loginId);
    }
}

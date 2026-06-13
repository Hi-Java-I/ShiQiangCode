package com.drstrong.health.uaa.utils;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.uaa.domain.UcRole;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.domain.erp.ErpLoginResult;
import com.drstrong.health.uaa.enumeration.ServerErrorCodeEnum;
import com.drstrong.health.uaa.properties.UaaProperties;
import com.drstrong.health.user.enums.AccountStatusEnum;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class AccountUtil {
    private AccountUtil() {
    }

    public static boolean existsUser(UcUser ucUser, Integer accountType) {
        return null != ucUser && ucUser.getUcRoleList().stream().map(UcRole::getRoleName).collect(Collectors.toList()).contains(AccountTypeEnum.getByValue(accountType).getDescription());
    }

    public static ErpLoginResult loginErp(String username, String password) {
        UaaProperties uaaProperties = SpringContextHolder.getBean(UaaProperties.class);
        return JSON.parseObject(HttpUtil.post(uaaProperties.getErpUrl(), buildLoginParamMap(username, password)), ErpLoginResult.class);
    }

    /**
     * 生成erp登录参数
     *
     * @param userName
     * @param password
     * @return
     */
    private static Map<String, Object> buildLoginParamMap(String userName, String password) {
        TreeMap<String, Object> paramMap = new TreeMap<>();
        paramMap.put("userName", userName);
        paramMap.put("password", password);
        return paramMap;
    }

    public static void validateDisable(Integer accountStatus) {
        Ensure.that(AccountStatusEnum.isDisable(accountStatus)).isFalse().orThrowBusinessException(ServerErrorCodeEnum.ACCOUNT_DISABLED);
    }
}

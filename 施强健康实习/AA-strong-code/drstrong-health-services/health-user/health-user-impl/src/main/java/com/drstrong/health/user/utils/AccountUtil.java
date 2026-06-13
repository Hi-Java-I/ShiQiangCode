package com.drstrong.health.user.utils;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.user.entity.UcRoleEntity;
import com.drstrong.health.user.entity.UcUserEntity;

import java.util.stream.Collectors;

public class AccountUtil {

    public static boolean existsUser(UcUserEntity ucUser, Integer accountType) {
        return null != ucUser && ucUser.getUcRoleList().stream().map(UcRoleEntity::getRoleName)
                .collect(Collectors.toList()).contains(AccountTypeEnum.getByValue(accountType).getDescription());
    }

}

package com.drstrong.health.cure.handler;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AvatarUrlResolver {

    @Value("${doctor.img-url}")
    private String doctorImgUrl;

    public String resolve(Integer userType, String avatar) {
        if (StrUtil.isBlank(avatar)) {
            return null;
        }

        // 患者头像：已是完整路径，直接返回
        if (UserTypeEnum.PATIENT.getValue().equals(userType)) {
            return avatar;
        }

        // 医生头像：已是完整 URL
        if (avatar.startsWith("http")) {
            return avatar;
        }

        // 医生头像：相对路径，拼域名
        if (UserTypeEnum.DOCTOR.getValue().equals(userType)) {
            return doctorImgUrl + avatar;
        }

        throw new BusinessException("未知的用户类型：" + userType);
    }

}

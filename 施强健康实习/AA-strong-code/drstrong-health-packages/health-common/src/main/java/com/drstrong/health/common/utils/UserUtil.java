package com.drstrong.health.common.utils;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

/**
 * @author Mars
 * @description 用户信息工具类
 * @createDate 2021/9/6 16:20
 */
public class UserUtil {
    public static final String EM_PATIENT_PREFIX = "p";
    public static final String EM_ASSISTANT_PREFIX = "a";
    public static final String EM_DOCTOR_ASSISTANT_PREFIX = "z";
    public static final String EM_DOCTOR_HELPER_PREFIX = "h";
    public static final String EM_TREASURER_PREFIX = "t";
    public static final String STRONG_HEALTH_ADMIN = "stronghealthadmin";

    /**
     * 20250321 发现线上存在很多值为strongHealthAdmin的数据，这种也表示医助人员
     */
    public static final String STRONG_HEALTH_ADMIN_HUMP = "strongHealthAdmin";

    private UserUtil() {

    }


    public static Long getUserId() {
        String userId = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.USER_ID_HEADER);
        if (ObjectUtils.isEmpty(userId)) {
            userId = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.USER_ID_HEAD);
        }
        Ensure.that(userId).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.SESSION_INVALID);
        return Long.valueOf(userId);
    }

    public static Integer getRole() {
        String role = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEADER);
        if (ObjectUtils.isEmpty(role)) {
            role = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEAD);
        }

        Ensure.that(role).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.SESSION_INVALID);
        return Integer.parseInt(role);
    }

    public static Integer getIdentityType() {
        Integer role = getRole();
        return getIdentityTypeByRole(role);
    }

    /**
     * 根据role 获取用户类型
     * @return
     */
    public static Integer getIdentityTypeByRole(Integer role) {
        return role.equals(AccountTypeEnum.DOCTOR.getValue())
                ? UserTypeEnum.DOCTOR.getValue() : role.equals(AccountTypeEnum.PATIENT.getValue())
                ? UserTypeEnum.PATIENT.getValue() : role.equals(AccountTypeEnum.ASSISTANT.getValue())
                ? UserTypeEnum.ASSISTANT.getValue() : role.equals(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                ? UserTypeEnum.DOCTOR_ASSISTANT.getValue() : role.equals(AccountTypeEnum.DOCTOR_HELPER.getValue())
                ? UserTypeEnum.DOCTOR_HELPER.getValue() : role.equals(AccountTypeEnum.TREASURER.getValue())
                ? UserTypeEnum.TREASURER.getValue() : null;
    }

    public static Integer getIdentityTypeDefaultDoctor() {
        String roleString = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEADER);

        if (CharSequenceUtil.isEmpty(roleString)) {
            roleString = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEAD);
        }
        if (StringUtils.isEmpty(roleString)) {
            return UserTypeEnum.DOCTOR.getValue();
        }
        Integer role = Integer.parseInt(roleString);
        return role.equals(AccountTypeEnum.DOCTOR.getValue())
                ? UserTypeEnum.DOCTOR.getValue() : role.equals(AccountTypeEnum.PATIENT.getValue())
                ? UserTypeEnum.PATIENT.getValue() : role.equals(AccountTypeEnum.ASSISTANT.getValue())
                ? UserTypeEnum.ASSISTANT.getValue() : role.equals(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                ? UserTypeEnum.DOCTOR_ASSISTANT.getValue() : role.equals(AccountTypeEnum.DOCTOR_HELPER.getValue())
                ? UserTypeEnum.DOCTOR_HELPER.getValue() : role.equals(AccountTypeEnum.TREASURER.getValue())
                ? UserTypeEnum.TREASURER.getValue() : null;
    }

    public static String getEmUserId(Long ucUserId, UserTypeEnum userTypeEnum) {
        if (userTypeEnum == UserTypeEnum.DOCTOR) {
            return String.valueOf(ucUserId);
        } else if (userTypeEnum == UserTypeEnum.PATIENT) {
            return EM_PATIENT_PREFIX + ucUserId;
        } else if (userTypeEnum == UserTypeEnum.ASSISTANT) {
            return EM_ASSISTANT_PREFIX + ucUserId;
        } else if (userTypeEnum == UserTypeEnum.DOCTOR_ASSISTANT) {
            return EM_DOCTOR_ASSISTANT_PREFIX + ucUserId;
        } else if (userTypeEnum == UserTypeEnum.DOCTOR_HELPER) {
            return EM_DOCTOR_HELPER_PREFIX + ucUserId;
        } else if (userTypeEnum == UserTypeEnum.TREASURER) {
            return EM_TREASURER_PREFIX + ucUserId;
        } else {
            return StringUtils.EMPTY;
        }
    }

    public static String getEmUserId(Long ucUserId, Integer accountType) {
        if (AccountTypeEnum.isDoctor(accountType)) {
            return String.valueOf(ucUserId);
        } else if (AccountTypeEnum.isPatient(accountType)) {
            return EM_PATIENT_PREFIX + ucUserId;
        } else if (AccountTypeEnum.isAssistant(accountType)) {
            return EM_ASSISTANT_PREFIX + ucUserId;
        } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
            return EM_DOCTOR_ASSISTANT_PREFIX + ucUserId;
        } else if (AccountTypeEnum.isDoctorHelper(accountType)) {
            return EM_DOCTOR_HELPER_PREFIX + ucUserId;
        } else if (AccountTypeEnum.isTreasurer(accountType)) {
            return EM_TREASURER_PREFIX + ucUserId;
        } else {
            return StringUtils.EMPTY;
        }
    }

    public static String getEmUserId(String ucUserId, UserTypeEnum userTypeEnum) {
        return getEmUserId(Long.valueOf(ucUserId), userTypeEnum);
    }



    //根据前缀获取对应的AccountTypeEnum的roleId值
    public static Integer getAccountTypeByEmUserId(String emUserId) {
        if (emUserId.startsWith(EM_PATIENT_PREFIX)) {
            return AccountTypeEnum.PATIENT.getValue();
        } else if (emUserId.startsWith(EM_ASSISTANT_PREFIX)) {
            return AccountTypeEnum.ASSISTANT.getValue();
        } else if (emUserId.startsWith(EM_DOCTOR_ASSISTANT_PREFIX)) {
            return AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
        } else if (emUserId.startsWith(EM_DOCTOR_HELPER_PREFIX)) {
            return AccountTypeEnum.DOCTOR_HELPER.getValue();
        } else if (emUserId.startsWith(EM_TREASURER_PREFIX)) {
            return AccountTypeEnum.TREASURER.getValue();
        } else if (StringUtils.isNumeric(emUserId)) {
            //如果为整数类型则为医生
            return AccountTypeEnum.DOCTOR.getValue();
        } else {
            //默认为系统发送
            return AccountTypeEnum.SYSTEM.getValue();
        }
    }

    public static Long getUcUserIdByEmUserIdDirect(String emUserId) {
        if (emUserId.startsWith(EM_PATIENT_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_PATIENT_PREFIX));
        } else if (emUserId.startsWith(EM_ASSISTANT_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_ASSISTANT_PREFIX));
        } else if (emUserId.startsWith(EM_DOCTOR_ASSISTANT_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_DOCTOR_ASSISTANT_PREFIX));
        } else if (emUserId.startsWith(EM_DOCTOR_HELPER_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_DOCTOR_HELPER_PREFIX));
        } else if (emUserId.startsWith(EM_TREASURER_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_TREASURER_PREFIX));
        }else if (StringUtils.isNumeric(emUserId)) {
            //如果为整数类型则为医生
            return Long.parseLong(emUserId);
        } else {
            return null;
        }
    }

    public static Long getUcUserIdByEmUserId(String emUserId) {
        if (emUserId.startsWith(EM_PATIENT_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_PATIENT_PREFIX));
        } else if (emUserId.startsWith(EM_ASSISTANT_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_ASSISTANT_PREFIX));
        } else if (emUserId.startsWith(EM_DOCTOR_ASSISTANT_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_DOCTOR_ASSISTANT_PREFIX));
        } else if (emUserId.startsWith(EM_DOCTOR_HELPER_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_DOCTOR_HELPER_PREFIX));
        } else if (emUserId.startsWith(EM_TREASURER_PREFIX)) {
            return Long.parseLong(StringUtils.substringAfter(emUserId, EM_TREASURER_PREFIX));
        } else {
            return Long.parseLong(emUserId);
        }
    }

    public static UserTypeEnum getUcUserTypeByEmUserId(String emUserId) {
        if (emUserId.startsWith(EM_PATIENT_PREFIX)) {
            return UserTypeEnum.PATIENT;
        } else if (emUserId.startsWith(EM_ASSISTANT_PREFIX)) {
            return UserTypeEnum.ASSISTANT;
        } else if (emUserId.startsWith(EM_DOCTOR_ASSISTANT_PREFIX) || STRONG_HEALTH_ADMIN.equals(emUserId) || STRONG_HEALTH_ADMIN_HUMP.equals(emUserId)) {
            return UserTypeEnum.DOCTOR_ASSISTANT;
        } else if (emUserId.startsWith(EM_DOCTOR_HELPER_PREFIX)) {
            return UserTypeEnum.DOCTOR_HELPER;
        } else if (emUserId.startsWith(EM_TREASURER_PREFIX)) {
            return UserTypeEnum.TREASURER;
        } else {
            return UserTypeEnum.DOCTOR;
        }
    }

    public static String getCurrentEmUserId(Long ucUserId) {
        return getEmUserId(ucUserId, UserTypeEnum.getByValue(getRole()));
    }
}

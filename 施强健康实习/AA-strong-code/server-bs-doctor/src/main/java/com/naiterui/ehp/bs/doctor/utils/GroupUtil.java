package com.naiterui.ehp.bs.doctor.utils;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author liping
 * @since 2023/5/8
 */
@Slf4j
public class GroupUtil {

    /**
     * 处理名称
     */
    public static String handleName(String groupName) {
        if (null != groupName) {
            groupName = groupName.trim().replaceAll("\\s+", " ").replaceAll(" +", " ");
        }
        return groupName;
    }

    /**
     * 校验组名是否为空
     */
    public static void checkGroupNameIsBlank(String groupName) {
        if (StringUtils.isBlank(groupName)) {
            log.info("组名不能为空：{}", groupName);
            throw new BusinessException(BaseExceptionCodes.EMOJI_ERROR);
        }
    }

    /**
     * 校验组名长度
     */
    public static void checkGroupNameLength(String groupName) {
        if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_PATIENTGROUPNAME, groupName)) {
            log.info("组名长度不合格：{}", groupName);
            throw new BusinessException(BaseExceptionCodes.INVALID_CONTENT_LENGTH);
        }
    }

    /**
     * 校验组名格式
     */
    public static void checkGroupNameFormat(String groupName) {
        if (!groupName.matches(NameUtils.VALIDATE_REGEX_PT_GROUP_NAME)) {
            log.info("组名格式不合格：{}", groupName);
            throw new BusinessException(BaseExceptionCodes.EMOJI_ERROR);
        }
    }

    /**
     * 校验组名格式
     */
    public static Integer getQuitGroupStatusByOperType(Integer operType) {
        Integer result;
        if (Objects.equals(operType, OperateTypeEnum.DOCTOR.getCode())) {
            result = ActivityGroupConstant.DOCTOR_EXIT_GROUP_STATUS;
        } else if (Objects.equals(operType, OperateTypeEnum.CMS.getCode())) {
            result = ActivityGroupConstant.CMS_EXIT_GROUP_STATUS;
        } else if (Objects.equals(operType, OperateTypeEnum.SALES_PERSON.getCode())) {
            result = ActivityGroupConstant.ASSISTANT_EXIT_GROUP_STATUS;
        } else if (Objects.equals(operType, OperateTypeEnum.DOCTOR_HELPER.getCode())) {
            result = ActivityGroupConstant.DOCTER_HELPER_EXIT_GROUP_STATUS;
        } else {
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
        }
        return result;
    }

    /**
     * 构建组解散信息的response
     * 返回code：13030101
     * 返回提示信息：临观活动结束，“%s”组已解散
     * @param activityName
     * @param response
     */
    public static void buildGroupDisbandResponse(String activityName, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_DISBAND_REMIND);
        response.setMsg(String.format(ActivityGroupConstant.DISBAND_REMIND_STR, activityName));
    }

    /**
     * 构建患者退组信息的response
     * 返回code：13030106
     * 返回提示信息：患者退组信息
     * @param tipStr
     * @param response
     */
    public static void buildPatientQuitGroupTip(String tipStr, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_PATIENT_QUIT_GROUP_REMIND);
        response.setMsg(tipStr);
    }

    /**
     * 构建患者无法入组信息的response
     * 返回code：13030102
     * 多个返回提示信息：%s无法加入【%s】组，1个患者只能入1个平台组，其他患者已成功加入
     * 全部患者返回提示信息：%s无法加入【%s】组，1个患者只能入1个平台组
     * @param patientNames
     * @param groupName
     * @param allCantJoin
     * @param response
     */
    public static void buildPatientCantJoinGroupResponse(String patientNames, String groupName, Boolean allCantJoin, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_PATIENT_CANT_IN_REMIND);
        if (Boolean.TRUE.equals(allCantJoin)) {
            response.setMsg(String.format(ActivityGroupConstant.ALL_CANT_JOIN_GROUP_STR, patientNames, groupName));
        } else {
            response.setMsg(String.format(ActivityGroupConstant.PART_CANT_JOIN_GROUP_STR, patientNames, groupName));
        }
    }

    /**
     * 构建患者无法退组信息的response
     * 返回code：13030103
     * 返回提示信息：患者%s随访进行中，移出组后，临观随访计划则停止发送
     * @param patientNames
     * @param response
     */
    public static void buildPatientCantOutGroupResponse(String patientNames, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_PATIENT_CANT_OUT_REMIND);
        response.setMsg(String.format(ActivityGroupConstant.CANT_OUT_GROUP_STR, patientNames));
    }

    /**
     * 构建患者换组提醒信息的response
     * 返回code：13030104
     * 医生端返回提示信息：患者只能入1个平台组，是否将患者从【%s】组移动到【%s】组，移动后原组随访计划失效。
     * 销售端返回提示信息：患者只能入1个平台组，变更患者分组会同步到医生端展示给医生，是否将患者从【%s】组移动到【%s】组，移动后原组随访计划失效。。
     * @param operType
     * @param oldGroupName
     * @param newGroupName
     * @param response
     */
    public static void buildPatientChangeGroupRemindResponse(Integer operType, String oldGroupName, String newGroupName, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_PATIENT_CHANGE_GROUP_REMIND);
        if (Objects.equals(operType, OperateTypeEnum.DOCTOR.getCode())) {
            response.setMsg(String.format(ActivityGroupConstant.DOCTOR_CHANGE_GROUP_STR, oldGroupName, newGroupName));
        } else if (Objects.equals(operType, OperateTypeEnum.SALES_PERSON.getCode()) || Objects.equals(operType, OperateTypeEnum.DOCTOR_HELPER.getCode())) {
            response.setMsg(String.format(ActivityGroupConstant.SALES_CHANGE_GROUP_STR, oldGroupName, newGroupName));
        }
    }

    /**
     * 构建患者无法退组信息的response
     * 返回code：13030105
     * 返回提示信息：患者%s已无法删除，其他患者已成功删除。
     * @param patientNames
     * @param response
     */
    public static void buildPatientHaveOutRemindResponse(String patientNames, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_PATIENT_HAVE_OUT_REMIND);
        response.setMsg(String.format(ActivityGroupConstant.HAVE_OUT_GROUP_STR, patientNames));
    }

    /**
     * 临观活动已经结束的response
     * 返回code：13030107
     * 返回提示信息：该临观活动已经结束，无法加入
     * @param response
     */
    public static void buildActivityHaveEndResponse(ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.ACTIVITY_HAVE_END);
        response.setMsg(ActivityGroupConstant.ACTIVITY_HAVE_END_STR);
    }

    /**
     * 患者成功入组的response
     * 返回code：13030108
     * 返回提示信息：患者已成功加入%s
     * @param groupName
     * @param response
     */
    public static void buildPatientJoinGroupResponse(String groupName, ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.PATIENT_JOIN_GROUP_SUCCESS);
        response.setMsg(String.format(ActivityGroupConstant.PATIENT_JOIN_GROUP_SUCCESS_STR, groupName));
    }

    /**
     * 构建患者无法入组信息的response
     * 返回code：13030109
     * 返回提示信息：患者已在其他组中，无法加入。
     * @param response
     */
    public static void buildPatientHaveInOtherResponse(ResponseVO<Void> response) {
        response.setCode(BaseExceptionCodes.PATIENT_HAVE_IN_OTHER_GROUP);
        response.setMsg(ActivityGroupConstant.PATIENT_HAVE_IN_OTHER_GROUP_STR);
    }

    public static String buildPatientOutActivityGroupStr(Integer operateType) {
        switch (operateType) {
            case ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS: return ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS_STR;
            case ActivityGroupConstant.DOCTOR_EXIT_GROUP_STATUS: return ActivityGroupConstant.DOCTOR_EXIT_GROUP_STATUS_STR;
            case ActivityGroupConstant.WITHDRAW_EXIT_GROUP_STATUS: return ActivityGroupConstant.WITHDRAW_EXIT_GROUP_STATUS_STR;
            case ActivityGroupConstant.POSTSALE_EXIT_GROUP_STATUS: return ActivityGroupConstant.POSTSALE_EXIT_GROUP_STATUS_STR;
            case ActivityGroupConstant.ASSISTANT_EXIT_GROUP_STATUS: return ActivityGroupConstant.ASSISTANT_EXIT_GROUP_STATUS_STR;
            case ActivityGroupConstant.CMS_EXIT_GROUP_STATUS: return ActivityGroupConstant.CMS_EXIT_GROUP_STATUS_STR;
            case ActivityGroupConstant.DOCTER_HELPER_EXIT_GROUP_STATUS: return ActivityGroupConstant.DOCTER_HELPER_EXIT_GROUP_STATUS_STR;
            default: return "";
        }
    }

    public static Integer getAccountTypeByOperateType(Integer operateType) {
        if (Objects.equals(operateType, OperateTypeEnum.DOCTOR.getCode())) {
            return AccountTypeEnum.DOCTOR.getValue();
        } else if (Objects.equals(operateType, OperateTypeEnum.SALES_PERSON.getCode())) {
            return AccountTypeEnum.ASSISTANT.getValue();
        } else {
            return 0;
        }
    }

}

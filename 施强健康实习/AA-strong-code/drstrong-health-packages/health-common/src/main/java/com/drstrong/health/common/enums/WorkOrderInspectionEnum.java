package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2024/11/14 15:26
 * @ClassName: WorkOrderInspectionEnum
 * @Description : 复诊提醒工单质检规则Code枚举
 */
@Getter
@AllArgsConstructor
@Slf4j
public enum WorkOrderInspectionEnum {

    BD_TO_DOCTOR_CONFIRM_AWARENESS(1, "BdToDoctor@ConfirmAwareness", "BD确认医生已知晓"),
    BD_TO_DOCTOR_UPDATE_DATES(2, "BdToDoctor@UpdateDates", "BD批量修改医生复诊日期"),
    BD_TO_DOCTOR_UNABLE_CONTACT(3, "BdToDoctor@UnableContact", "BD无法联系医生"),

    BD_TO_PATIENT_CONFIRM_AWARENESS(4, "BdToPatient@ConfirmAwareness", "BD确认患者已知晓"),
    BD_TO_PATIENT_UPDATE_DATES(5, "BdToPatient@UpdateDates", "BD修改患者复诊日期"),
    BD_TO_PATIENT_CONFIRM_REVISITED(6, "BdToPatient@ConfirmRevisited", "BD确认患者已复诊"),
    BD_TO_PATIENT_CONFIRM_REVISITED_2(-6, "BdToPatient@ConfirmRevisited2", "BD确认患者已复诊(痕迹)"),
    BD_TO_PATIENT_UNABLE_CONTACT(7, "BdToPatient@UnableContact", "BD无法联系患者"),

    DA_TO_DOCTOR_CONFIRM_AWARENESS(8, "DaToDoctor@ConfirmAwareness", "健管确认医生已知晓"),
    DA_TO_DOCTOR_UPDATE_DATES(9, "DaToDoctor@UpdateDates", "健管批量修改医生复诊日期"),
    DA_TO_DOCTOR_UNABLE_CONTACT(10, "DaToDoctor@UnableContact", "健管无法联系医生"),

    DA_TO_PATIENT_CONFIRM_AWARENESS(11, "DaToPatient@ConfirmAwareness", "健管确认患者已知晓"),
    DA_TO_PATIENT_UPDATE_DATES(12, "DaToPatient@UpdateDates", "健管修改患者复诊日期"),
    DA_TO_PATIENT_CONFIRM_REVISITED(13, "DaToPatient@ConfirmRevisited", "健管确认患者已复诊"),
    DA_TO_PATIENT_CONFIRM_REVISITED_2(-13, "DaToPatient@ConfirmRevisited2", "健管确认患者已复诊(痕迹)"),
    DA_TO_PATIENT_UNABLE_CONTACT(14, "DaToPatient@UnableContact", "健管无法联系患者");

    private Integer value;

    private String code;

    private String detail;

    public static WorkOrderInspectionEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static String getCodeByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(WorkOrderInspectionEnum::getCode).orElse(CharSequenceUtil.EMPTY);
    }

    public static String getDetailByCode(String code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(WorkOrderInspectionEnum::getDetail).orElse(CharSequenceUtil.EMPTY);
    }

    /**
     *
     * @param bdOrDaRoleId Bd or DoctorAssistant 角色Id
     * @param paOrDoRoleId Patient Or Doctor 角色Id
     * @param taskStatus 待办状态(0-3)
     * @return
     */
    public static WorkOrderInspectionEnum getWorkOrderInspectionEnum(Long bdOrDaRoleId, Long paOrDoRoleId, Integer taskStatus) {
        try {
            // 判空处理，避免空值导致异常
            if (bdOrDaRoleId == null || paOrDoRoleId == null || taskStatus == null) {
                throw new IllegalArgumentException("参数不能为空！");
            }
            // 使用辅助方法判断角色
            RoleType roleType = determineRoleType(bdOrDaRoleId, paOrDoRoleId);
            switch (taskStatus) {
                case 0:
                    return getConfirmationAwareness(roleType);
                case 1:
                    return getUpdateDates(roleType);
                case 2:
                    return getUnableContact(roleType);
                case 3:
                    return getConfirmRevisited(roleType);
                default:
                    throw new NoSuchElementException("没有找到符合条件的枚举！");
            }
        } catch (Exception e) {
            log.error("转换行为error, e:{}", e);
        }
        return null;
    }

    private static RoleType determineRoleType(Long bdOrDaRoleId, Long paOrDoRoleId) {
        // 判断角色类型
        boolean isPatient = paOrDoRoleId == 1L;
        boolean isDoctor = paOrDoRoleId == 2L;
        boolean isBD = bdOrDaRoleId == 3L;
        boolean isDA = bdOrDaRoleId == 4L;

        if (isBD) {
            return isDoctor ? RoleType.BD_DOCTOR : RoleType.BD_PATIENT;
        } else if (isDA) {
            return isDoctor ? RoleType.DA_DOCTOR : RoleType.DA_PATIENT;
        }
        throw new IllegalArgumentException("无法识别的角色类型");
    }

    private static WorkOrderInspectionEnum getConfirmationAwareness(RoleType roleType) {
        switch (roleType) {
            case BD_DOCTOR: return BD_TO_DOCTOR_CONFIRM_AWARENESS;
            case BD_PATIENT: return BD_TO_PATIENT_CONFIRM_AWARENESS;
            case DA_DOCTOR: return DA_TO_DOCTOR_CONFIRM_AWARENESS;
            case DA_PATIENT: return DA_TO_PATIENT_CONFIRM_AWARENESS;
            default: throw new NoSuchElementException("没有找到对应的确认已知晓的枚举！");
        }
    }

    private static WorkOrderInspectionEnum getUpdateDates(RoleType roleType) {
        switch (roleType) {
            case BD_DOCTOR: return BD_TO_DOCTOR_UPDATE_DATES;
            case BD_PATIENT: return BD_TO_PATIENT_UPDATE_DATES;
            case DA_DOCTOR: return DA_TO_DOCTOR_UPDATE_DATES;
            case DA_PATIENT: return DA_TO_PATIENT_UPDATE_DATES;
            default: throw new NoSuchElementException("没有找到对应的修改复诊日期的枚举！");
        }
    }

    private static WorkOrderInspectionEnum getUnableContact(RoleType roleType) {
        switch (roleType) {
            case BD_DOCTOR: return BD_TO_DOCTOR_UNABLE_CONTACT;
            case BD_PATIENT: return BD_TO_PATIENT_UNABLE_CONTACT;
            case DA_DOCTOR: return DA_TO_DOCTOR_UNABLE_CONTACT;
            case DA_PATIENT: return DA_TO_PATIENT_UNABLE_CONTACT;
            default: throw new NoSuchElementException("没有找到对应的无法联系的枚举！");
        }
    }

    private static WorkOrderInspectionEnum getConfirmRevisited(RoleType roleType) {
        switch (roleType) {
            case BD_PATIENT: return BD_TO_PATIENT_CONFIRM_REVISITED;
            case DA_PATIENT: return DA_TO_PATIENT_CONFIRM_REVISITED;
            default: throw new NoSuchElementException("没有找到对应的确认已复诊的枚举！");
        }
    }

    private enum RoleType {
        BD_DOCTOR,
        BD_PATIENT,
        DA_DOCTOR,
        DA_PATIENT
    }
}

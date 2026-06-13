package com.naiterui.ehp.bs.recommend.bean;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 线下处方表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class DrMedicationRecomOffline extends NewBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     *  就诊人id
     */
    private Long patientProfileId;

    /**
     * 购药时间
     */
    private Date purchaseTime;

    /**
     * 用药周期
     */
    private Integer medicineCycle;


    /**
     * 上传人id
     */
    private Long businessId;


    /**
     * 用户角色类型 1-患者 2-医生 3-销售 4-医生助手
     */
    private Integer uploadType;


    /**
     * 线下病历id
     */
    private String offlineCaseId;

    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     *
     * 患者上传全部为 1
     * 医生上传（上传、线下观察） doctor 固定为 1，patient、assistant、DoctorAssistant可自定义
     * 销售上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 销售建档 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 固定为 0
     * 医助上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 辅助账号上传 doctor固定为 1，DoctorAssistant为1，assistant、patient、可自定义
     */
    private Integer doctorPermission;
    private Integer patientPermission;
    private Integer assistPermission;
    private Integer doctorAssistantPermission;
    private Integer doctorHelperPermission;

    /**
     * 线下处方权限检查
     */
    public void checkAuthority(Integer role) {
        //权限字段非空，且为 0 时 无权查看
        if (AccountTypeEnum.isPatient(role)) {
            AssertUtils.isTrue(Objects.nonNull(patientPermission) && YesNoEnum.YES.getValue().equals(patientPermission),
                    BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
        } else if (AccountTypeEnum.isDoctor(role)) {
            AssertUtils.isTrue(Objects.nonNull(doctorPermission) && YesNoEnum.YES.getValue().equals(doctorPermission),
                    BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
        } else if (AccountTypeEnum.isAssistant(role)) {
            AssertUtils.isTrue(Objects.nonNull(assistPermission) && YesNoEnum.YES.getValue().equals(assistPermission),
                    BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
        } else if (AccountTypeEnum.isDoctorAssistant(role)) {
            AssertUtils.isTrue(Objects.nonNull(doctorAssistantPermission) && YesNoEnum.YES.getValue().equals(doctorAssistantPermission),
                    BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
        } else if (AccountTypeEnum.isCms(role)){
            return;
        } else if (AccountTypeEnum.isDoctorHelper(role)) {
            AssertUtils.isTrue(Objects.nonNull(doctorHelperPermission) && YesNoEnum.YES.getValue().equals(doctorHelperPermission),
                    BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getValue());
        } else {
            throw new BusinessException(BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SEE.getCode());
        }
    }
}

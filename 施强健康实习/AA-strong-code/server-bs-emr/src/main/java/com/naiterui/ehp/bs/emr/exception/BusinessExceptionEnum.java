package com.naiterui.ehp.bs.emr.exception;

/**
 * 业务异常
 */
public enum BusinessExceptionEnum {

    NOT_CHINESE_DOCTOR(13050414, "不是中医"),

    CASE_PARAM_UC_PATIENT_NOT_EXIT(13050500, "患者用户中心 id 不能为空!"),
    CASE_PARAM_UC_DOCTOR_NOT_EXIT(13050501, "医生用户中心 id 不能为空!"),
    CASE_PARAM_DOCTOR_NOT_EXIT(13050502, "医生 id 不能为空!"),
    CASE_PARAM_PATIENT_NOT_EXIT(13050503, "患者 id 不能为空!"),
    CASE_PARAM_GROUP_ID_NOT_EXIT(13050504, "群组 id 不能为空!"),
    CASE_PARAM_PERMISSION_PATIENT_NOT_EXIT(13050505, "未设置患者权限!"),
    CASE_PARAM_PERMISSION_DOCTOR_ASSISTANT_NOT_EXIT(13050506, "未设置医助权限!"),
    CASE_PARAM_OFFLINE_PARAM_MISS(13050507, "线下病历医患信息缺失!"),
    CASE_PARAM_OFFLINE_PARAM_DEPARTMENT_MISS(13050508, "线下病历医生科室信息缺失!"),
    CASE_PARAM_OFFLINE_PARAM_DIAGNOSIS_MISS(13050509, "线下病历诊断信息缺失!"),
    CASE_PARAM_OFFLINE_PRESCRIPTION_MISS(13050510, "线下病历观察，未填写处方信息!"),
    CASE_PARAM_OFFLINE_PRESCRIPTION_ACTIVITY_MISS(13050511, "线下病历观察，未选择活动!"),
    CASE_PARAM_OFFLINE_PRESCRIPTION_BEGIN_MISS(13050512, "线下病历观察，开始时间未填写!"),
    CASE_PARAM_OFFLINE_PRESCRIPTION_CYCLE_MISS(13050513, "线下病历观察，用药周期未填写!"),
    CASE_PARAM_OFFLINE_PRESCRIPTION_END_MISS(130505014, "线下病历观察，结束时间未填写!"),
    CASE_PARAM_OFFLINE_PERMISSION_SAVE(130505015, "无权限上传此类型线上病历!"),
    CASE_PARAM_OFFLINE_PERMISSION_UPDATE(130505016, "已添加随访计划，无法编辑病历!"),
    CASE_PARAM_OFFLINE_PERMISSION_SEE(130505017, "暂无查看权限!"),
    CASE_PARAM_OFFLINE_DESCRIPTION_NOT_EXIT(130505018, "未填写病情描述!"),
    CASE_PARAM_OFFLINE_OPERATE_TYPE_NOT_EXIT(130505019, "未选择操作类型!"),
    CASE_PARAM_OFFLINE_IMG_FORMAT_ERROR(130505020, "请上传图片相对路径!"),
    CASE_PARAM_OFFLINE_UPLOADER_NOT_EXIT(130505021, "上传人姓名缺失"),
    CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT(130505022, "药品信息缺失"),
    CASE_PARAM_OFFLINE_MEDICATION_LIMIT(130505023, "最多添加十个诊断!"),
    CASE_PARAM_OFFLINE_DIAGNOSIS_LIMIT(130505024, "最多添加十个药品!"),
    CASE_PARAM_CASE_DETAIL_EMPTY(130505025, "获取病历详情为空!"),
    CASE_PARAM_CASE_PAGE_EMPTY(130505026, "分页参数不能为空!"),
    CASE_REPEATED_SUBMIT(130505027, "正在处理中，请勿频繁提交"),
    CASE_PARAM_OFFLINE_ACTIVITY_OVER(130505028, "该活动已结束，请重新选择活动名称"),
    CASE_PARAM_OFFLINE_INQUIRY_TIME(130505029, "就诊时间不能为空！"),
    CASE_PARAM_OFFLINE_PERMISSION_UPDATE_FAIL(130505030, "无权限编辑病历!"),
    CASE_PARAM_PRE_CASE_DETAIL_EMPTY(130505031, "获取预病历详情为空!"),
    ;

    private int code;
    private String value;

    BusinessExceptionEnum(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}

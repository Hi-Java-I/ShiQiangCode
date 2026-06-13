package com.naiterui.ehp.bs.doctor.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 字段映射关系（CMS）
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/21
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum MappingRelationForCmsEnum {

    //图片
    HEAD_URL("headUrl", "医师头像"),
    EM_CARD_URL("emCardUrl", "医师工作证"),
    MEDICAL_URL("medicalUrl", "医师执业证书"),
    WORK_CONTRACTS_URLS("workContractsUrls", "聘任合同"),
    ID_CARD_URLS("idCardUrls", "医师身份证文件"),
    CERT_URLS("certUrls", "医师资格证文件"),
    TITLE_CERTIFICATE_URLS("titleCertificateUrls", "医师职称证书"),
    EM_CARD_URLS("emCardUrls", "医师工作证"),

    //字段
    PHONE("phone", "手机号"),
    NAME("name", "姓名"),
    DEPARTMENT_NAME("departmentName", "科室"),
    HOSPITAL_NAME("hospitalName", "执业机构"),
    EXPERTISE("expertise", "擅长"),
    INTRODUCTION("introduction", "个人简介"),
    MEDICAL_LICENSE_NUMBER("medicalLicenseNumber", "执业证书编码"),
    ID_CARD_NUM("idCardNum", "身份证号"),
    NATION_NAME("nationName", "民族"),
    CITY_NAME("cityName", "家庭地址"),
    ZIP_CODE("zipCode", "家庭地址邮编"),
    TITLE_NAME("titleName", "职称"),
    HEALTH("health", "健康状况"),
    EDUCATION_STR("educationStr", "学历"),
    APPRAISAL("appraisal", "业务水平考核机构或组织名称、考核培训时间及结果"),
    PUNISH("punish", "处罚或处分"),
    OTHER("other", "其他说明"),
    HOSPITAL_CODE("hospitalCode", "第一执业机构编码"),
    PRAC_NUM("pracNum", "执业证号"),
    PRAC_ISSUE("pracIssue", "执业证取得日期"),
    CER_TNUM("certNum", "资格证号"),
    CERT_ISSUE("certIssue", "资格证取得日期"),
    PRAC_LEVEL("pracLevel", "医师执业级别"),
    PRAC_SCOPE_APPROVAL("pracScopeApproval", "医师执业范围"),
    PRAC_START_DATE("pracStartDate", "执业有效期开始日期"),
    PRAC_END_DATE("pracEndDate", "执业有效期结束日期"),
    APPLY_DATE("applyDate", "申请拟执业医疗机构意见时间"),
    AGENCY_NAME("agencyName", "申请拟执业医疗机构名称"),
    AUDIT_OPINION("auditOpinion", "申请拟执业医疗机构意见"),
    DOCTOR_TYPE("doctorTypeStr", "医生类型"),

    ;

    private String code;

    private String value;

    public static String getValueByCode(String code) {
        return Arrays.stream(MappingRelationForCmsEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(MappingRelationForCmsEnum::getValue).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<String> getCodes() {
        return Arrays.stream(MappingRelationForCmsEnum.values()).map(MappingRelationForCmsEnum::getCode).collect(Collectors.toList());
    }

}

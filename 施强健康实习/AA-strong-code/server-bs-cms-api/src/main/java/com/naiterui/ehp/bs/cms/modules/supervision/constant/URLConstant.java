package com.naiterui.ehp.bs.cms.modules.supervision.constant;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description: url常量类
 */
public class URLConstant {
    //调用互联网医院监管平台对机构诊疗业务进行备案申请
    public static String openOrganBusiness="openOrganBusiness";
    //调用互联网医院监管平台对医师开展的诊疗业务进行备案申请
    public static String openDoctorBusiness="openDoctorBusiness";
    //调用互联网医院监管平台对机构诊疗科目进行备案申请
    public static String openOrganSubject="openOrganSubject";
    //调用互联网医院监管平台对药师开展的诊疗业务进行备案申请
    public static String openPharmacistBusiness ="openPharmacistBusiness";
    //机构数据首次上传后，后续存在机构信息修改操作
    public static String uploadUnitIndicators ="uploadUnitIndicators";
    //诊疗科室数据首次上传后，后续存在科室信息增加、修改操作
    public static String uploadDeptIndicators="uploadDeptIndicators";
    //机构数据首次上传后，后续存在医疗人员信息增加、修改操作后
    public static String uploadDoctorIndicators ="uploadDoctorIndicators";
    //互联网医院用户协议推送接口
    public static String pushUserAgreement ="pushUserAgreement";
    //互联网医院药品目录推送接口
    public static String uploadDrugCatalogue="uploadDrugCatalogue";
    //向互联网医院监管平台推送医院在线处方配送药企（店）信息
    public static String uploadDistributionEnterprises ="uploadDistributionEnterprises";
    //各互联网医院，在每天晚上固定时间点，向平台推送前一天已经结束的的咨询数据
    public static String uploadConsultIndicators ="uploadConsultIndicators";
    //向互联网医院监管平台推送在线复诊详细信息
    public static String uploadReferralIndicators="uploadReferralIndicators";
//    public static String ="";
//    public static String ="";
//    public static String ="";
//    public static String ="";
//    public static String ="";
}
package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/10/10 19:59
 */
@Getter
@AllArgsConstructor
public enum SmsTemplateEnum {

    PATIENT_ONE("adfa114a04b5423cb35dd8a42f3a4e8b", "【施强健康】您好！我是您的医生助手，您在平台上有重要信息需确认，请尽快登陆“施强健康”小程序或点击链接https://wx.drstrong.cn/link.html  处理，如已确认请忽略。我们会提供全病程管理服务，为您的身体健康保驾护航。", "PatientOne", null),
    DOCTOR_ONE("caa8bbdf486a4692b438a817e12760d6", "【施强健康】您好！我是您的线上助手，平台上有重要信息需要您处理，您可以登录“施强健康”医生版APP，也可点击链接https://ad.drstrong.cn/huihui/doctor  处理，如已处理请忽略。医生助手会积极为您和您的患者做好全病程服务。", "DoctorOne", null),
    PATIENT_TWO("1ee1fd988208428a92d90d4efe10eaef", "【施强健康】您好！我是${1}的医生助手，您在平台上有重要信息需确认，请尽快登陆“施强健康”小程序或点击链接https://wx.drstrong.cn/link.html  处理，如已确认请忽略。我们会提供全病程管理服务，为您的身体健康保驾护航。", "PatientTwo", null),
    PATIENT_THREE("1660e3ab1f7d46bfb4b0d2784a08080b", "【施强健康】您好！我是${1}的医生助手，您在平台上有重要信息需确认，请尽快登陆“施强健康”小程序或点击链接https://wx.drstrong.cn/link.html${2}  处理，如已确认请忽略。我们会提供全病程管理服务，为您的身体健康保驾护航。", "PatientThree", 10060),
    DOCTOR_TWO("419203262d6c4bf0bef1210f532ba6a8", "【施强健康】您好！我是您的线上助手，平台上有重要信息需要您处理，您可以登录“施强健康”医生版APP，也可点击链接https://ad.drstrong.cn/huihui/doctor${1}  处理，如已处理请忽略。医生助手会积极为您和您的患者做好全病程服务。", "DoctorTwo", 10061),
    PATIENT_FOUR("13c0d3e025c74ce6bfccc34fe029ee18", "【施强健康】您好！我是${1}医生的医生助手，物流显示您的药品已签收，请尽快遵医嘱按时按量用药。如需了解药品的使用方法、注意事项或有其他疑问，可以登陆“施强健康”小程序或点击链接https://wx.drstrong.cn/link.html${2} ，如已知晓请忽略", "PatientFour", 10063),
    PATIENT_FIVE("8287e43ff4ed4040a1df729b00805c77", "【施强健康】您好！我是${1}医生的助手。请您点击https://wx.drstrong.cn/link.html#/?p=5&s=${2}&r=${3}，以便医生更好地了解您的情况。感谢您的配合！", "PatientFive", 10068),

    PATIENT_SIX("7d17f5e1a4bd42a787a46a901ae398d9", "【施强健康】您好！我是${1}医院${2}医生的线上助手，请确认下次复诊日期，如已确认请忽略。点击：https://wx.drstrong.cn/link.html${3}", "PatientSix", 10081),

    AI_FOLLOWUP_DATE_UN_CONFIRM("d42c33762c634ff4a440f4021a77a53e","【施强健康】您好！我是${1}医院${2}医生的线上助手，请确认下次复诊日期，如已确认请忽略。点击：https://wx.drstrong.cn${3}","AiFollowupDateUnConfirm",10077),
    AI_FOLLOWUP_REMIND("5c32a55c3407491e8a417499ce33531a","【施强健康】您好！我是${1}医院${2}医生的线上助手。根据治疗需要，您${3}应该复诊了，请进行预问诊，点击：https://wx.drstrong.cn${4}","AiFollowupRemind",10078),
    AI_FOLLOWUP_TASK("50f292697e2e4fe7994ebd0d90ec4f34","【施强健康】您好！我是${1}医院${2}医生的线上助手。${3}是您的复诊日，如已复诊，请上传病历并填写下次复诊日期，以便更好的为您提供全病程服务；如未复诊，请进行线上预问诊。具体操作请点击：https://wx.drstrong.cn${4}","AiFollowupTask",10079),
    AI_PRESCRIPTION("ace60122003a46a08916da103c6e2176","【施强健康】您好，我是${1}医院${2}医生的助手，医生为您开具了处方，为了避免耽误您的用药，可点击链接https://wx.drstrong.cn${3}，及时购买，有什么疑问随时可以线上和我们留言~","AiPrescription",10074),
    AI_SUPPLEMENT("323068d8b51548f38d66d808ec1c2898","【施强健康】您好！我是${1}医院${2}医生的线上助手，将为您提供全病程管理服务，请上传病历并填写下次复诊日期，点击：https://wx.drstrong.cn${3}","AiSupplement",10076),



    ;

    private final String templateId;
    private final String templateContent;
    private final String eventId;
    /**
     * 对应sms服务sms_template表的template_id字段
     */
    private final Integer smsTemplateId;

    public static SmsTemplateEnum getSmsTemplateByTemplateId(String templateId) {
        return Arrays.stream(SmsTemplateEnum.values())
                .filter(smsTemplateEnum -> Objects.equals(smsTemplateEnum.getTemplateId(), templateId))
                .findFirst().orElse(null);
    }

}

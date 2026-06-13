package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import cn.strong.letao.work.order.model.response.BusinessTypeResponse;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 工单业务类型
 *
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("工单业务类型")
public enum WorkOrderBusinessType implements BaseCode<Integer, String> {
    /**
     * 施强健康工单
     */
    HUIHUI_PRIVATE_CHAT(1, "私聊工单", "huihuiPrivateChat"),
    BUILD_RECORD(2, "建档工单", "buildRecord"),
    FOLLOW_UP_CONFIRM(3, "随访确认工单", "followUpConfirm"),
    FOLLOWING(4, "疗效跟踪工单", "following"),
    TO_BE_PAY(5, "待支付工单", "toBePay"),
    REMINDER(6, "复诊提醒工单", "reminder"),
    ORDER_REGISTER(7, "预约待确认工单", "orderRegister"),
    WAIT_RECEIVE(8, "待接诊工单", "waitReceive"),
    REFUND(9, "退款工单", "refund"),
    GUIDE_CONSULT(10, "导诊咨询工单", "guideConsult"),
    FOLLOWING_PUSH(11, "疗效跟踪(待推送)工单", "followingPush"),
    FOLLOWING_FOLLOW(12, "疗效跟踪(待跟进)工单", "followingFollow"),
    RENEWAL_APPLICATION(13, "续方工单", "renewalApplication"),
    SIGN_FOR(14, "签收工单", "signFor"),
    OPEN_RESERVATION(15, "录入门诊时间", "openReservation"),
    TOMORROW_CLINIC(16, "明日就诊", "tomorrowClinic"),
    RESERVE_MEDICAL_RECORD(17, "诊后上传病历", "reserveMedicalRecord"),
    RESERVE_NOT_COMPLETED(18, "预约未就诊", "reserveNotCompleted"),
    EFFECTIVENESS(19, "疗效判定", "effectiveness"),
    PENDING_WHOLE_PATIENT_SERVICE(21, "待加入全病程服务", "pendingWholePatientService"),
    FOLLOWUP_TRACK(22, "复诊跟踪", "followupTrack"),
    TO_ADD_FOLLOWUP_DATE(23, "待添加复诊日期", "toAddFollowupDate"),
    FOLLOWUP_DATE_DISAGREE(24, "复诊日期-不同意", "followupDateDisagree"),
    FOLLOWUP_DATE_UN_CONFIRM(25, "复诊日期-未确认", "followupDateUnConfirm"),
    SUPPLEMENT_MEDICAL_RECORD(26, "填写诊断及复诊日期", "supplementMedicalRecord"),
    EFFECTIVE_SCAN_CODE(27, "复诊核销", "effectiveScanCode"),
    DOCTOR_PRIVATE_CHAT(28, "医生私聊", "doctorPrivateChat"),
    BD_ASSISTANT(29, "发起健管工单", "bdAssistant"),
    EFFECTIVENESS_EVAL(30, "疗效判定（新）", "effectivenessEval"),
    PRESCRIPTION_RECOM_DENIED(31, "推荐处方审核未通过", "prescriptionRecomDenied"),
    EFFECTIVENESS_TRACK(32, "疗效跟踪", "effectivenessTrack"),
    FOLLOWUP_REMINDER(33, "复诊提醒", "followupReminder"),
    DOCTOR_REGISTER(34, "医生注册成功", "doctorRegister"),

    //改工单仅仅定义了类型 没有任何实现 后续迭代实现
    MULTI_POINT_CAREER_FILING(35, "多点职业备案提醒", "multiPointCareerFiling"),

    AGREEMENT_APPROVAL(36, "协定方待审核", "agreementApproval"),
    AGREEMENT_DOCTOR_FAIL(37, "协定方医生审核不通过", "agreementDoctorFail"),
    FOLLOWING_FEEDBACK(38, "疗效反馈", "followingFeedback"),

    REQUIREMENT_TRACKING(39, "需求跟踪", "requirementTracking"),
    HOSPITAL_FOLLOW_UP(40, "随访任务", "hospitalFollowUp"),
    PRESCRIPTION_WAIT_PURCHASE_NUM(41, "处方待购数提醒", "prescriptionWaitPurchaseNum"),

    PHONE_CONSULT(42, "电话咨询待接诊", "phoneConsult"),

    /**
     * 乐桃工作台工单
     */
    CUSTOM(20, "自定义工单", "custom"),
    ;

    private final Integer code;
    private final String name;
    private final String businessCode;

    /**
     * 乐桃工作台工单类型
     * @return 工单类型list
     */
    public static List<BusinessTypeResponse> getWorkbenchTypeList(){
        List<Integer> selectBusinessTypeList = Lists.newArrayList(
                HUIHUI_PRIVATE_CHAT.getCode(), BUILD_RECORD.getCode(), TO_BE_PAY.getCode(), RENEWAL_APPLICATION.getCode(),CUSTOM.getCode());
        return getByTypeList(selectBusinessTypeList);
    }

    /**
     * 查询施强健康工单类型--提供施强健康使用
     * @return 施强健康工单类型list
     */
    public static List<BusinessTypeResponse> getHealthTypeList(){
        List<Integer> selectBusinessTypeList = Lists.newArrayList();
        selectBusinessTypeList.add(HUIHUI_PRIVATE_CHAT.getCode());
        selectBusinessTypeList.add(BUILD_RECORD.getCode());
        selectBusinessTypeList.add(FOLLOW_UP_CONFIRM.getCode());
        selectBusinessTypeList.add(FOLLOWING.getCode());
        selectBusinessTypeList.add(TO_BE_PAY.getCode());
        selectBusinessTypeList.add(REMINDER.getCode());
        selectBusinessTypeList.add(ORDER_REGISTER.getCode());
        selectBusinessTypeList.add(WAIT_RECEIVE.getCode());
        selectBusinessTypeList.add(REFUND.getCode());
        selectBusinessTypeList.add(GUIDE_CONSULT.getCode());

        return getByTypeList(selectBusinessTypeList);
    }

    /**
     * 根据code列表获取工单类型枚举列表
     * @param selectBusinessTypeList 类型codeList
     * @return 工单枚举列表
     */
    public static List<BusinessTypeResponse> getByTypeList(List<Integer> selectBusinessTypeList){
        Map<Integer, String> businessTypeMap = BaseCode.toMap(WorkOrderBusinessType.class);
        List<BusinessTypeResponse> resultList = Lists.newArrayList();
        businessTypeMap.forEach((key, value) ->  {
            if (selectBusinessTypeList.contains(key)) {
                BusinessTypeResponse businessTypeResponse = new BusinessTypeResponse();
                businessTypeResponse.setBusinessType(key);
                businessTypeResponse.setBusinessTypeName(value);
                resultList.add(businessTypeResponse);
            }
        });
        resultList.sort(Comparator.comparing(BusinessTypeResponse::getBusinessType));
        return resultList;
    }

}

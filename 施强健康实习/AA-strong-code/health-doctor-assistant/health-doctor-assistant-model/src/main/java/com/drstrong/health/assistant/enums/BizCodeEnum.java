package com.drstrong.health.assistant.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.Getter;

/**
 * 业务异常枚举类
 */
public enum BizCodeEnum implements IBaseResult {

    /**
     * 测试业务异常枚举值,枚举值前三位标识微服务，后三位标识接口
     */
    ORDER_STATUS_CAN_NOT_BLANK("000001", "工单状态不能为空"),
    GROUP_ID_TYPE_ERROR("000002", "群聊类型错误"),
    DA_WORK_ORDER_NOT_EXIST("000003", "工单不存在"),
    DA_WORK_ORDER_WRONG_STATUS("000004", "工单状态异常"),
    WORK_ORDER_ID_CAN_NOT_BLANK("000005", "工单状态不能为空"),
    SEARCH_TYPE_ERROR("000006", "搜索类型参数错误"),
    WORK_ORDER_PARAM_ERROR("000007", "请输入正确的工单ID"),
    REQUEST_CAN_NOT_BLANK("000008", "参数不能为空"),
    LOGIN_INVALID("100001", "获取用户信息失败"),
    DA_NOT_EXIST("100002", "未查询到用户信息"),
    PATIENT_NOT_EXIST("100003", "获取患者信息失败"),
    DA_NOT_IN_DUTY("100004", "该健管不在坐班中"),
    PERMISSIONS_DENIED("200001", "权限不足, 被分配的医助才能处理相应工单"),
    CASE_PATIENT_PERMISSIONS_DENIED("300001", "该病历患者不可见"),
    EVENT_TYPE_CAN_NOT_BLANK("400001", "eventType 不能为空"),
    DOCTOR_IS_NOT_BD("400002", "该医生未绑定BD，无法推送工单。"),
    ;

    @Getter
    private String message;

    @Getter
    private String code;

    private BizCodeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

}

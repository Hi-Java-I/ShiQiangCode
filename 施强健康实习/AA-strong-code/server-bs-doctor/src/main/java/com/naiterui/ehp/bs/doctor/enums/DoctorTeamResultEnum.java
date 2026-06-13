package com.naiterui.ehp.bs.doctor.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zkp
 * @Date 2023/3/16 15:23
 **/

@Getter
@AllArgsConstructor
public enum DoctorTeamResultEnum implements IBaseResult {

    SET_MANAGER_OVERRIDE("50000", "已存在管理员，设为新管理员时取消原管理员"),
    NO_PERMISSION("50001", "您已被取消管理员，无法操作"),
    MEMBER_NOT_EXIST("50002", "该团员不在团队内，无法操作"),
    YOU_NOT_EXIST("50003", "您已不在团队中，无法操作"),
    TEAM_NOT_EXIST("50004", "团队已解散，无法操作"),
    APPLY_EXPIRE("50005", "团队申请已处理，无需操作"),
    APPLY_PROCESSED("50006", "团队申请已处理，无需操作"),
    APPLY_JOIN_OTHER_TEAM("50007", "申请人已加入其他团队，无法操作"),
    NOTICE_NOT_EXIST("50008", "入团申请已失效，无法操作"),
    NO_RECORD("50009", "未认证备案通过无法使用该功能"),
    YOU_NOT_IN_TEAM("50010", "您已被移除团队"),
    OVER_LIMIT("50021", "管理员设置已达上限，请先取消原管理员再重新设置。"),

    IM_ADD_GROUP_ERROR("50100", "添加群聊失败"),
    IM_REMOVE_MEMBER_ERROR("50101", "IM移除群聊失败"),
    IM_APPLY_ERROR("50102", "IM申请入群失败"),
    QR_ENABLED("50103", "无效的二维码"),
    ;
    private final String code;
    private final String message;
}

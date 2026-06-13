package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 复诊预约单埋点场景枚举
 *
 * @author xushaohua
 * @date 2024-12-11
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum ReserveEntryEnum {

    /**
     * 创建：
     * 1 - 开方（三方群聊）
     * 2 - 推送补充诊疗记录卡片（私聊）
     * 3 - 患者档案补充诊疗记录：BD/健管/患者推送私聊，医生推送三方群聊
     * 4 - 复诊预约:BD /健管/患者（医助推送的链接、医生档案），推送私聊
     * 修改：
     * 11- 修改预约单-复诊提醒工单
     * 12- 修改预约单-补充诊疗记录
     * 13- 修改预约单-复诊预约
     * 14- 修改预约单-复诊跟踪工单
     * 15- 修改预约单-复诊未确认工单
     * 16- 修改预约单-主动自行修改
     * 17- 修改预约单-待确认待修改待就诊的预约单修改
     */
    RESERVE_ENTRY_ADD_PRESCRIPTION(1, "add", "新建预约单-医生开方"),
    RESERVE_ENTRY_ADD_SUPPLEMENT_CARD(2, "add", "新建预约单-补充诊疗记录（卡片入口）"),
    RESERVE_ENTRY_ADD_SUPPLEMENT(3, "add", "新建预约单-补充诊疗记录（患者档案）"),
    RESERVE_ENTRY_ADD_APPOINTMENT(4, "add", "新建预约单-复诊预约"),
    RESERVE_ENTRY_UPDATE_REMIND(11, "update", "修改预约单-复诊提醒工单"),
    RESERVE_ENTRY_UPDATE_SUPPLEMENT(12, "update", "修改预约单-补充诊疗记录"),
    RESERVE_ENTRY_UPDATE_APPOINTMENT(13, "update", "修改预约单-复诊预约"),
    RESERVE_ENTRY_UPDATE_TRACE(14, "update", "修改预约单-复诊跟踪工单"),
    RESERVE_ENTRY_UPDATE_UNCONFIRM(15, "update", "修改预约单-复诊未确认工单"),
    RESERVE_ENTRY_UPDATE_SELF(16, "update", "修改预约单-主动自行修改"),
    RESERVE_ENTRY_UPDATE_TO_CONFIRM(17, "update", "修改预约单-待确认待修改待就诊的预约单修改"),
    RESERVE_ENTRY_UPDATE_PRESCRIPTION(18, "update", "修改预约单-开方"),
    RESERVE_ENTRY_UPDATE_AI_DATE(19, "update", "修改预约单-复诊日期（AI场景）"),
    ;

    private int value;
    private String action;
    private String name;

    /**
     * 根据value获取name
     * @param value
     * @return
     */
    public static String getNameByValue(Integer value) {
        return Arrays.stream(ReserveEntryEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst().map(ReserveEntryEnum::getName).orElse(null);
    }

    /**
     * 根据value获取枚举值
     * @param value
     * @return
     */
    public static ReserveEntryEnum getByValue(Integer value) {
        return Arrays.stream(ReserveEntryEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst().orElse(null);
    }

}

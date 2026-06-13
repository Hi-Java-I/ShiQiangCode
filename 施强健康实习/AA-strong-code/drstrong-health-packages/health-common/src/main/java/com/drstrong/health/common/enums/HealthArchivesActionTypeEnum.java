package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Author zws
 * 服务记录日志动作类型枚举
 **/
@Getter
@AllArgsConstructor
public enum HealthArchivesActionTypeEnum {

    /**
     * 编辑
     */
    COMPILE(1, "编辑"),
    /**
     * 开始
     */
    BEGIN(2, "开始"),
    /**
     * 添加
     */
    ADD(3, "添加"),
    /**
     * 上传
     */
    UPLOAD(4, "上传"),
    /**
     * 开具
     */
    ISSUE(5, "开具"),
    /**
     * 推送
     */
    PUSH(6, "推送"),
    /**
     * 提交
     */
    SUBMIT(7, "提交"),
    /**
     * 创建预约
     */
    CREATE_APPOINTMENT(8, "创建预约"),
    /**
     * 确定预约
     */
    CONFIRM_APPOINTMENT(9, "确定预约"),
    /**
     * 取消预约
     */
    CANCEL_APPOINTMENT(10, "取消预约"),
    /**
     * 修改预约
     */
    MODIFY_APPOINTMENT(11, "修改预约"),
    /**
     * 确定就诊
     */
    CONFIRM_TREAT(12, "确定就诊"),
    /**
     * 未就诊
     */
    NOT_TREAT(13, "未就诊"),
    /**
     * 接通
     */
    CONNECT(14, "接通"),
    /**
     * 录入
     */
    ENTERING(15, "录入"),
    /**
     * 待处理
     */
    TO_DEAL(16, "待处理"),
    /**
     * 处理中
     */
    IN_DEAL(17, "处理中"),
    /**
     * 已完成
     */
    FINISH(18, "已完成"),
    /**
     * 已失效
     */
    LOST_EFFECTIVENESS(19, "已失效"),
    /**
     * 已过期
     */
    EXPIRE(20, "已过期"),
    /**
     * 完善
     */
    PERFECT(21, "完善"),

    /**
     * 删除
     */
    REMOVE(22, "删除");

    private final Integer actionType;
    private final String des;

    public static HealthArchivesActionTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getActionType(), value)).findFirst().orElse(null);
    }

    public static HealthArchivesActionTypeEnum getByDes(String des) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getDes(), des)).findFirst().orElse(null);
    }

    /**
     * 获取状态
     */
    public static List<HealthArchivesActionTypeEnum> getStatusList() {
        HealthArchivesActionTypeEnum[] healthArchivesActionTypeEnumList = {
                TO_DEAL, IN_DEAL, FINISH, LOST_EFFECTIVENESS, EXPIRE};
        return Arrays.asList(healthArchivesActionTypeEnumList);
    }

    /**
     * 获取操作人类型
     */
    public static List<HealthArchivesActionTypeEnum> getOperateList() {
        HealthArchivesActionTypeEnum[] healthArchivesActionTypeEnumList = {BEGIN,
                CREATE_APPOINTMENT, CONFIRM_APPOINTMENT, CANCEL_APPOINTMENT, MODIFY_APPOINTMENT,
                CONFIRM_TREAT, NOT_TREAT
        };
        return Arrays.asList(healthArchivesActionTypeEnumList);
    }
}

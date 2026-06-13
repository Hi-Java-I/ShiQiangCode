package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

/**
 * @author wangjie
 * 2022/12/13 15:54
 */
@Api("复诊提醒失效类型")
@Getter
public enum ReminderInvalidTypeEnum implements BaseCode<Integer, String> {
    /**
     * 复诊提醒失效类型
     * 失效类型-1:患者在线问诊或预约挂号 2:新增用药计划 3.bd点击日程-去处理 4.bd私聊/群聊 5.虚拟电话
     */
    INQUIRY_OR_ORDER_REGISTER(1,"患者在线问诊或预约挂号"),
    MEDICATION_PLAN(2,"新增用药计划"),
    DEAL(3,"bd点击日程-去处理"),
    MESSAGE_COMMUNICATE(4,"bd私聊/群聊"),
    PHONE_COMMUNICATE(5,"虚拟电话"),
    ;

    private final Integer code;
    private final String name;
    ReminderInvalidTypeEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}

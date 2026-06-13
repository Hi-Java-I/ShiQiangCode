package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

/**
 * @author wangjie
 * 2022/12/13 16:52
 */
@Api("私聊回复人员类型")
@Getter
public enum PrivateReplyType implements BaseCode<Integer, String> {
    /**
     * 私聊回复人员类型
     */
    BD(1,"销售"),
    ASSISTANT(2,"医助"),
    PATIENT_ALL_MSG_REVOKE(3, "患者所有消息撤回");

    private final Integer code;
    private final String name;
    PrivateReplyType(int code, String name) {
        this.code=code;
        this.name=name;
    }
}

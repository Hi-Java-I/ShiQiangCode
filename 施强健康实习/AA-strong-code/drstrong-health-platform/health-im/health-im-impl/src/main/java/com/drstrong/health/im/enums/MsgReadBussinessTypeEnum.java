package com.drstrong.health.im.enums;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @author huangpeng
 * @description 消息已读触发的业务事件类型枚举类
 * @since 2024/7/4
 */
@Getter
@AllArgsConstructor
public enum MsgReadBussinessTypeEnum {

    SIGNFOR_WORKORDER_COMPLETE(1, "signfor_workorder_complete", "完成健管签收工单"),
    SIGNDOCTOR_WORKORDER_COMPLETE(2, "signDoctor_workorder_complete", "完成医生注册工单");
    private Integer businessType;

    private String businessValue;

    private String businessTypeDesc;

    public static MsgReadBussinessTypeEnum getByVaule(String businessValue) {
        if (StrUtil.isEmpty(businessValue)) {
            return null;
        }
        for (MsgReadBussinessTypeEnum value : MsgReadBussinessTypeEnum.values()) {
            if (Objects.equals(value.getBusinessValue(), businessValue)) {
                return value;
            }
        }
        return null;
    }
}

package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @Author: zsy
 * @Date: 2025/5/9 09:15
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum NoticeMessageEnum {

    NOTICE(1, "公告"),
    MESSAGE(2, "消息"),
    ;

    private Integer type;

    private String name;

}

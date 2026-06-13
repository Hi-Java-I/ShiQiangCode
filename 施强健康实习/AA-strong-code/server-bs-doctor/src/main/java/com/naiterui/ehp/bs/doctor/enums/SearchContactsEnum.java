package com.naiterui.ehp.bs.doctor.enums;

import com.baomidou.mybatisplus.extension.api.R;
import lombok.Getter;

/**
 * @ClassName: SearchContactsEnum
 * @Author:fant
 * @Description: 搜索患者通讯类枚举
 * @Date:Create in 16:52 2022/6/15
 * @version: 患者档案一期
 */
@Getter
public enum SearchContactsEnum {
    /**
     * 注册时间
     */
    REGISTER_TIME(1, "注册时间"),
    /**
     * 用药到期时间
     */
    EXPIRE_TIME(2, "用药到期时间"),
    /**
     * 未建档
     */
    NOT_ARCHIVE(3, "未建档"),

    /**
     * 会话时间
     */
    SESSION_TIME(4, "会话时间"),

    /**
     * 创建时间
     */
    CREATE_TIME(5, "创建时间"),

    /**
     * 参数顺序
     */
    REQUEST_ORDER(6, "参数顺序");

    private final int type;
    private final String value;

    SearchContactsEnum(int type, String value) {
        this.type = type;
        this.value = value;
    }

    public int type() {
        return this.type;
    }

    public String value() {
        return this.value;
    }

    public static SearchContactsEnum enumFromType(Integer type) {
        for (SearchContactsEnum ct : SearchContactsEnum.values()) {
            if (ct.type() == type) {
                return ct;
            }
        }
        return null;
    }
}

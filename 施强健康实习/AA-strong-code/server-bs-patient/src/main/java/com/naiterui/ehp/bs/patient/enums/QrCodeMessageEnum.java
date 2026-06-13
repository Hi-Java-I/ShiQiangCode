package com.naiterui.ehp.bs.patient.enums;

/**
 * <pre>
 *二维码消息类型枚举类
 * </pre>
 *

 * @date 2018/11/21 16:21
 * @since 1.0.0
 */
public enum QrCodeMessageEnum {

    TEXT(1, "文本"),
    PICTEXT (2, "图文"),
    MOBAN (3, "模板消息");

    private Integer value;
    private String name;

    QrCodeMessageEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

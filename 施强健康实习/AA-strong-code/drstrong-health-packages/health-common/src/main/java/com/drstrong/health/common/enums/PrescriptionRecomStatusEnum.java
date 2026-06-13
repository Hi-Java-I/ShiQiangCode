package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrescriptionRecomStatusEnum {

    TO_AUDIT(0, "待审核"),
    PASS(1, "通过"),
    REFUSE(2, "不通过");
    private Integer vale;
    private String desc;

    PrescriptionRecomStatusEnum(Integer vale, String desc) {
        this.vale = vale;
        this.desc = desc;
    }

    public Integer getVale() {
        return vale;
    }

    public void setVale(Integer vale) {
        this.vale = vale;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static PrescriptionRecomStatusEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getVale(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到处方来源类型对应的枚举！"));
    }

    public static String getDescByVale(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getVale(), value)).findFirst()
                .map(PrescriptionRecomStatusEnum::getDesc).orElse("未知");
    }

    public static PrescriptionRecomStatusEnum getByDesc(String desc) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getDesc(), desc)).findFirst().orElse(null);
    }


}

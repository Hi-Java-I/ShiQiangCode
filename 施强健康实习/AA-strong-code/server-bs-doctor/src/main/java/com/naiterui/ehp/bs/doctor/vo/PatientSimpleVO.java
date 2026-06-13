package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;

/**
 * 首页聊天列表，患者简略信息。
 * @author wangchuan
 * @Date 2017年8月8日
 * @since V2.9.0
 */
public class PatientSimpleVO {
    /** 患者id */
    private Long id;
    /** 备注名 */
    @ApiModelProperty(value = "患者备注名")
    private String remarkName;

    /** 患者姓名 */
    @ApiModelProperty(value = "患者姓名或昵称")
    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRemarkName() {
        return remarkName;
    }

    public void setRemarkName(String remarkName) {
        this.remarkName = remarkName;
    }
}

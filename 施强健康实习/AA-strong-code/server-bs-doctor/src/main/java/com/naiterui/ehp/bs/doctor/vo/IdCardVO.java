package com.naiterui.ehp.bs.doctor.vo;

import com.google.common.base.MoreObjects;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@ApiModel(value = "IdCardVO", description = "医生身份证信息 vo")
public class IdCardVO extends LicenceVO implements java.io.Serializable {

    private static final long serialVersionUID = -6270424004742086891L;

    /**
     * 身份证号
     */
    @ApiModelProperty(value = "身份证号")
    private String number;

    @ApiModelProperty(value = "图片地址有序集合")
    private List<String> urls;

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("number", number).toString();
    }
}

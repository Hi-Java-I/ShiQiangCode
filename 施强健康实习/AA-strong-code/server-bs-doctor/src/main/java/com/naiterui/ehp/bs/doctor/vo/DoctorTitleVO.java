package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;

@Builder
@ApiModel(value = "DoctorTitleVO", description = "医生职称")
public class DoctorTitleVO {

    @ApiModelProperty(value = "职称ID")
    private Integer titleId;

    @ApiModelProperty(value = "名称")
    private String titleName;

    public Integer getTitleId() {
        return titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }
}

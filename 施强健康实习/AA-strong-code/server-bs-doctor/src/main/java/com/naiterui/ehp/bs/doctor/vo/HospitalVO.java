package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "HospitalVO", description = "医院VO")
public class HospitalVO implements java.io.Serializable {

    private static final long serialVersionUID = 6759760183860799573L;

    @ApiModelProperty(value = "医院ID")
    private Integer id;

    @ApiModelProperty(value = "机构类别(1-医院,2-其他机构)")
    private Integer type;

    @ApiModelProperty(value = "医院名称")
    private String name;

    @ApiModelProperty(value = "城市ID")
    private Integer cityId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
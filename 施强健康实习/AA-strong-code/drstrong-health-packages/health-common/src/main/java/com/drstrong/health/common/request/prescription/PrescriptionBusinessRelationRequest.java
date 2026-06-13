package com.drstrong.health.common.request.prescription;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

@Data
public class PrescriptionBusinessRelationRequest {

    @ApiModelProperty("业务类型4:推荐处方")
    private Integer businessType;

    @ApiModelProperty("业务编码")
    private String businessCode;

    @ApiModelProperty("关联业务类型 1:协定方 4:推荐处方")
    private Integer relationBusinessType;

    @ApiModelProperty("关联业务编码 新增/更新必填")
    private String relationBusinessCode;

    @ApiModelProperty("关联数量 新增/更新必填")
    private Integer relationNum;

    @ApiModelProperty(value = "业务编码set")
    private Set<String> businessCodeSet;

    @ApiModelProperty(value = "关联业务编码set")
    private Set<String> relationBusinessCodeSet;

    @JsonIgnore
    @JSONField(serialize = false)
    public String getCombineMedicalInfo() {
        return String.format("%s-%s", relationBusinessCode, relationNum);
    }

}

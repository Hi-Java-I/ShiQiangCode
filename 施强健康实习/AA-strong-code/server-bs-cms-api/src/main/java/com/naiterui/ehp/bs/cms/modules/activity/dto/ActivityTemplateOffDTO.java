package com.naiterui.ehp.bs.cms.modules.activity.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ActivityTemplateOffDTO {

    @ApiModelProperty(value = "活动模板主键ID", required = true)
    private Long activityTemplateId;

}
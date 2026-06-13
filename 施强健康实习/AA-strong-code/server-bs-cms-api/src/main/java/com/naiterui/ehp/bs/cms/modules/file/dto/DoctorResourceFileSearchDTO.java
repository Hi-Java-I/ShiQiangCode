package com.naiterui.ehp.bs.cms.modules.file.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("医生资源文件搜索dto")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorResourceFileSearchDTO {

    @ApiModelProperty("当前页数")
    @NotNull(message = "当前页数不能为空")
    private Integer pageNo;

    @ApiModelProperty("分页大小")
    @NotNull(message = "分页大小不能为空")
    private Integer pageSize;

    @ApiModelProperty("上传人姓名")
    private String createdByName;

}

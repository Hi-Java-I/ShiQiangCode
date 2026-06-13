package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description ProjectInfoVO
 * @since 2025/3/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProjectInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("项目ID")
    private Long projectId;

    @ApiModelProperty("项目编码")
    private String projectCode;

    @ApiModelProperty("项目类型，0默认类型 1数字营销")
    private Integer projectType;

    @ApiModelProperty("是否有多个项目")
    private Boolean multipleProjectsFlag;

    @ApiModelProperty("项目开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startTime;

    @ApiModelProperty("项目结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endTime;
}

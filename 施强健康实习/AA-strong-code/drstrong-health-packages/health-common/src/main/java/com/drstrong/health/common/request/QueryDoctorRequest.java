package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
@Data
@EqualsAndHashCode(callSuper = true)
public class QueryDoctorRequest extends PageParamsVO {
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "科室id")
    private Long departmentId;

    @ApiModelProperty(value = "推荐类型1：系统推荐，2患者查找")
    private Integer recommendType;

    @ApiModelProperty(value = "医生id")
    private List<Long> ucDoctorIds;

    @ApiModelProperty(value = "医生团队id")
    private List<Long> doctorTeamIds;

    @ApiModelProperty(value = "推荐医生key")
    private String key;

    @ApiModelProperty("项目编码")
    private String projectCode;
}

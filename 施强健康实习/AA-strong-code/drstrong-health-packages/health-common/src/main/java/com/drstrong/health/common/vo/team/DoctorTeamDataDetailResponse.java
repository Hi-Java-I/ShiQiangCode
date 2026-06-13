package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel("团队数据明细出参 兼容")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamDataDetailResponse {

    @ApiModelProperty(value = "团队数据看板指标明细detail")
    private List<TeamDataIndicatorsDetailResponse> teamDataDetailList;

    @ApiModelProperty(value = "指标类型 参考枚举类：com.drstrong.health.common.enums.DataTypeEnum 新枚举：101-患者数 102-问诊数 103-处方数 104-问卷收集数 105-复诊预约数 106-服务患者数 107-案例分享数")
    private Integer dataType;

    @ApiModelProperty(value = "指标类型值")
    private String dataTypeValue;

    @ApiModelProperty("指标汇总值")
    private BigDecimal totalIndicatorsValue;

    @ApiModelProperty(value = "团队ID")
    private Long teamId;

    @ApiModelProperty(value = "团队ID")
    private Long teamleaderId;

    @ApiModelProperty(value = "团队名称")
    private String teamName;

    @ApiModelProperty(value = "团队类型：1-普通医生团队 2-新医生团队")
    private Integer teamType;

}

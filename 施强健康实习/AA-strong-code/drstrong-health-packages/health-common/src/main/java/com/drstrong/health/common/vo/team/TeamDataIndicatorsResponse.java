package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@ApiModel("团队数据看板具体指标")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TeamDataIndicatorsResponse {

    /**
     * 是否有详情展开常量 0:否 1:是
     */
    public static final Integer INDICATORS_DETAIL_FLAG_NO = 0;
    public static final Integer INDICATORS_DETAIL_FLAG_YES = 1;

//    @ApiModelProperty("数据类型 0:全部(默认)，1：问诊预约，2：线下门诊预约，3：服务人次，4：新增患者，5：病历建档，6：量表收集，7：开具处方，8：已购处方，9：销售额，10：医助服务数，11：推荐处方数71：西药，72：中成药，73：协定方")
    @ApiModelProperty(value = "参考枚举类：com.drstrong.health.common.enums.DataTypeEnum 新枚举：101-患者数 102-问诊数 103-处方数 104-问卷收集数 105-复诊预约数 106-服务患者数 107-案例分享数")
    private Integer dataType;

    @ApiModelProperty(value = "指标名")
    private String indicatorsName;

    @ApiModelProperty(value = "是否有详情展开")
    private Integer indicatorsDetailFlag;

    @ApiModelProperty(value = "指标值")
    private BigDecimal indicatorsValue = BigDecimal.ZERO;

    @ApiModelProperty(value = "跳转链接 + 参数 示例：#/teamDataDetails?dataType=102&&dateType=1&&doctorId=1&&teamId=1863")
    private String linkUrl;

}

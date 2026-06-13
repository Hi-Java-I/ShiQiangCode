package com.drstrong.health.common.request.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/8/9 15:03
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("查询复诊预约单的公共入参")
public class CureReserveOrderCommonRequest implements Serializable {
    private static final long serialVersionUID = -665576768205421590L;

    @ApiModelProperty("复诊预约单 id")
    private Set<Long> reserveIdList;

    @ApiModelProperty("复诊预约单 sn")
    private Set<String> reserveSnList;

    @ApiModelProperty("复诊预约单 业务Ids")
    private List<String> businessIds;

    @ApiModelProperty("复诊预约单 业务类型")
    private Integer businessType;

}

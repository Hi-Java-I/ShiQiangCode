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
@ApiModel("根据业务查询预约单信息")
public class CureReserveBusinessRequest implements Serializable {
    private static final long serialVersionUID = 202411271738523523L;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("业务id列表")
    private List<String> businessIds;

    @ApiModelProperty("预约单状态列表")
    private List<Integer> reserveStateList;
}

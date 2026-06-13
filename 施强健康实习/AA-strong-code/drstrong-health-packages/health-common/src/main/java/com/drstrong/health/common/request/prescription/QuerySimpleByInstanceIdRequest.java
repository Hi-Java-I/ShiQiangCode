package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


/**
 * @author liuqiuyi
 * @date 2024/8/24 15:25
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("查询处方实例的关联关系请求 请求入参")
public class QuerySimpleByInstanceIdRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("中西药处方实例id")
    private List<Long> prescriptionInstanceIdList;

    @ApiModelProperty("健康辅助方实例id")
    private List<Long> healthInstanceIdList;
}

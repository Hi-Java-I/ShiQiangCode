package com.drstrong.health.assistant.cycle.msg;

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
 * @date 2024/11/18 17:26
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("复诊预约单 业务消息体")
public class CureReserveInfoMsg implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("复诊预约单 id")
    private List<Long> cureReserveOrderIdList;
}

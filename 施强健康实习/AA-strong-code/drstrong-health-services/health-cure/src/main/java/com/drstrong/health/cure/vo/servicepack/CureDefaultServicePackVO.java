package com.drstrong.health.cure.vo.servicepack;


import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author xialiang
 * @Description
 * @date Created in 17:56 2021/9/7
 */
@Data
@ApiModel
@Builder
public class CureDefaultServicePackVO {
    @ApiModelProperty("服务包id")
    private Long servicePackId;
    @ApiModelProperty("服务包价格")
    @Fen2Yuan(pattern = "#####0.00")
    private Integer price;
    @ApiModelProperty("服务包有效期 单位天")
    private Integer validPeriod;
    @ApiModelProperty("服务详情 key为服务类型 CONSULT_SERVICE: 问诊服务 RESERVE_SERVICE: 预约服务 CHECK_SERVICE: 检查服务 ")
    private Map<String, List<CureServiceVO>> serviceList;
}

package com.drstrong.health.cure.vo.servicepack;

import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 服务信息
 * @author xialiang
 * @Description
 * @date Created in 10:35 2021/9/7
 */
@Data
@ApiModel
public class CureServiceVO {
    @ApiModelProperty("服务id")
    private Long id;
    /**
     * 服务名称
     */
    @ApiModelProperty("服务名称")
    private String serviceName;
    /**
     * 服务价值
     */
    @Fen2Yuan
    @ApiModelProperty("服务价值")
    private Integer servicePrice;
    /**
     * 服务剩余次数
     */
    @ApiModelProperty("服务剩余次数")
    private Integer numberOfTimesLeft;
    /**
     * 服务总次数
     */
    @ApiModelProperty("服务总次数")
    private Integer quantityOfService;
    /**
     * 服务说明
     */
    @ApiModelProperty("服务说明")
    private String description;
}

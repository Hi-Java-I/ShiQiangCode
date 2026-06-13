package com.drstrong.health.order.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/3/10 11:02
 * @ClassName: UpdateOrderAddressResp
 * @Description : TODO 请用一句话描述该类的功能 
 */
@Data
public class UpdateOrderAddressResp {

    @ApiModelProperty("结果状态")
    private Boolean resultFlag = Boolean.FALSE;

    @ApiModelProperty("具体原因")
    private String resultMsg;
}

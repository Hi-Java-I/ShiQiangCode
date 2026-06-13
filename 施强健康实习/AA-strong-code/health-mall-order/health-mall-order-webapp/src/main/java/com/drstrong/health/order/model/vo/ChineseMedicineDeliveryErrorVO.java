package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lsx
 * @description 中药处方物流错误信息对象
 * @createDate 2022/5/5 16:38
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("中药处方物流错误信息对象")
@Data
public class ChineseMedicineDeliveryErrorVO {

    @ApiModelProperty("处方id")
    private String noteId;

    @ApiModelProperty("快递单号")
    private String deliveryId;

    @ApiModelProperty("物流公司编码")
    private String expressCompany;

    @ApiModelProperty("错误信息")
    private String errorMsg;

}

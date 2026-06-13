package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;


/**
 * 查询订单明细与处方关联入参
 * @author wuheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemPrescriptQueryVO implements Serializable {

    private static final long serialVersionUID = -8540755285091751371L;
    @ApiModelProperty("处方类型")
    private List<Integer> bussinessTypeList;
    @ApiModelProperty("处方号")
    private List<String> recommSns;

}

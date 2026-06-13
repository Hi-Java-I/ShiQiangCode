package com.drstrong.health.order.model.old;

import com.drstrong.health.order.model.vo.VirtualGoodsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/2 21:42
 */
@Data
public class MallSettlementVirtualVO implements Serializable {
    @ApiModelProperty("药库id(供应商 id)")
    private Long supplierId;

    private List<VirtualGoodsVO> virtualGoodsVOList;
}

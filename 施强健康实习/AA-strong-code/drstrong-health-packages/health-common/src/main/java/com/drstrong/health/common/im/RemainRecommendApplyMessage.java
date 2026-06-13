package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 续方申请 22006
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemainRecommendApplyMessage implements ImMessage {

    /**
     * 旧处方id
     */
    private String oldRecommendId;

    /**
     * 续方父处方编号
     */
    private String parentInstanceSn;


    /**
     * 是否库存不足消息标识
     */
    private Boolean isInventoryMessageFlag = Boolean.FALSE;

    /**
     * 库存不足的skuCode
     */
    private List<String> skuCodes;

    /**
     * 库存不足的skuName
     */
    private List<String> skuNames;

    /**
     * 库存不足药品消息
     */
    private String inventoryMessage;
}

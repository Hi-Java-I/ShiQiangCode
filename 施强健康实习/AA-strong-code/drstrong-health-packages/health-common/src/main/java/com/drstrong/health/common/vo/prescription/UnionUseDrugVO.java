package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/19 15:10
 * @ClassName: UnionUseDrugVO
 * @Description : 联合用药VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnionUseDrugVO {

    @ApiModelProperty("联合用药ID")
    private Long id;

    @ApiModelProperty("联合用药名称")
    private String unionUseDrugName;

    @ApiModelProperty("联合用药明细")
    private List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOList;
}

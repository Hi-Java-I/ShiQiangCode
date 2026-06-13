package com.drstrong.health.common.dto.combination;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/8/1 13:47
 * @ClassName: VirtualCombinationPrescriptionDTO
 * @Description : 虚拟推荐方DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("虚拟推荐方DTO")
public class VirtualCombinationPrescriptionDTO {

    /**
     * 虚拟推荐方编号
     */
    @ApiModelProperty("虚拟推荐方编号")
    private String virtualCombinationSn;

    /**
     * 关联推荐方编号
     */
    @ApiModelProperty("关联推荐方编号")
    private String combinationSn;

    /**
     * 关联治疗方案父SN
     */
    @ApiModelProperty("关联治疗方案父SN")
    private String parentInstanceSn;

    /**
     * 组合方明细信息,json存储
     */
    @ApiModelProperty("组合方明细信息")
    private String detailInfo;

    /**
     * 组合方诊断信息,json存储
     */
    @ApiModelProperty("组合方诊断信息")
    private String diagnosisInfo;
}

package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author chuangyin
 * @date 2025/10/20 20:09
 * @description: 判断最近一次开方是否来源于续方
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("最近一次处方相关返回VO")
public class RecentPrescriptionRequireCheckVO {

    @ApiModelProperty("最近购买的一条处方的父处方笺编号(即 parent_sn)")
    private String parentSerialNumber;

    @ApiModelProperty("最近的一条处方的父处方笺编号(即 parent_sn)")
    private String prescriptionSn;

    @ApiModelProperty("父处方笺下关联的处方实例编号集合(instance_sn 列表)")
    private List<String> instanceSerialNumbers;

    @ApiModelProperty("是否存在最近购买的一条处方")
    private Boolean hasRequire;

    @ApiModelProperty("是否存在处方")
    private Boolean hasRequirePrescriptionSn;

    @ApiModelProperty("命中的 require_id 列表（非0）")
    private List<Long> requireIds;
}

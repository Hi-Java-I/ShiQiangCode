package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class HotRecomInfoVO implements Serializable {

    private static final long serialVersionUID = -8700854086242981280L;
    private Long id;
    /**
     * 处方名称
     */
    @ApiModelProperty("处方名称")
    private String name;
    /**
     * 诊断
     */
    @ApiModelProperty("诊断")
    private List<String> diagnosis;
    /**
     * 药品种数
     */
    @ApiModelProperty("药品种数")
    private Integer skuNum;
    /**
     * 药品信息
     */
    @ApiModelProperty("药品信息")
    private List<HotRecomSkuVO> skus;

    /**
     * 分组信息
     */
    @ApiModelProperty("分组名")
    private String groupName;

    /**
     * 分组信息
     */
    @ApiModelProperty("分组信息")
    private List<HotRecomInfoVO> hotRecomInfoVOS;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    private Date changedAt;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;
}

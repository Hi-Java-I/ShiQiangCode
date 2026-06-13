package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 常用处方列表信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/16 上午10:50
 * @since 1.0.0
 */
@Data
public class HotRecomInfoVO implements Serializable {
    private static final long serialVersionUID = -2519819504434907912L;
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
    private Date changedAt;




}

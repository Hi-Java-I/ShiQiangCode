package com.naiterui.ehp.bs.recommend.vo.param;

import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;


/**
 * 推荐用药明细
 *
 * @author guoyongxiang
 * @since 2.9.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@EqualsAndHashCode
public class RecomItemParamVO implements Serializable {


    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1813801038242464339L;

    /**
     * 商品编号
     */
    @ApiModelProperty(value = "商品ID", required = true)
    private Long productId;

    /**
     * 商品sku编号
     */
    @ApiModelProperty(value = "skuId", required = true)
    private Long skuId;

    /**
     * 商品价格 YC-0827版本新增
     */
    @ApiModelProperty(value = "商品价格")
    private String salePrice;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名", required = true)
    private String productName;

    /**
     * 通用名
     */
    @ApiModelProperty(value = "通用名", required = true)
    private String commonName;
    /**
     * 处方药品名称
     */
    private String recomName;

    /**
     * 推荐购买数量
     */
    @ApiModelProperty(value = "数量", required = true)
    private int quantity;

    /**
     * 用法用量
     */
    @ApiModelProperty(value = "用法用量", required = true)
    private String usage;

    /**
     * 备注
     */
    @ApiModelProperty(value = "用药备注", required = true)
    private String backup;

    /**
     * 用量周期
     */
    @ApiModelProperty(value = "用量周期(每[2]日1次,有0.5的情况)")
    private Double dosageCycle;

    /**
     * 用量周期单位
     */
    @ApiModelProperty(value = "用量周期单位(每2[日]1次)")
    private String dosageCycleUnit;

    /**
     * 用量次数
     */
    @ApiModelProperty(value = "用量次数(每2日[1]次,有若干次的情况)")
    private String dosageCount;

    /**
     * 每次用量
     */
    @ApiModelProperty(value = "每次用量(每次[3]片,有适量的情况)")
    private String eachDosageCount;

    /**
     * 每次用量单位
     */
    @ApiModelProperty(value = "每次用量单位(每次3[片])")
    private String eachDoseUnit;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期([2]周)")
    private Double drugCycle;

    /**
     * 用药周期单位
     */
    @ApiModelProperty(value = "用药周期单位(2[周])")
    private String drugCycleUnit;

    /**
     * 推荐数量单位
     */
    @ApiModelProperty(value = "推荐数量单位(2[盒])")
    private String quantityUnit;

    /**
     * 服用方法
     */
    @ApiModelProperty(value = "服用方法(饭前[口服])")
    private String usageMethod;

    /**
     * 服用时间
     */
    @ApiModelProperty(value = "服用时间([饭前]口服)")
    private String usageTime;

    /**
     * 是否包含用法用量详情
     */
    @ApiModelProperty(value = "是否包含用法用量详情(新版本为true)")
    private boolean containUsageDetail;

    @ApiModelProperty(value = "用法用量全名")
    private String usageFullName;

    /**
     * sku的套餐编码
     */
    @ApiModelProperty(value = "sku的套餐编码")
    private String skuPackageCode;

    @ApiModelProperty(value = "处方sku参与的活动标识 0-未参加活动 1-单品套餐")
    private Integer activityType;

    @ApiModelProperty(value = "商品主图")
    private String imgUrl;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "店铺ID")
    private Long storeId;

    @ApiModelProperty(value = "sku政策标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;

    @ApiModelProperty("默认用法用量")
    private MedicationDefaultUsageVO defaultUsage;

    @ApiModelProperty("规格")
    private String spec;

    @ApiModelProperty("套餐编码")
    private String packageCode;
}

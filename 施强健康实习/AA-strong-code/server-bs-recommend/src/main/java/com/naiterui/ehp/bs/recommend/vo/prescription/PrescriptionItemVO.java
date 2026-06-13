package com.naiterui.ehp.bs.recommend.vo.prescription;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.YesNoEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bp.domain.PrescriptionsStatistic;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 处方单用药详情VO
 * <P>File name : RecommandDrugItemVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年8月12日 </P>
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Accessors(chain = true)
public class PrescriptionItemVO {
    /**
     * 商品ID
     */
    @ApiModelProperty(value = "商品ID")
    private Long pid;
    /**
     * 规格id：<code>skuId</code>
     */
    @ApiModelProperty(value = "sku id")
    private Long skuId;

    /**
     * 商品名
     */
    @ApiModelProperty(value = "商品名合规")
    private String name;

    @ApiModelProperty(value = "商品名")
    private String skuName;

    @ApiModelProperty(value = "Sku编号")
    private String skuCode;

    @ApiModelProperty(value = "Spu编号")
    private String spuCode;
    /**
     * 通用名
     */
    @ApiModelProperty(value = "通用名")
    private String commonName;
    /**
     * 用法用量：<code>usage</code>
     */
    @ApiModelProperty(value = "用法用量")
    private String usages;


    /**
     * 用法用量：<code>usage</code>
     */
    @ApiModelProperty(value = "用法用量拼写")
    private String usage;
    /**
     * 备注：<code>backup</code>
     */
    @ApiModelProperty(value = "备注")
    private String backup;

    /**
     * 推荐数量：<code>quantity</code>
     */
    @ApiModelProperty(value = "推荐数量")
    private Integer quantity;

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
    @ApiModelProperty(value = "是否包含用法用量详情")
    private boolean containUsageDetail;

    /**
     * 销售价
     */
    @ApiModelProperty(value = "销售价")
    private String salePrice;

    private BigDecimal salesAmont;

    /**
     * 商品到期提醒
     */
    @ApiModelProperty(value = "商品到期提醒")
    private String expireDesc;

    /**
     * 药品属性，1 常用药，2 特效药
     */
    @ApiModelProperty(value = "药品属性")
    private Integer medicineAttributeId;

    @ApiModelProperty(value = "sku政策标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;

    @ApiModelProperty("商品图片")
    private List<String> imageUrlList;

    @ApiModelProperty("套餐编码")
    private String activityCode;

    @ApiModelProperty("规格")
    private String spec;

    public PrescriptionItemVO(Long pid, Long skuId, String name, String commonName, String usages, String backup, Integer quantity) {
        this.pid = pid;
        this.skuId = skuId;
        this.name = name;
        this.commonName = commonName;
        this.usages = usages;
        this.backup = backup;
        this.quantity = quantity;
    }

    public PrescriptionItemVO(Long pid, Long skuId, String name, String commonName, String usages, Double drugCycle, String drugCycleUnit, String backup, Integer quantity) {
        this.pid = pid;
        this.skuId = skuId;
        this.name = name;
        this.commonName = commonName;
        this.usages = usages;
        this.drugCycle = drugCycle;
        this.drugCycleUnit = drugCycleUnit;
        this.backup = backup;
        this.quantity = quantity;

    }

    public boolean isContainUsageDetail() {
        return containUsageDetail;
    }

    /**
     * 将处方详情转化为西药处方，并设置特效药信息
     *
     * @param medicationRecomDetailList 处方详情
     * @param prescriptionsStatisticMap 特效药信息
     */
    public static List<PrescriptionItemVO> buildByMedicationRecomDetailList(List<MedicationRecomDetail> medicationRecomDetailList, Map<Long, PrescriptionsStatistic> prescriptionsStatisticMap, Map<Long, List<SkuLabelInfoVO>> skuLabelInfoVOMap) {
        List<PrescriptionItemVO> itemVOList = Lists.newArrayListWithCapacity(medicationRecomDetailList.size());
        medicationRecomDetailList.forEach(detail -> {
            Integer medicineAttributeId = Optional.ofNullable(prescriptionsStatisticMap.get(detail.getSkuId()))
                    .map(PrescriptionsStatistic::getSpecialMedication)
                    .orElse(YesNoEnum.YES.getValue());
            PrescriptionItemVO item = new PrescriptionItemVO();
            item.setPid(detail.getPid())
                    .setSkuId(detail.getSkuId())
                    .setSkuName(detail.getName())
                    .setName(detail.getRecomName() == null ? detail.getName() : detail.getRecomName())
                    .setCommonName(detail.getCommonName())
                    .setQuantity(detail.getQuantity())
                    .setUsages(detail.getUsages())
                    .setBackup(detail.getBakup())
                    .setDosageCycle(detail.getDosageCycle())
                    .setDosageCycleUnit(detail.getDosageCycleUnit())
                    .setDosageCount(detail.getDosageCount())
                    .setEachDosageCount(detail.getEachDosageCount())
                    .setEachDoseUnit(detail.getEachDoseUnit())
                    .setDrugCycle(detail.getDrugCycle())
                    .setDrugCycleUnit(detail.getDrugCycleUnit())
                    .setQuantityUnit(detail.getQuantityUnit())
                    .setUsageMethod(detail.getUsageMethod())
                    .setUsageTime(detail.getUsageTime())
                    .setContainUsageDetail(detail.getUsageTime() != null && detail.getDosageCount() != null)
                    .setUsage(detail.getUsages())
                    .setMedicineAttributeId(medicineAttributeId);
            if (CollectionUtil.isNotEmpty(skuLabelInfoVOMap)) {
                item.setSkuLabelInfoVOList(skuLabelInfoVOMap.get(detail.getSkuId()));
            }
            itemVOList.add(item);
        });
        return itemVOList;
    }
}

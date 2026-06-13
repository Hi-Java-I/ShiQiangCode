package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *     药品数据
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-11 15:36
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_medicine")
public class Medicine extends BaseEntity {

    private static final long serialVersionUID = -1762639832163292758L;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 产品编号
     */
    private String number;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 商品名称 拼接规则：品牌 商品名 通用名
     */
    private String name;

    /**
     * 商品名
     */
    private String drugName;

    /**
     * 药品通用名
     */
    private String commonName;

    /**
     * 英文名称
     */
    private String englishName;

    /**
     * 汉语拼音
     */
    private String pinyin;

    /**
     * 安全类别，1：处方药；2：otc
     */
    private Integer nmpaType;

    /**
     * 药理分类ID
     */
    private Long pharmacologyClassificationId;

    /**
     * 药品分类ID
     */
    private Long drugClassificationId;

    /**
     * 批准文号
     */
    private String approvalNumber;

    /**
     * 药品本位码
     */
    private String standardCode;

    /**
     * 原料分类，1：中药；2：西药；3：血液制品；4：诊断制剂
     */
    private Integer materialType;

    /**
     * 展示分类
     */
    private Long categoryId;

    /**
     * 型剂分类ID
     */
    private Long agentClassificationId;

    /**
     * 外包装单位（盒、瓶。。。）
     */
    private String packingUnit;

    /**
     * 最小包装单位（片、粒。。。）
     */
    private String packingUnitLimit;

    /**
     * 规格
     */
    private String specification;

    /**
     * 贮藏
     */
    private String storage;

    /**
     * 化学名称
     */
    private String chemicalName;

    /**
     * 成分
     */
    private String ingredients;

    /**
     * 性状
     */
    private String phenotypicTrait;

    /**
     * 适应症
     */
    private String indications;

    /**
     * 用法用量
     */
    private String usageDosage;

    /**
     * 不良反应
     */
    private String adverseEffects;

    /**
     * 禁忌
     */
    private String contraindications;

    /**
     * 注意事项
     */
    private String mattersNeedingAttention;

    /**
     * 生产企业
     */
    private String productionEnterprise;

    /**
     * 有效期
     */
    private String periodValidity;

    /**
     * 执行标准
     */
    private String executionStandard;

}

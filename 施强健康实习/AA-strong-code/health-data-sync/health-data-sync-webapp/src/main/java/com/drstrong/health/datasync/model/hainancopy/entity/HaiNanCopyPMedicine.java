package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.PMedicine;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 药品表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("p_medicine")
@SourceTable(PMedicine.class)
public class HaiNanCopyPMedicine extends Model<HaiNanCopyPMedicine> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 产品编号
     */
    private String number;

    /**
     * 商品名称 拼接规则：品牌 商品名 通用名
     */
    private String name;

    /**
     * 药品名
     */
    private String drugName;

    /**
     * 通用名
     */
    private String commonName;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 英文名
     */
    private String englishName;

    /**
     * 汉语拼音
     */
    private String pinyin;

    /**
     * 安全分类，1：处方药；2：otc
     */
    private Integer nmpaType;

    /**
     * 药理分类ID
     */
    private Long pharmacologyClassificationId;

    /**
     * 型剂分类ID
     */
    private Long agentClassificationId;

    /**
     * 药品分类ID
     */
    private Long drugClassificationId;

    /**
     * 批准文号/注册证号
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
     * 展示分类ID
     */
    private Long categoryId;

    /**
     * 外包装单位（盒、瓶。。。)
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

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 药品属性：1常用药，2 I类特效药 3 Ⅱ类特效药
     */
    private Integer medicineAttributeId;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

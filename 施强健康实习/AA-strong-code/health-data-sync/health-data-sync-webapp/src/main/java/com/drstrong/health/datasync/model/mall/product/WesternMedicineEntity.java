package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 西/成药品库
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Data
@TableName("pms_western_medicine")
public class WesternMedicineEntity implements Serializable {


    private static final long serialVersionUID = 1386077600265463458L;
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * cspu药品名称
     */
    private String medicineName;

    /**
     * 药品完整名称 拼接规则：品牌 商品名 通用名
     */
    private String fullName;

    /**
     * 通用名
     */
    private String commonName;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 药品编号
     */
    private String medicineCode;

    /**
     * 后台分类ID
     */
    private Long backstageCategoryId;

    /**
     * 汉语简拼
     */
    private String pinyin;

    /**
     * 药品名称(fullName)拼音首字母缩写
     */
    private String pinyinAcronyms;

    /**
     * 英文名
     */
    private String englishName;

    /**
     * 化学名称
     */
    private String chemicalName;

    /**
     * 分类信息，json
     */
    private String medicineClassificationInfo;

    /**
     * 药品本位码
     */
    private String standardCode;

    /**
     * 资料完整  0：不完整，1：完整
     */
    private Integer dataIntegrity;

    /**
     * 批准文号/注册证号
     */
    private String approvalNumber;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}

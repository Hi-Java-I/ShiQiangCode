package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description
 * @since 2023/10/9
 */
@Data
@TableName("pms_health_medicine")
public class HealthMedicineEntity implements Serializable {

    private static final long serialVersionUID = 7667249679377197810L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 药品编号
     */
    private String medicineCode;

    /**
     * 后台分类ID
     */
    private Long backstageCategoryId;

    /**
     * 商品名称(通用名称+品牌名称)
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
     * medicineName的拼音缩写
     */
    private String pinyinAcronyms;

    /**
     * 批准文号/注册证号
     */
    private String approvalNumber;

    /**
     * 生产厂商
     */
    private String productionEnterprise;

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

package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.PProduct;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 商品主表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("p_product")
@SourceTable(PProduct.class)
public class HaiNanCopyPProduct extends Model<HaiNanCopyPProduct> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 产品编号
     */
    private String number;

    /**
     * 商品种类 1:药品 2:保健品
     */
    private Integer type;

    /**
     * 商品名
     */
    private String name;

    /**
     * 汉语简拼
     */
    private String pinyin;

    /**
     * 通用名
     */
    private String commonName;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 基础分类
     */
    private Long classificationId;

    /**
     * 关联的sku数量
     */
    private Integer relationSku;

    /**
     * 资料完整  0：不完整，1：完整
     */
    private Integer dataIntegrity;

    /**
     * 安全分类，1：处方药；2：otc
     */
    private Integer nmpaType;

    /**
     * 批准文号/注册证号
     */
    private String approvalNumber;

    /**
     * 生产企业
     */
    private String productionEnterprise;

    /**
     * 是否有效，0：无效；1：有效
     */
    private Integer valid;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 乐观锁
     */
    private Integer version;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

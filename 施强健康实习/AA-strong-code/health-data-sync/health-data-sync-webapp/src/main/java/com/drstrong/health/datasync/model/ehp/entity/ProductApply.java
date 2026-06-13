package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 商品申请
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_product_apply")
public class ProductApply {

    private static final long serialVersionUID = 5114134435101549717L;

    /**
     * 状态：保存草稿（待提交）
     */
    public static final Integer STATUS_SAVED = 0;
    /**
     * 状态：已提交（待审核）
     */
    public static final Integer STATUS_SUBMITED = 1;
    /**
     * 状态：审核通过（待同步数据）
     */
    public static final Integer STATUS_CHECKED = 2;
    /**
     * 状态：已同步数据
     */
    public static final Integer STATUS_SYNCED = 3;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编号
     */
    private String number;

    /**
     * name
     */
    private String name;

    /**
     * 通用名
     */
    private String commonName;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 商品分类ID
     */
    private Long categoryId;

    /**
     * 状态：0-待提交, 1-待审核, 2-审核通过, 3-已完成
     */
    private Integer status;

    /**
     * 关联的SKU数量
     */
    private Integer relationSku;

    /**
     * 批准文号/注册码
     */
    private String approvalNumber;

    /**
     * 生产企业
     */
    private String productionEnterprise;

    @ApiModelProperty(value = "审核时间")
    private Date checkAt;

    @ApiModelProperty(value = "审核备注")
    private String checkRemark;

    private Long id;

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

}

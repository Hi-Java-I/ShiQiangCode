package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 三方药店关联商品表
 */
@Data
@Accessors(chain = true)
@TableName("cms_agency_pharmacy_goods")
public class CmsAgencyPharmacyGoodsEntity implements Serializable {
    private static final long serialVersionUID = 1393358371165591704L;

    /**
     * 互联网医院ID
     */
    private Long agencyId;

    /**
     * 三方药店ID
     */
    private Long pharmacyId;

    /**
     * skuId
     */
    private Long skuId;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    private Integer status;

    /**
     * 创建人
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
     * 作废状态：0 正常 1 作废
     */
    private Integer invalid;

    /**
     * 数据库锁
     */
    private Integer version;
}

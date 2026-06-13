package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
@TableName("p_warehouse_goods")
public class WarehouseGoodsEntity implements Serializable {

    private static final long serialVersionUID = -3834507674482656978L;

    /**
     * 是否冻结  正常
     */
    public static final int STATUS_NORMAL = 0;

    /**
     * 是否冻结  停用
     */
    public static final int STATUS_DISABLE = 1;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 仓库ID
     */
    private Long warehouseId;

    private Long productId;

    private Long skuId;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品编码
     */
    private String number;

    /**
     * 药理分类ID
     */
    private Long pharmacologyClassificationId;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    private Integer status;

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
}

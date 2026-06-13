package com.drstrong.health.datasync.model.mall.postsale;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("mall_postsale_order_file")
public class PostsaleOrderFileDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 售后单主键ID
     */
    private Long postsaleId;


    /**
     * 售后单编号
     */
    @TableField(value = "mall_postsale_sn")
    private String postsaleSn;

    /**
     * 文件路径
     */
    private String url;

    /**
     * 排序
     */
    private Integer sort;

    private Integer type;

    private Integer version;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;

    private Integer delFlag;
}

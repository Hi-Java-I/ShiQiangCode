package com.drstrong.health.datasync.model.mall.postsale;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("mall_postsale_order_log")
public class PostsaleOrderLogDO implements Serializable {

    private static final long serialVersionUID=1L;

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
     * 具体操作细节
     */
    private String detail;

    /**
     * 1：发起售后单 2：确认收货 3：修改金额 4:售后单取消 5:确认退款 7:退款成功 8:退款失败 9：整单取消——发起售后单 10:整单取消——退款成功 11:整单取消——退款失败
     */
    private Integer handleType;

    /**
     * 操作内容
     */
    private String handleContent;

    /**
     * 变更前状态
     */
    private Integer beforePostsaleStatus;

    /**
     * 变更后状态
     */
    private Integer afterPostsaleStatus;

    private Integer version;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;

    private Integer delFlag;
}

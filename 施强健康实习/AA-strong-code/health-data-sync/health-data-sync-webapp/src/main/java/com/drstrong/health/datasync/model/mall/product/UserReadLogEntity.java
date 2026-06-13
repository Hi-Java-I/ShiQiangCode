package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p> 不包含JPA相关注解的entity
 *
 * </p>
 *
 * @author 焦宇盛
 * @since 2024-03-07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user_read_log")
public class UserReadLogEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("修改人")
    private Long ucUserId;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("价格变更记录ID")
    private Long priceChangeLogId;

    @ApiModelProperty("版本号")
    private Integer version;

    @ApiModelProperty("逻辑删除位：0-未删除，1-已删除")
    private Integer delFlag;

    @ApiModelProperty("业务类型 1:已读 0未读")
    private Integer priceChangeRemind;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private LocalDateTime changedAt;
}
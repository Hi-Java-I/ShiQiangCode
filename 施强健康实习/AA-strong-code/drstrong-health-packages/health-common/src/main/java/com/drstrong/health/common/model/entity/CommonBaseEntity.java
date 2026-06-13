package com.drstrong.health.common.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公共的基础对象
 *
 * @author liuqiuyi
 * @date 2023/1/18 14:45
 */
@Data
public class CommonBaseEntity implements Serializable {
    private static final long serialVersionUID = -9080768132506673292L;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 逻辑删除字段 0-未删除  1-已删除
     */
    @TableLogic
    private Integer delFlag;
}

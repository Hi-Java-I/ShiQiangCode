package com.drstrong.ai.assistant.pojo.DO;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 基础DO对象
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:23 2025/7/3
 * @description ：基础DO对象
 */
@Data
public class BaseDO {
    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    /**
     * 是否删除
     */
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;

}

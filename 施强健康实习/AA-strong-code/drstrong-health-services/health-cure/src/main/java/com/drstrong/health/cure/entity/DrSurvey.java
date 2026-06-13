package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 问卷基础数据
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrSurvey implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 姓名
     */
    private String name;

    /**
     * 金数据链接
     */
    private String url;

    /**
     * 是否有效
     */
    private Integer available;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 锁
     */
    private Integer version;

    /**
     * 随访量表类型:0-老问卷,1-新问卷
     */
    private Integer type;

    /**
     * 发送方式：0-手动，非0-自动：发送日偏移值
     */
    private Integer sendMethod;

    /**
     * 随访量表说明
     */
    private String description;

    /**
     * 温馨提醒
     */
    private String warmReminder;


}

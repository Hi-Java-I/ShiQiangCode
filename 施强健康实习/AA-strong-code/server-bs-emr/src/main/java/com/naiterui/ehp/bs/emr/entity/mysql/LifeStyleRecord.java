package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 生活方式记录表
 * </p>
 *
 * @author zkp
 * @since 2021-10-26
 */

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("life_style_record")
public class LifeStyleRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 是否吸烟 0:从不 1:偶尔 2:经常 3:已戒 
     */
    private Integer smoke;

    /**
     * 是否饮酒 0:从不 2:偶尔 2:经常 3:已戒
     */
    private Integer drink;

    /**
     * 运动习惯 0:不运动 1:1~3次 2:4~7次 3：>7次
     */
    private Integer sport;

    /**
     * 睡眠时长 0:<3小时 1:3~6小时 2:6~8小时 3:>8小时
     */
    private Integer sleep;


    /**
     * 记录日期
     */
    private String recordDate;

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
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Boolean delFlag;


    /**
     * 通过ucPatientId查询患者生活方式
     */
    public static Wrapper<LifeStyleRecord> buildLifeStyleRecordWrapperByUcPatientId(Long ucPatientId) {
        return Wrappers.<LifeStyleRecord>lambdaQuery()
                .eq(LifeStyleRecord::getUserId, ucPatientId)
                .orderByDesc(LifeStyleRecord::getId)
                .last("limit 1");
    }
}

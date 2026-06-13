package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.product.handler.mybatis.LongListTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description 患者端健康专栏
 * @since 2025/8/1
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("patient_health_column")
public class HealthColumnEntity implements Serializable {

    public static final Integer TYPE_NORMAL = 0;

    public static final Integer TYPE_DEPARTMENT = 1;

    private static final long serialVersionUID = -1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 类型:0-通用,1-科室配置
     */
    private Integer type;

    private String title;

    private String image;

    private Integer sort;

    private String linkUrl;

    @TableField(value = "department_info", typeHandler = LongListTypeHandler.class)
    private List<Long> departmentInfo;

    private String labelInfo;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private Long createdBy = 0L;

    @Builder.Default
    private LocalDateTime changedAt = LocalDateTime.now();

    @Builder.Default
    private Long changedBy = 0L;

    @Builder.Default
    private Integer delFlag = DelFlagEnum.NO.getValue();

    @Builder.Default
    private Integer version = 0;
}

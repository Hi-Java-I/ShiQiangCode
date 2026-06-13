package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description 患者端banner信息表
 * @since 2025/8/1
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("patient_banner_info")
public class BannerInfoEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 类型:1-轮播图
     */
    @Builder.Default
    private Integer bannerType = 1;

    private String title;

    private String displayImage;

    private Integer sort;

    private String jumpLink;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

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

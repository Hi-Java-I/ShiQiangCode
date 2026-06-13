package com.drstrong.health.common.response;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PatientBannerInfoVO
 * @since 2025/8/5
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者资源位VO对象")
public class PatientBannerInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("资源位ID")
    private Long id;

    @ApiModelProperty("类型:1-轮播图")
    private Integer bannerType;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("展示图片")
    private String displayImage;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("跳转链接")
    private String jumpLink;

    @ApiModelProperty("状态(0-待开始,1-进行中,2-已结束)")
    private Integer status;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private LocalDateTime endTime;
}

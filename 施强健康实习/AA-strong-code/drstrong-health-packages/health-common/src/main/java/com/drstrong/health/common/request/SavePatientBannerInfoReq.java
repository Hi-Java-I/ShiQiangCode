package com.drstrong.health.common.request;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PatBannerInfoEntity
 * @since 2025/8/5
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("保存/更新CMS患者资源位请求对象")
public class SavePatientBannerInfoReq implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("资源位ID(更新时使用)")
    private Long id;

    @ApiModelProperty("类型:1-轮播图")
    @NotNull(message = "类型不能为空")
    private Integer bannerType;

    @ApiModelProperty("标题")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @ApiModelProperty("展示图片")
    @NotEmpty(message = "展示图片不能为空")
    private String displayImage;

    @ApiModelProperty("排序")
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @ApiModelProperty("跳转链接")
    @NotEmpty(message = "跳转链接不能为空")
    private String jumpLink;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @ApiModelProperty("操作人ucId")
    private Long operateUcId;
}

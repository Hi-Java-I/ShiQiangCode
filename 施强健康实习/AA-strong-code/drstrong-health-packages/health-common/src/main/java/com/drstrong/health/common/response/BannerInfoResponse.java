package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2025/5/10 17:22
 */
@Data
public class BannerInfoResponse implements Serializable {
    @ApiModelProperty(value = "编号")
    private Long id;
    @ApiModelProperty(value = "banner展示图片地址")
    private String imgUrl;
    @ApiModelProperty(value = "banner目标地址")
    private String targetUrl;
    @ApiModelProperty(value = "banner标题")
    private String title;
    @ApiModelProperty(value = "排序号")
    private Integer displayOrder;
    @ApiModelProperty(value = "状态：0-未上架，1-已上架，2-下架")
    private Integer status;
    @ApiModelProperty(value = "开始时间")
    private Date startTime;
    @ApiModelProperty(value = "结束时间")
    private Date endTime;
    @ApiModelProperty(value = "1-banner活动，2-弹出式活动，3-首页启动图")
    private Integer bannerType;

}

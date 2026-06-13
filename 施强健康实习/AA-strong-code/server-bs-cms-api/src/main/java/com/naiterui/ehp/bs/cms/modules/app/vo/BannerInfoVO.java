package com.naiterui.ehp.bs.cms.modules.app.vo;

import com.naiterui.ehp.bs.cms.common.json.Url;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * <pre>
 *      售后订单变更日志表
 * </pre>
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BannerInfoVO implements java.io.Serializable {
    /**
     * 状态：未上架
     */
    public static final int NOT_ON_SALE = 0;
    /**
     * 状态：已上架
     */
    public static final int ON_SALE = 1;
    /**
     * 状态：已下架
     */
    public static final int OFF_ON_SHELF = 2;

    /**
     * 轮播图
     */
    public static final int TYPE_BANNER = 1;

    /**
     * 弹窗
     */
    public static final int TYPE_POP = 2;
    @ApiModelProperty(value = "编号")
    private  Long id;
    @Url(config = "file.url.read-prefix.doctor", code = "0" ,type = "config")
    @ApiModelProperty(value = "banner展示图片地址")
    private  String imgUrl;
    @ApiModelProperty(value = "banner目标地址")
    private String targetUrl;
    @ApiModelProperty(value = "banner标题")
    private  String title;
    @ApiModelProperty(value = "排序号")
    private  Integer displayOrder;
    @ApiModelProperty(value = "状态：0-未上架，1-已上架，2-下架")
    private  Integer status;
    @ApiModelProperty(value = "开始时间")
    private Date startTime;
    @ApiModelProperty(value = "结束时间")
    private Date endTime;
    @ApiModelProperty(value = "1-banner活动，2-弹出式活动，3-首页启动图")
    private Integer bannerType;

}

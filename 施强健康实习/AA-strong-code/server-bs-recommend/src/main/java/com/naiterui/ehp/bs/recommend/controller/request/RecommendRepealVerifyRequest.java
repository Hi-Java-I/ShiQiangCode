package com.naiterui.ehp.bs.recommend.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/8/29 16:12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("处方作废校验 入参")
public class RecommendRepealVerifyRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    /**
     * 1-联合处方页
     */
    public static final Integer UNITED_PAGE = 1;

    /**
     * 2-非联合处方页 中西药处方详情页
     */
    public static final Integer ALONE_WESTERN_PAGE = 2;

    /**
     * 3-非联合处方页 健康辅助方详情页
     */
    public static final Integer ALONE_HEALTH_PAGE = 3;

    @ApiModelProperty("父处方实例编号，联合处方时需要")
    private String parentInstanceSn;

    @ApiModelProperty("处方类型")
    private Integer recommendType;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("消息id，作废时需要")
    private Long messageId;

    @ApiModelProperty("页面来源 0-非联合处方页  1-联合处方页")
    private Integer pageSource;

    @ApiModelProperty("操作人id，作废时需要")
    private Long operationId;
}

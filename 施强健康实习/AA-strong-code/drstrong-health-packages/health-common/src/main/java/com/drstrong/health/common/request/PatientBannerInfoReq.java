package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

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
@ApiModel("患者资源位请求对象")
public class PatientBannerInfoReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("类型:1-轮播图")
    private Integer bannerType;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("状态(0-待开始,1-进行中,2-已结束)")
    private Integer status;
}

package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author guoyongxiang
 * @date 2019-06-18 17:46
 * @since 1.0.0
 */
@ApiModel(value = "处方文件")
@Builder
@Data
public class RecomFile {

    @ApiModelProperty(value = "文件描述")
    private String name;

    @ApiModelProperty(value = "文件地址")
    private String url;

    @ApiModelProperty(value = "生成时间")
    private Date createdTime;
}

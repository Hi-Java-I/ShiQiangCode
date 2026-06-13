package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import lombok.Data;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 腾讯云人脸识别账号配置
 * @Author gongbaoqiang
 * @Date 2020/5/9 4:47 PM
 */
@Data
@Api(value = "腾讯云人脸识别账号配置")
public class TencentCloudConfigVO implements Serializable {
    private static final long serialVersionUID = 1701502445673439073L;

    @ApiModelProperty(value = "appid")
    private String appId;

    @ApiModelProperty(value = "licence")
    private String licence;
}

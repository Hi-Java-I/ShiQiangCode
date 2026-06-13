package com.drstrong.health.user.vo;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * @author zkp
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeedbackVO  implements Serializable {


    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 用户名称
     */
    @ApiModelProperty("用户名称")
    private String userName;

    /**
     * 反馈类型: 1 功能建议 2 闪退卡顿 3 其他
     */
    @ApiModelProperty("1 功能建议 2 闪退卡顿 3 其他")
    private Integer feedbackType;


    /**
     * 反馈详情
     */
    @ApiModelProperty("反馈详情")
    private String feedbackDetail;

    /**
     *  图片地址
     */
    @ApiModelProperty("图片地址")
    private String picUrls;

    /**
     * 联系手机号
     */
    @ApiModelProperty("联系手机号")
    private String phone;

    /**
     * 来源 0:患者APP,1:医生APP,2:患者微信
     */
    @ApiModelProperty("来源 0:患者APP,1:医生APP,2:患者微信")
    private Integer feedbackSource;

    /**
     *  日志 例如机型，版本号等
     */
    @ApiModelProperty("日志 例如机型，版本号等")
    private String logs;
}

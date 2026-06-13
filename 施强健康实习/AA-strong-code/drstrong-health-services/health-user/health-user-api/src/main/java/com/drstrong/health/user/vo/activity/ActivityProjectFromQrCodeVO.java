package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ActivityProjectFromWeChatVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 14:21
 */
@Data
public class ActivityProjectFromQrCodeVO implements Serializable {
    private static final long serialVersionUID = 202504081422523523L;
    @ApiModelProperty("生成项目二维码url")
    private String qrCodeUrl;
    @ApiModelProperty("生成项目欢迎语")
    private String projectWelcomeMessage;
    @ApiModelProperty("项目code")
    private String projectCode;
    @ApiModelProperty("项目Name")
    private String projectName;
}

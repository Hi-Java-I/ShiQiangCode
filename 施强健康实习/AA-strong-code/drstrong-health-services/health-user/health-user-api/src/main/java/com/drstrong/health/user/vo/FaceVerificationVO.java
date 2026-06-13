package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 人脸识别参数
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/26
 */
@Data
public class FaceVerificationVO {

    @ApiModelProperty("人脸ID")
    private String faceId;

    @ApiModelProperty("签名")
    private String sign;
}

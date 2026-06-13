package com.drstrong.health.user.vo;

import com.drstrong.health.user.dto.response.FaceResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/21
 */
@Data
@ApiModel("合同同意VO类")
public class ContractAgreeVO {

    @ApiModelProperty("爱签密码签署URL")
    private String pwdSignUrl;

    @ApiModelProperty("签署状态（1：密码签署，2：免密签署 3：人脸识别）")
    private Integer status;

    @ApiModelProperty("人脸识别参数")
    private FaceResponse faceResponse;
}

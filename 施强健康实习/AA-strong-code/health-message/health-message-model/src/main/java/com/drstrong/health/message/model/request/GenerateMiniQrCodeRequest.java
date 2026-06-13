package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 新增消息
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Data
public class GenerateMiniQrCodeRequest implements Serializable {

    private static final long serialVersionUID = 7394162343583144406L;

    @ApiModelProperty(value = "参数")
    private String scene;

    @ApiModelProperty(value = "跳转页面")
    private String page;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "七牛云文件路径类型")
    private Integer fileType;

}

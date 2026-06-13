package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/1/30
 */
@Data
public class PrescriptionOperationLogPageVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "操作时间")
    private Date operationTime;

    @ApiModelProperty(value = "操作账号")
    private String operationUser;

}

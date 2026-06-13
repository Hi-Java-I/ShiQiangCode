package com.drstrong.health.user.dto.request.contract;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 爱签回调请求体
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/19
 */
@Data
public class AsignContractReceiveRequest {

    @ApiModelProperty("合同编号")
    private String contractNo;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("签署时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date signTime;

    @ApiModelProperty("合同url")
    private String contractUrl;

}

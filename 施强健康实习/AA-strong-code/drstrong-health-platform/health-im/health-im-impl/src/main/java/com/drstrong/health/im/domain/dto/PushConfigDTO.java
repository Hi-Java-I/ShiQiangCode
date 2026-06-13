package com.drstrong.health.im.domain.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Date;


@ApiModel
@Data
public class PushConfigDTO {

    @ApiModelProperty("接收新消息通知：0-关闭  1-打开  默认打开")
    private Integer pushSwitch;

    @NotNull(message = "免打扰模式开关不能为空")
    @Min(value = 0, message = "免打扰模式开关参数异常")
    @Max(value = 1, message = "免打扰模式开关参数异常")
    @ApiModelProperty("免打扰模式开关：0-关闭  1-打开  默认关闭")
    private Integer noDisturbingSwitch;


    @ApiModelProperty("免打扰具体值  格式：22:00-7:00")
    private String noDisturbingDetail;

    @ApiModelProperty("免打扰具体值 开始时间 格式：22:00")
    private String noDisturbingDetailBegin;

    @ApiModelProperty("免打扰具体值 结束时间 格式：07:00")
    private String noDisturbingDetailEnd;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private Date changedAt;

}

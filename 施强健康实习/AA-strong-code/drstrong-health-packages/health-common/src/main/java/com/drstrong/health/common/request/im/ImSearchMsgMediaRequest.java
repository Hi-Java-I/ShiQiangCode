package com.drstrong.health.common.request.im;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Accessors(chain = true)
@Data
public class ImSearchMsgMediaRequest {

    @ApiModelProperty("群组ID")
    @NotEmpty(message = "群组ID不能为空")
    private String groupId;

    @ApiModelProperty("页数")
    @NotNull(message = "pageNum不能为空")
    @Min(value = 1, message = "pageNum 不能小于1")
    private Integer pageNum = 1;

    @ApiModelProperty("当前页条数")
    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 不能小于1")
    private Integer pageSize = 100;


    @ApiModelProperty("用户中心id 前端不传该参数")
    private Long userId;

    @ApiModelProperty("用户角色 前端不传该参数")
    private Integer role;

}



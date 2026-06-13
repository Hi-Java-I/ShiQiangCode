package com.drstrong.health.message.model.sms.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: zsy
 * @Date: 2024/10/25 10:02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmsResult<T> {
    @ApiModelProperty("0表示操作成功，否则表示操作失败")
    private Integer code;
    @ApiModelProperty("操作成功或失败后的提示信息")
    private String msg;
    @ApiModelProperty("数据内容")
    private T data;
}

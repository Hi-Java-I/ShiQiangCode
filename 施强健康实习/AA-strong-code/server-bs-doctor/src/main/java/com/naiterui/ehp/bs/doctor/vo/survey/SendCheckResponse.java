package com.naiterui.ehp.bs.doctor.vo.survey;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendCheckResponse {
	
	/**
     * 状态码
     * 0：表示正常
     * 其余数值表示出现错误，该值对应ExceptionCode中定义的异常码
     */
    @ApiModelProperty("状态码，0表示正常")
    private int code;

    /**
     * 信息内容
     */
    @ApiModelProperty("错误信息")
    private String msg;

}

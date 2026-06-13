package com.drstrong.health.datasync.constants.domain.model.supervision.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/6/28 14:41
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("桐庐监管平台 公共的返回值")
public class SupervisionCommonResponse implements Serializable {
    private static final long serialVersionUID = -4945433540793986067L;

    public static final Integer SUCCESS = 200;

    @ApiModelProperty("返回代码，200 成功， 非 200 失败")
    private Integer code;

    @ApiModelProperty("错误信息 失败描述")
    private String msg;

    public Boolean checkResponseIsSuccess() {
        return Objects.equals(SUCCESS, code);
    }
}

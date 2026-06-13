package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 路由跳转参数
 * @author szz
 * @date 2023/6/1 10:51
 */
@Data
@ApiModel("路由跳转参数DTO")
public class UrlContentDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("参数名称")
    private String key;

    @ApiModelProperty("参数值")
    private String value;
}

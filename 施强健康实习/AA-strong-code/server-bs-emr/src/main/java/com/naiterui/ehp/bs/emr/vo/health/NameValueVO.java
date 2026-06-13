package com.naiterui.ehp.bs.emr.vo.health;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2022/4/20 17:15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NameValueVO {
    @ApiModelProperty("name")
    private String name;

    @ApiModelProperty("value")
    private String value;
}

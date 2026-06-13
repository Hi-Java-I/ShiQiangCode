package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author guoyongxiang
 * @date 2019-01-12 11:53
 * @since 1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class B2cCityVO extends BaseTree implements Serializable {

    private static final long serialVersionUID = -2503557519215816086L;

    @ApiModelProperty(value = "城市名称")
    private String name;

    @ApiModelProperty(value = "上级城市名称")
    private String parentName;
}

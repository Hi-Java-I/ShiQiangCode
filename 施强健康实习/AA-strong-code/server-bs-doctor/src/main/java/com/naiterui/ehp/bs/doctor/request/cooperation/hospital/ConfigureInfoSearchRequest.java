package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zws
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("合作医院配置详情查询")
public class ConfigureInfoSearchRequest {

    @ApiModelProperty("公众号、医院、科室、医生名称")
    private String searchKey;
}

package com.naiterui.ehp.bs.doctor.reponse.pharmacy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/12/24 15:01
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者端-意向用药搜索结果")
public class IntentionalDrugSearchResponse implements Serializable {
    private static final long serialVersionUID = 703463435773926924L;

    @ApiModelProperty("药品编码,中西药和健康用品为sku 编码;协定方为协定方编码")
    private String skuCode;

    @ApiModelProperty("药品名称")
    private String skuName;
}

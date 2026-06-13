package com.drstrong.health.datasync.model.mall.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/1/29 15:17
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicineClassificationInfoEntity implements Serializable {
    private static final long serialVersionUID = 9157122473421980901L;

    @ApiModelProperty(value = "药品分类id")
    private Long drugClassificationId;

    @ApiModelProperty(value = "药理分类id")
    private Long pharmacologyClassificationId;

    @ApiModelProperty(value = "剂型分类id")
    private Long agentClassificationId;

    @ApiModelProperty(value = "安全分类id")
    private Long securityClassificationId;

    @ApiModelProperty(value = "原料分类id")
    private Long materialsClassificationId;
}

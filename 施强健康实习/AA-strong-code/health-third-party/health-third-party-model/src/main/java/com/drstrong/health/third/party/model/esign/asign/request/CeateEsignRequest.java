package com.drstrong.health.third.party.model.esign.asign.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zkp
 * @since 2022/9/19
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(description = "爱签创建电子签章请求体")
public class CeateEsignRequest implements Serializable {


    private static final long serialVersionUID = 3104781712106084223L;

    @ApiModelProperty("印章编号")
    private String sealCode;

    @ApiModelProperty("唯一识别码（对应签章唯一标识码，account）")
    private String idCard;

    @ApiModelProperty("图片信息")
    private String imagePath;
}

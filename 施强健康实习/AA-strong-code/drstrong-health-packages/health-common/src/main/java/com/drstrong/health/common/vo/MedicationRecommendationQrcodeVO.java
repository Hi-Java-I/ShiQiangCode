package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("用药建议二维码VO类")
public class MedicationRecommendationQrcodeVO {

    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String name;
    @ApiModelProperty("科室")
    private String department;
    @ApiModelProperty("医院")
    private String hospital;
    @ApiModelProperty("头像")
    private String headerImageUrl;
    @ApiModelProperty("展示二维码-内容为普通链接")
    private String qrUrl;
    @ApiModelProperty("内容为小程序图片")
    private String miniQrUrl;
}

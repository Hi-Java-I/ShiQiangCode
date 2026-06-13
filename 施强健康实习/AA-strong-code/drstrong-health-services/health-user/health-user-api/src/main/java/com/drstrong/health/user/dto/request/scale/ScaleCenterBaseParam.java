package com.drstrong.health.user.dto.request.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/13 17:04
 * @ClassName: ScaleCenterBaseParam
 * @Description : 量表中心基本查询参数
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterBaseParam {

    @ApiModelProperty("量表中心ID列表")
    private List<Long> scaleCenterIdList;

    @ApiModelProperty("量表模板ID列表")
    private List<Long> scaleIdList;

    /**
     * @see com.drstrong.health.user.enums.ScaleCenterTypeEnum
     */
    @ApiModelProperty("量表类型")
    private Integer scaleType;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;
}

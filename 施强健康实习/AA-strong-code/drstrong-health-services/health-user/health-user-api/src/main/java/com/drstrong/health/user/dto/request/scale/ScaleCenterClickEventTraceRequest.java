package com.drstrong.health.user.dto.request.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/23 15:50
 * @ClassName: ScaleCenterClickEventTraceRequest
 * @Description : 量表测评点击埋点请求类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterClickEventTraceRequest {

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    /**
     * @see com.drstrong.health.user.enums.ScaleCategoryCodeEnum
     */
    @ApiModelProperty("点击进入来源")
    private String clickSceneSource;

    @ApiModelProperty("点击进入场景，1-介绍页，2-详情页")
    private Integer clickSceneType;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;
}

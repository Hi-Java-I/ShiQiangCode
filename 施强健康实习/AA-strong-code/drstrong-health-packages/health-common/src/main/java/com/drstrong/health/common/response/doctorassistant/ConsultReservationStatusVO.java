package com.drstrong.health.common.response.doctorassistant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/13 16:23
 * @ClassName: ConsultReservationStatusVO
 * @Description : 医生工作台【电话咨询/视频咨询】预约状态VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台【电话咨询/视频咨询】预约状态VO")
public class ConsultReservationStatusVO {

    @ApiModelProperty("预约状态枚举")
    private Integer consultReservationStatus;

    @ApiModelProperty("预约状态枚举文案")
    private String consultReservationStatusStr;

    @ApiModelProperty("电话/视频预约咨询待办数量")
    private Integer consultReservationBacklogCount;
}

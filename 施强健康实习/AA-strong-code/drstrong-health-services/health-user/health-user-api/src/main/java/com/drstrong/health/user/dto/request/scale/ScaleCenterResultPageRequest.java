package com.drstrong.health.user.dto.request.scale;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/24 10:23
 * @ClassName: ScaleCenterResultPageRequest
 * @Description : 量表中心分页查询
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterResultPageRequest extends PageRequestDTO {

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("就诊人ID列表")
    private List<Long> patientProfileIdList;

    @ApiModelProperty("结果状态")
    private List<Integer> statusList;
}

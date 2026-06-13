package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author: wuheng
 * @decription:  排班信息
 * @date: 2024/12/6 15:46
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class DoctorScheduleVO implements Serializable {
    private static final long serialVersionUID = -5104998311732668421L;

    @ApiModelProperty("排班日期")
    private String shiftScheduleDate;
    @ApiModelProperty("星期")
    private String week;
    @ApiModelProperty("上下午信息")
    private List<DoctorScheduleSurplusCountVO> doctorScheduleSurplusCountVOS;


}

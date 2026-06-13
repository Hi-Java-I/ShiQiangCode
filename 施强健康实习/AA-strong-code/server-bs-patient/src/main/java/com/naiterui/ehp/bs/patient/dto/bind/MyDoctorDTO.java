package com.naiterui.ehp.bs.patient.dto.bind;

import com.naiterui.common.repository.page.PageParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/3/17 10:39
 */
@Data
public class MyDoctorDTO extends PageParamVO implements Serializable {

    @ApiModelProperty(value = "优先展示的医生id")
    private List<Long> ucDoctorIds;

}

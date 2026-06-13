package com.naiterui.ehp.bs.patient.vo.requestparam;

import com.naiterui.common.repository.page.PageParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class DoctorTeamParam extends PageParamVO implements Serializable {

    @NotNull(message = "团队id不能为空")
    @ApiModelProperty(value = "团队id")
    private Long teamId;

}

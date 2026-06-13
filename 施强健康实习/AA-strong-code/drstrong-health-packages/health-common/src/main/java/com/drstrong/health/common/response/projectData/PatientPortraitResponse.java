package com.drstrong.health.common.response.projectData;

import com.drstrong.health.common.vo.projectData.PortraitVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientPortraitResponse {

    @ApiModelProperty("年龄分布")
    private List<PortraitVO> agePortraits;

    @ApiModelProperty("性别分布")
    private List<PortraitVO> genderPortraits;

    @ApiModelProperty("城市分布")
    private List<PortraitVO> cityPortraits;
}

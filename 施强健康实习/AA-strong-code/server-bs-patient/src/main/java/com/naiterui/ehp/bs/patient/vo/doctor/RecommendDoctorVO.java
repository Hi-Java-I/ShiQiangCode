package com.naiterui.ehp.bs.patient.vo.doctor;


import com.naiterui.common.repository.page.PageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class RecommendDoctorVO implements Serializable {

    @ApiModelProperty("医生分页列表")
    private PageVO<DoctorVO> doctorPage;

    @ApiModelProperty("显示导诊群入口")
    private Boolean showGuideGroupEntrance;

    @ApiModelProperty("导诊群ID")
    private String guideGroupId;
}

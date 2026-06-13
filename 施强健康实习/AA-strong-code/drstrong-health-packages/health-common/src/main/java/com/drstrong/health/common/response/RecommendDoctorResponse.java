package com.drstrong.health.common.response;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.DoctorDetailVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class RecommendDoctorResponse implements Serializable {

    @ApiModelProperty("医生分页列表")
    private PageResult<DoctorDetailVO> doctorPage;

    @ApiModelProperty("显示导诊群入口")
    private Boolean showGuideGroupEntrance;

    @ApiModelProperty("导诊群ID")
    private String guideGroupId;
}

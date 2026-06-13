package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataAnalyseDataCompeteResp {

    @ApiModelProperty("基本信息")
    private Long baseInfoNum = 0L;
    @ApiModelProperty("病史信息")
    private Long historyCustomNum = 0L;
    @ApiModelProperty("生活方式")
    private Long lifeStyleRecordNum = 0L;
    @ApiModelProperty("线下病历")
    private Long offlineCaseNum = 0L;
    @ApiModelProperty("检查表单")
    private Long checkListNum = 0L;

}

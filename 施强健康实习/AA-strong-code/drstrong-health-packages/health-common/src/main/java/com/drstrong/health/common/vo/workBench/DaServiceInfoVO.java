package com.drstrong.health.common.vo.workBench;

import com.drstrong.health.common.model.PageResult;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zzw
 */
@Data
@ApiModel("医助服务数据")
public class DaServiceInfoVO {

    @ApiModelProperty("医助服务人次(含聊天)")
    private Integer daServiceChatCnt;

    @ApiModelProperty("BD服务医生人次")
    private Integer bdServiceDoctorCnt;

    @ApiModelProperty("BD服务患者人次")
    private Integer bdServicePatientCnt;

    @ApiModelProperty("健管服务医生人次")
    private Integer daServiceDoctorCnt;

    @ApiModelProperty("健管服务患者人次")
    private Integer daServicePatientCnt;

    @ApiModelProperty("医生分页")
    private PageResult<DaServiceDoctorInfoVO> doctorDataList;

}

package com.drstrong.health.common.vo.cure;

import com.drstrong.health.common.vo.UniteStatusVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class PatientClaimPrescriptionVO {

    public static final Integer PATIENT_CLAIM_STATUS_NONE= 0;
    public static final Integer PATIENT_CLAIM_STATUS_WAIT_AUDIT= 1;
    public static final Integer PATIENT_CLAIM_STATUS_DEALING= 2;
    public static final Integer PATIENT_CLAIM_STATUS_DONE= 3;

    @ApiModelProperty("查看联合处方详情检查")
    private UniteStatusVO uniteStatusVO;

    @ApiModelProperty("认领状态：0-未处理 1-待处方审核通过后处理 2-处方审核已通过 处理中 3-处方认领及完善信息处理失败 4-处方认领及完善信息处理成功")
    private Integer patientClaimStatus;

    @ApiModelProperty("最终修改结果")
    private Boolean resultFlag;

}

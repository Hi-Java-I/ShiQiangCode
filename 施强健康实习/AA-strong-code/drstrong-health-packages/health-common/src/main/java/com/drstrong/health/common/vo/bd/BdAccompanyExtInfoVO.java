package com.drstrong.health.common.vo.bd;

import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordDTO;
import com.drstrong.health.common.request.bd.BdUserRemarkUpdateRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liuyi
 */
@Data
public class BdAccompanyExtInfoVO {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("用户ID 关联bd_accompany_patients_record主键")
    private Long tempUserId;

    @ApiModelProperty("扩展信息类型 1地址信息 2诊疗记录信息 3协同备注信息")
    private Integer extInfoType;

    @ApiModelProperty("扩展信息Json")
    private Object extInfoJson;

    @ApiModelProperty("是否同步 0未同步 1已同步")
    private Integer isSync;

    @ApiModelProperty("地址信息")
    private BdShippingInfoParamVO shippingInfoParamVO;

    @ApiModelProperty("协同备注信息")
    private BdUserRemarkUpdateRequest synergyRemark;

    @ApiModelProperty("诊疗记录信息")
    private BdSupplementMedicalRecordDTO supplementMedicalRecordDTO;
}

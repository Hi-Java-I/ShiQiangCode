package com.drstrong.health.common.request.combination;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author Zan
 * @Create 2024/12/31 16:47
 * @ClassName: QueryCombinationPrescriptionRequest
 * @Description : 分页查询组合方Request类
 */
@Data
@ApiModel("分页查询组合方Request类")
public class QueryCombinationPrescriptionRequest extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("组合方ID")
    private String id;

    @ApiModelProperty("诊断/证型名称")
    private String diagnosisName;

    @ApiModelProperty("推荐方类型")
    private Integer combinationType;

    @ApiModelProperty("推荐方名称")
    private String combinationName;

    @ApiModelProperty("互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty("是否包含协定方")
    private Boolean containsPrescription;

    @ApiModelProperty("有效状态，0：无效，1：有效")
    private Integer efficientStatus;

    @ApiModelProperty("使用状态：0 未使用 1 使用")
    private Integer useState;

}

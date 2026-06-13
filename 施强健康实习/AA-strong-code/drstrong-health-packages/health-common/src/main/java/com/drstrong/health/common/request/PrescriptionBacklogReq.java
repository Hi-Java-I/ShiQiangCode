package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description PrescriptionBacklogReq
 * @since 2025/5/6
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台【续方/预病历】待办请求对象")
public class PrescriptionBacklogReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("待办状态(0:待处理,1:已处理,2:失效)")
    private Integer backlogStatus;

    @ApiModelProperty("医生UCID")
    private Long doctorUcId;

    @ApiModelProperty("0-创建时间倒序,1-创建时间正序,2-失效时间倒序,3-失效时间正序")
    private Integer sortType = QueryDoctorBacklogReq.SORTBY_CREATETIME_DESC;

    @ApiModelProperty("待办类型")
    private Integer businessType;

    @ApiModelProperty("患者名搜索key")
    private String patientSearchKey;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    @ApiModelProperty("就诊人IDs")
    private List<Long> patientProfileIds;

}

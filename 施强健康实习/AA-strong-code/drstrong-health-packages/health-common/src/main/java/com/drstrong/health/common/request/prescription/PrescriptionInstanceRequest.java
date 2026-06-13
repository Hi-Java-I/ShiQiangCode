package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.vo.PageParamsVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 处方实例查询request
 *
 * @author zhangzhenwu
 * @since 2023-12-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionInstanceRequest extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 6678307298717462694L;

    /**
     * 查询类型
     */
    @ApiModelProperty("处方实例类型,1线上处方 2线下处方 3健康辅助方")
    private Integer searchType;

    /**
     * 医生id
     */
    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    /**
     * 医生id
     */
    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;

    /**
     * 创建开始时间
     */
    @ApiModelProperty("创建开始时间")
    private Date createdAtStartTime;

    /**
     * 创建结束时间
     */
    @ApiModelProperty("创建结束时间")
    private Date createdAtEndTime;

    @ApiModelProperty("处方编号列表")
    private List<String> serialNumbers;

}
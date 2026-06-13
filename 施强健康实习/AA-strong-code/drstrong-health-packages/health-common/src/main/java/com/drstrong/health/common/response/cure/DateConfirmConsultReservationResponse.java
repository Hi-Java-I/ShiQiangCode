package com.drstrong.health.common.response.cure;


import com.drstrong.health.common.vo.DoctorInfoVO;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问诊预约单信息 响应值")
public class DateConfirmConsultReservationResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date date;

    @ApiModelProperty("已确认咨询")
    private List<ConsultReservationConfirmedResponse> consultReservations;

}

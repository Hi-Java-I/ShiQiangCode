package com.drstrong.health.common.vo.cure;

import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InitConsultReservationInfoVO {

    @ApiModelProperty("医患图文咨询费")
    private List<CureConsultFeeResponse> cureConsultFee;

    @ApiModelProperty("今日")
    private ReservationTimeVO today;

    @ApiModelProperty("明日")
    private ReservationTimeVO tomorrow;

    @ApiModelProperty("咨询类型")
    private Integer consultType;
}

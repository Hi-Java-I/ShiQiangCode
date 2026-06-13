package com.drstrong.health.cure.vo.ef;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel
public class EvaluationScoreVO {

    private double score;

    private BigDecimal percent;

    private String percentString;

    private Long ucDoctorId;

    private Long doctorId;
}

package com.naiterui.ehp.bs.recommend.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/7/22
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddCartRecomVO {

    public static final Integer WEST_TYPE = 1;
    public static final Integer CHINESE_TYPE = 2;
    public static final Integer HEALTH_TYPE = 3;
    public static final Integer AGREEMENT_PRESCRIPTION = 21;


    /**
     * 处方、辅助方 id
     */
    private Long id;

    private Long patientId;
    
    private Integer agencyId;

    private Long doctorId;

    /**
     * 类型：1-西药 2-中药 3-辅助方
     */
    private Integer type;

    /**
     * 详情
     */
    private List<AddCartDetailVO> details;

    private Long ucPatientId;

    private Long ucDoctorId;

}

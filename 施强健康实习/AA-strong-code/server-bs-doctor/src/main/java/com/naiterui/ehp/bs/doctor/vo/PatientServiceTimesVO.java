package com.naiterui.ehp.bs.doctor.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: PatientServiceTimesVO
 * @Author:fant
 * @Description: 患者服务次数vo
 * @Date:Create in 17:22 2022/6/21
 * @version: 患者管理一期
 */
@Data
public class PatientServiceTimesVO implements Serializable {
    private static final long serialVersionUID = 6912818985763563671L;

    private Integer serviceTotalCnt;
}

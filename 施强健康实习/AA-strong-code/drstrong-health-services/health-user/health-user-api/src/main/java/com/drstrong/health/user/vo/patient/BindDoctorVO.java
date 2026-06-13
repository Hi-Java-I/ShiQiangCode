package com.drstrong.health.user.vo.patient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 患者绑定医生参数
 * @author: zkp
 * @date: 2021/10/16
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BindDoctorVO {

    private Long ucUserId;

    private String unionId;

    private String openId;


    private Long doctorId;

    private Long ucDoctorId;

    private Integer bindSource;

    private String remarks;

    private Boolean isScanCallbackFlag;

}

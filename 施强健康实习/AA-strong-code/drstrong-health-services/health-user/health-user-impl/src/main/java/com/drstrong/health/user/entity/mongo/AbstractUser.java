package com.drstrong.health.user.entity.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;

/**
 * @author Mars
 * @description 通用用户
 * @createDate 2021/10/14 15:22
 */
@Data
public class AbstractUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 用户中心的患者用户id
     */
    private Long ucPatientId;

    /**
     * 用户中心的患者用户id
     */
    private Long ucDoctorId;
}

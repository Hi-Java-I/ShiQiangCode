package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/22
 * Time: 15:36
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CockpitCommonRequest implements Serializable {

    /**
     * 医院 id
     */
    private Long hospitalId;

    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private Long doctorId;
}



package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 19:54
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CooperateConfigRequest implements Serializable {

    /**
     * 配置id
     */
    private Long configId;

    /**
     * 科室id(仅为科室合作时，该字段需要赋值)
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private List<Long> noSelectedDoctorIdList;

    /**
     * 合作时间
     */
    private String cooperationDate;

}


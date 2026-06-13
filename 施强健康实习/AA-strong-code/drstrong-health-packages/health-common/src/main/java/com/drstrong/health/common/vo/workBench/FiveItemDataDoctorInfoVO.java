package com.drstrong.health.common.vo.workBench;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class FiveItemDataDoctorInfoVO {

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生用户中心Id
     */
    private Long ucDoctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 医生科室
     */
    private String deptName;

    /**
     * 医生医院
     */
    private String hospitalName;

    /**
     * 模式二
     */
    private Boolean modeTwo;
}

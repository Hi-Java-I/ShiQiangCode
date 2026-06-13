package com.naiterui.ehp.bs.doctor.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/9 14:33
 */
@Data
public class HospitalDoctorDTO {

    private Long hospitalId;

    private String subBranchId;

    private List<DetailDTO> doctorDetails;

    @Data
    public static class DetailDTO {
        private String hospitalDeptId;
        private String hospitalDoctorId;
    }

}

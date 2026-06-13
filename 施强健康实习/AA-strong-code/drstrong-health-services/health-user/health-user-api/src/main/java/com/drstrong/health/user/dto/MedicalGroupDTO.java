package com.drstrong.health.user.dto;

import lombok.Data;

import java.util.List;
@Data
public class MedicalGroupDTO {
    private String groupName;
    private String groupSubTitle;
    private List<MedicalGroupHospitalDTO> hospitals;
}

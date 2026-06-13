package com.drstrong.health.user.dto;

import lombok.Data;

@Data
public class MedicalGroupHospitalDTO {
    private Long id;
    private String name;
    private String imageUrl;
    private String configPath;
}

package com.naiterui.ehp.bs.doctor.request;

import com.drstrong.health.common.model.PageRequestDTO;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/7 14:31
 */
@Data
public class CmsHospitalQuery extends PageRequestDTO {
    private String name;
}
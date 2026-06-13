package com.naiterui.ehp.bs.doctor.request.cockpit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
/**
 * @author Gao Linhua
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MapIndicator {
    /**
     * 患者来源数
     */
    private List<PlatFrom> platformPatientFrom;
    /**
     *医生来源数
     */
    private List<PlatFrom> platformDoctorFrom;
}

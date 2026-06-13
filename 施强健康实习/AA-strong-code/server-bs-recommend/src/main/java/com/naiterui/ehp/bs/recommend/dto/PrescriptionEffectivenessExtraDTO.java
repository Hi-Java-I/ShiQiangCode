package com.naiterui.ehp.bs.recommend.dto;

import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectivenessExtra;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PrescriptionEffectivenessExtraDTO extends PrescriptionEffectivenessExtra {

    private String tmpParentSn;
}

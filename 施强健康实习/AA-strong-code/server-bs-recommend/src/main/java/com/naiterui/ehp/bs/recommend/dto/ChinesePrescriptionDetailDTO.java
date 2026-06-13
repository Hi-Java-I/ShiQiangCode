package com.naiterui.ehp.bs.recommend.dto;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChinesePrescriptionDetailDTO {

    private List<MedicineDetail> medicineDetails;

    private Summation summation;

    private BigDecimal prescriptionAmount;
}

package com.naiterui.ehp.bs.doctor.vo;

import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/1 11:39
 * @ClassName: HabitualMedicationVO
 * @Description : 习惯用药VO类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HabitualMedicationVO {

    /**
     * {@link AirPharmacyMedicineTypeEnum}
     */
    @ApiModelProperty("药品类型(AirPharmacyMedicineTypeEnum)")
    private Integer medicineType;

    @ApiModelProperty("中西药品List")
    private PageResult<ProductListInfoVO> westernMedicineList;

    @ApiModelProperty("健康药品List")
    private PageResult<ProductListInfoVO> healthMedicineList;

    @ApiModelProperty("协定方List")
    private PageResult<ProtocolPrescriptionVO> protocolPrescriptionList;
}

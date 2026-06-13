package com.naiterui.ehp.bs.doctor.reponse.pharmacy;

import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.recom.CommonPrescriptionVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.recom.RecommendedPrescriptionVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.naiterui.common.repository.page.PageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class SimpleAggregateSearchResponse implements Serializable {

    private static final long serialVersionUID = 8872769295438643429L;

    /**
     * {@link AirPharmacyMedicineTypeEnum}
     */
    @ApiModelProperty("药品类型(AirPharmacyMedicineTypeEnum)")
    private Integer medicineType;

    @ApiModelProperty("中西药品")
    private PageVO<ProductListInfoVO> westernMedicine;

    @ApiModelProperty("健康药品")
    private PageVO<ProductListInfoVO> healthMedicine;

    @ApiModelProperty("协定方")
    private PageVO<ProtocolPrescriptionVO> protocolPrescription;

    @ApiModelProperty("推荐处方")
    private PageVO<RecommendedPrescriptionVO> recommendedPrescription;

    @ApiModelProperty("常用方")
    private CommonPrescriptionVO commonPrescription;

    @ApiModelProperty("相似药品")
    private PageVO<ProductListInfoVO> similarMedicine;

    @ApiModelProperty("中西药和健康药品")
    private PageResult<ProductListInfoVO> westernAndHealthMedicine;
}

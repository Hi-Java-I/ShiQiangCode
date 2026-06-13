package com.naiterui.ehp.bs.doctor.reponse.pharmacy;

import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.naiterui.common.repository.page.PageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SimilarOrOtherMedicineResponse {
    @ApiModelProperty("中西药或者健康药品分页对象")
    PageVO<ProductListInfoVO> otherMedicine;
    @ApiModelProperty("相似药品分页对象")
    PageVO<ProductListInfoVO> similarMedicine;
}

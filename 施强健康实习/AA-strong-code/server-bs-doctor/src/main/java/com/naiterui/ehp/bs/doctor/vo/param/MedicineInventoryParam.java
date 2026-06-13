package com.naiterui.ehp.bs.doctor.vo.param;

import com.naiterui.common.repository.page.PageParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description MedicineInventoryParam
 * @since 2023/11/14
 */
@Data
public class MedicineInventoryParam extends PageParamVO implements Serializable {

    private static final long serialVersionUID = -4607704502933087332L;

    @ApiModelProperty(value = "医生ID", required = true, dataType = "long")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID", dataType = "long")
    private Long patientId;

    @Size(min = 1,message = "药品信息不能为空")
    private List<MedicineInfo> medicineInfoList;

    @Data
    public static class MedicineInfo implements Serializable {

        private static final long serialVersionUID = -4607704502933087332L;

        private Long skuId;

        private Integer quantity;
    }
}

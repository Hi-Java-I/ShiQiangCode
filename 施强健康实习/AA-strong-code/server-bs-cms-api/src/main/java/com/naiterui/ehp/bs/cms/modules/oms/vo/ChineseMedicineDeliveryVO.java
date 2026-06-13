package com.naiterui.ehp.bs.cms.modules.oms.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author Mars
 * @description 中药处方物流信息
 * @createDate 2022/5/5 16:38
 */
@ApiModel("中药处方物流信息")
@Data
public class ChineseMedicineDeliveryVO {

    @NotNull(message = "处方id/订单号不能为空")
    @Length(max = 60, message = "处方id/订单号过长")
    private String noteId;

    @NotBlank(message = "快递单号不能为空")
    @Length(max = 60, message = "快递单号过长")
    private String deliveryId;

    @NotBlank(message = "物流公司编码不能为空")
    @Length(max = 20, message = "物流公司编码过长")
    @ApiModelProperty("物流公司编码")
    private String expressCompany;

}

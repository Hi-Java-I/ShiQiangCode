/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.instance;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 *
 * @author zhangzhenwu
 * @since
 */
@Builder
@Data
public class PrescriptionInstanceVO {

    /**
     * 处方实例ID
     */
    @ApiModelProperty(value = "处方实例ID")
    private Long recomId;

    @ApiModelProperty(value = "病历id")
    private String recordId;

    @ApiModelProperty(value = "处方笺流水号")
    private String serialNumber;

    @ApiModelProperty(value = "是否更新备注名")
    private Boolean changedRemarkName;

    /**
     * 电子签名签署单号
     *
     * @deprecated 更换电子签名厂商，废弃签署单号，使用签署也链接 {@link eSginLink}
     */
    @ApiModelProperty(value = "电子签名签署单号")
    @Deprecated
    private List<String> eSignSerial;

    @ApiModelProperty(value = "爱签签署链接")
    private String eSignLink;

    @ApiModelProperty(value = "0:未授权免签,1:已授权免签")
    private Integer authorizeSign;

}

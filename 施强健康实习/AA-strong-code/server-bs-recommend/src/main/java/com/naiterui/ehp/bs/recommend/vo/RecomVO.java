/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.util.List;
import java.util.Map;

import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.bo.CombinationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.vo.combination.SaveVirtualCombinationVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModelProperty;
import lombok.NoArgsConstructor;

/**
 * 推荐用药返回VO
 * @author guoyongxiang
 * @since 2.9.0
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecomVO {

    /** 推荐ID */
    @ApiModelProperty(value = "推荐ID")
    private Long recomId;

    @ApiModelProperty(value = "病历id")
    private String recordId;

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

    /**
     * 电子签名页链接地址
     */
    private String eSignLink;

    @ApiModelProperty(value = "0:未授权免签,1:已授权免签")
    private Integer authorizeSign;

    @ApiModelProperty(value = "联合处方开具BO")
    private CombinationPrescriptionBO combinationPrescription;

    @ApiModelProperty(value = "处方父实例编号")
    private String parentInstanceSn;

    @ApiModelProperty(value = "子实例ID（dr_medication_recom主键）")
    private List<Long> recommendIds;

    @ApiModelProperty(value = "待处理预病历")
    private PendingProcessingAmrVO pendingProcessingAmrVO;

    @ApiModelProperty(value = "虚拟推荐方关联列表")
    private List<SaveVirtualCombinationVO> associateVirtualCombinationList;

}

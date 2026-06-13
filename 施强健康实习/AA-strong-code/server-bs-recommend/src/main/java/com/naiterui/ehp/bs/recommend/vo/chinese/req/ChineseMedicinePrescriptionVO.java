package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "确认中医处方对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicinePrescriptionVO implements Serializable {

    @ApiModelProperty(value = "医生ID")
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @ApiModelProperty(value = "处方ID")
    @NotNull(message = "处方ID不能为空")
    private Long recomId;
    @ApiModelProperty(value = "是否强制推荐")
    @NotNull(message = "是否强制推荐不能为空")
    private Boolean force;
    @ApiModelProperty(value = "问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "处方实例对象")
    private MedicationRecom medicationRecom;

    @ApiModelProperty(value = "医生免签授权状态")
    private Integer authorizeSign;

    @ApiModelProperty(value = "内部发送使用", hidden = true)
    private Boolean combinationSend;

    @ApiModelProperty("外部组合发送")
    private Boolean externalCombinationSend;

    @ApiModelProperty("有效期")
    private Date expireAt;

    @ApiModelProperty(value = "发送需要等待审核时间", hidden = true)
    private Boolean noNeedAudit;

    @ApiModelProperty(value = "是否为自动续方")
    private Boolean autoRequire = Boolean.FALSE;

}

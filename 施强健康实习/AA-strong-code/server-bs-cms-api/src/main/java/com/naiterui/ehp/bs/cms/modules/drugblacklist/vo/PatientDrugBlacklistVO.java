package com.naiterui.ehp.bs.cms.modules.drugblacklist.vo;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklist;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklistItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zws
 */
@Data
@Accessors(chain = true)
public class PatientDrugBlacklistVO {
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者实名")
    private String patientRealName;

    @ApiModelProperty("患者昵称")
    private String patientNickName;

    @ApiModelProperty("状态：0关闭 1开启")
    private Integer status;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("黑名单药品列表")
    private List<PatientDrugBlacklistItemVO> patientDrugBlacklistItemVOList;

    /**
     * 填充药品黑名单简单信息
     */
    public PatientDrugBlacklistVO fillByPatientDrugBlacklist(PatientDrugBlacklist patientDrugBlacklist) {
        if (Objects.nonNull(patientDrugBlacklist)) {
            this.setId(patientDrugBlacklist.getId())
                    .setPatientId(patientDrugBlacklist.getPatientId())
                    .setUcPatientId(patientDrugBlacklist.getUcPatientId())
                    .setStatus(patientDrugBlacklist.getStatus())
                    .setCreatedAt(patientDrugBlacklist.getCreatedAt());
        }
        return this;
    }

    /**
     * 填充黑名单药品
     */
    public PatientDrugBlacklistVO fillByPatientDrugBlacklistItem(List<PatientDrugBlacklistItem> patientDrugBlacklistItemList) {
        if (CollUtil.isNotEmpty(patientDrugBlacklistItemList)) {
            List<PatientDrugBlacklistItemVO> patientDrugBlacklistItemVoList = patientDrugBlacklistItemList.stream().map(x -> new PatientDrugBlacklistItemVO()
                    .setId(x.getId())
                    .setProductId(x.getProductId())
                    .setProductNumber(x.getProductNumber())
                    .setProductName(x.getProductName())
                    .setProductCommonName(x.getProductCommonName())
                    .setDrugType(x.getDrugType())
            ).collect(Collectors.toList());
            this.setPatientDrugBlacklistItemVOList(patientDrugBlacklistItemVoList);
        }
        return this;
    }

    /**
     * 填充患者信息
     */
    public PatientDrugBlacklistVO fillByPatient(PatientVO patientVo) {
        if (Objects.nonNull(patientVo)) {
            this.setPatientRealName(patientVo.getName())
                    .setPatientNickName(patientVo.getNickName());
        }
        return this;
    }
}

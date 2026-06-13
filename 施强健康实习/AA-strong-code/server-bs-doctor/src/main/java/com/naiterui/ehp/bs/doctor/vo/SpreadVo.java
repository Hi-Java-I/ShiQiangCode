package com.naiterui.ehp.bs.doctor.vo;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.beans.BeanUtils;

import lombok.Data;

import java.util.List;

@Data
public class SpreadVo extends SpreadBaseVo {

    private static final long serialVersionUID = -1142661322965070993L;
    //患者推广
    private SpreadPatientVo spreadPatient;
    //医生推广
    private SpreadDoctorVo spreadDoctor;
    //app患者分享
    private String spreadDrUrl;
    //app医生推广分享
    private String spreadPtUrl;

    /**
     * 是否为 合作医院\科室
     */
    private Boolean cooperativeHospitalMark;

    @ApiModelProperty("医生合作信息")
    private List<DoctorCooperationInfoResponse> cooperationInfoResponses;

    private String cooperationName;

    public String getCooperationName() {
        return CollectionUtil.isEmpty(cooperationInfoResponses) ? StrUtil.EMPTY : cooperationInfoResponses.get(0).getCooperationName() + "互联网合作医院";
    }

    public void copyBasePro(SpreadBaseVo base) {
        BeanUtils.copyProperties(base, this);
    }
}

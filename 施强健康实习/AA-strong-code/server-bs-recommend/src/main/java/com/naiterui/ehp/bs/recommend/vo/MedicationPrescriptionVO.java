package com.naiterui.ehp.bs.recommend.vo;

import java.util.List;

import com.naiterui.ehp.bp.support.bean.annotation.Fen2Yuan;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionVO;

import com.naiterui.ehp.bs.recommend.vo.recom.res.RecomDiagnosisVO;
import io.swagger.annotations.ApiModelProperty;

/**
 * 药品+处方笺信息
 *
 * @author wangchuan
 * @Date 2017年8月1日
 * @since V2.9.0
 */
public class MedicationPrescriptionVO {
    /**
     * 药品信息
     */
    @ApiModelProperty(value = "药品信息")
    private List<MedicationBoxWithUsageVO> medicationList;

    /**
     * 处方笺初始化信息
     */
    @ApiModelProperty(value = "处方笺初始化信息")
    private PrescriptionVO prescription;

    /**
     * 处方价格
     */
    @ApiModelProperty(value = "处方价格")
    private Integer totalPrice;

    /**
     * 诊断信息，多个诊断拼接
     */
    @ApiModelProperty(value = "诊断信息，仅用于显示")
    private String diagnoseShow;

    /**
     * 诊断信息
     */
    @ApiModelProperty(value = "诊断名信息")
    private List<String> diagnosis;

    @ApiModelProperty(value = "诊断信息列表")
    private List<RecomDiagnosisVO> diagnosisList;

    @ApiModelProperty(value = "智能处方优化，诊断信息列表，添加了诊断备注")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    /**
     * 自动清除非标准诊断提示
     */
    @ApiModelProperty(value = "自动清除非标准诊断提示")
    private String diagnoseDeleteTip;

    public List<DiagnosisRecomVO> getDiagnosisInfoList() {
        return diagnosisInfoList;
    }

    public void setDiagnosisInfoList(List<DiagnosisRecomVO> diagnosisInfoList) {
        this.diagnosisInfoList = diagnosisInfoList;
    }

    public List<MedicationBoxWithUsageVO> getMedicationList() {
        return medicationList;
    }

    public void setMedicationList(List<MedicationBoxWithUsageVO> medicationList) {
        this.medicationList = medicationList;
    }

    public PrescriptionVO getPrescription() {
        return prescription;
    }

    public void setPrescription(PrescriptionVO prescription) {
        this.prescription = prescription;
    }

    public Integer getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Integer totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getDiagnoseShow() {
        return diagnoseShow;
    }

    public List<String> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnoseShow(String diagnoseShow) {
        this.diagnoseShow = diagnoseShow;
    }

    public void setDiagnosis(List<String> diagnosis) {
        this.diagnosis = diagnosis;
    }


    public String getDiagnoseDeleteTip() {
        return diagnoseDeleteTip;
    }

    public void setDiagnoseDeleteTip(String diagnoseDeleteTip) {
        this.diagnoseDeleteTip = diagnoseDeleteTip;
    }

    public List<RecomDiagnosisVO> getDiagnosisList() {
        return diagnosisList;
    }

    public void setDiagnosisList(List<RecomDiagnosisVO> diagnosisList) {
        this.diagnosisList = diagnosisList;
    }

    @Override
    public String toString() {
        return "MedicationPrescriptionVO{" +
                "medicationList=" + medicationList +
                ", prescription=" + prescription +
                ", totalPrice='" + totalPrice + '\'' +
                ", diagnoseShow='" + diagnoseShow + '\'' +
                ", diagnosis=" + diagnosis +
                ", diagnoseDeleteTip='" + diagnoseDeleteTip + '\'' +
                '}';
    }
}

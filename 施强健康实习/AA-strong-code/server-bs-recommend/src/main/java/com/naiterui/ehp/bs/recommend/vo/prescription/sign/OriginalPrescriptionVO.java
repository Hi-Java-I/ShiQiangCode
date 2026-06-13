/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 调用ODC生成原始处方单信息
 * @author Ldl 
 * @since 1.0.0
 */
public class OriginalPrescriptionVO {

    private String auditor;
    @JsonProperty("main_code")
    private String mainCode;
    @JsonProperty("chronic_info")
    private String illnessTips;// 药方提示

    @JsonProperty("prescription_results")
    public List<OriginalPrescriptionDetail> prescriptionResults;// 药方明细

    public static class OriginalPrescriptionDetail {
        private String code;// 处方单编码
        private String url;// 药方文件地址


        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public String getAuditor() {
        return auditor;
    }

    public void setAuditor(String auditor) {
        this.auditor = auditor;
    }

    public String getMainCode() {
        return mainCode;
    }

    public void setMainCode(String mainCode) {
        this.mainCode = mainCode;
    }

    public String getIllnessTips() {
        return illnessTips;
    }

    public void setIllnessTips(String illnessTips) {
        this.illnessTips = illnessTips;
    }

    public List<OriginalPrescriptionDetail> getPrescriptionResults() {
        return prescriptionResults;
    }

    public void setPrescriptionResults(List<OriginalPrescriptionDetail> prescriptionResults) {
        this.prescriptionResults = prescriptionResults;
    }

}

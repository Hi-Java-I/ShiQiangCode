package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDetail  extends BaseNotice{

    /**
     * 医生id
     */
    private String doctorId;

    /**
     * 患者Id
     */
    private String patientId;


    /**
     * 时间
     */
    private String time;

    /**
     * 医院名称
     * @return
     */
    private String hospitalName;

    /**
     * 患者名称
     * @return
     */
    private String userName;

    @Override
    public String getTemplateLabel() {
        return "DOCTOR_DETAIL";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("doctorId", this.getDoctorId());
        formatMap.put("patientId", this.getPatientId());
        formatMap.put("hospitalName", this.getHospitalName());
        formatMap.put("time", this.getTime());
        formatMap.put("userName", this.getUserName());
        super.formatData(contentList, formatMap);
    }
}

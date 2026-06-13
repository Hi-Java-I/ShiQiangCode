package com.naiterui.ehp.bs.doctor.reponse.bigData;

import com.naiterui.ehp.bs.doctor.bo.DoctorConsultationBO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("大数据-医生出诊累积数据")
public class BigDataDoctorConsultationResponse implements Serializable {

    /**
     * 是否调用成功
     */
    public boolean success;

    /**
     * 返回的数据集合
     */
    private List<DoctorConsultationBO> data;
}

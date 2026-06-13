package com.naiterui.ehp.bs.doctor.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * @author chengliangliang
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorConsultationBO implements Serializable {

    /**
     * 医生id
     */
    private Long doctor_id;

    /**
     *  处方数
     */
    private Integer recom_cnt;

    /**
     * 扫码数
     */
    private Integer scan_cnt;

    /**
     * 有效扫码数
     */
    private Integer valid_scan_cnt;

    /**
     * 出诊天数
     */
    private String date_cnt;

    /**
     * 医生名称
     */
    private String doctor_name;

    /**
     * 出诊数量
     */
    private Integer consult_cnt;

    /**
     * 销售额
     */
    private String sales;
}

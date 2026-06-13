package com.naiterui.ehp.bs.doctor.vo.record;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/2/25 12:59
 * @since 1.0.0
 */
@Data
@Component
//@PropertySource(value = "classpath:config/${spring.profiles.active}/supervise-hn.properties", encoding = "UTF-8")
public class RecordHospitalVO {

    @Value("${his_id}")
    private String hisId;

    @Value("${uname}")
    private String uname;

    @Value("${upass}")
    private String upass;

    @Value("${api_host}")
    private String apiHost;

    @Value("${org_code}")
    private String orgCode;

    @Value("${org_name}")
    private String orgName;

    @Value("${org_reg_no}")
    private String orgRegNo;

    @Value("${org_address}")
    private String orgAddress;

    @Value("${org_postal_code}")
    private String orgPostalCode;

    @Value("${org_tel}")
    private String orgTel;

}

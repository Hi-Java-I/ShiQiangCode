package com.naiterui.ehp.bs.emr.service;


import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.emr.dto.HealthInfoDTO;
import com.naiterui.ehp.bs.emr.service.impl.PhrHealthInfoServiceImpl;
import com.naiterui.ehp.bs.emr.vo.health.HealthInfoVO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;

@RunWith(MockitoJUnitRunner.class)
public class IPhrHealthInfoServiceTest {

    @Autowired
    IPhrHealthInfoService
            phrHealthInfoService;

    @Test
    public void getPatientHealthInfoDetail(){
        Long id = 6023927L;
        CommonResponse<HealthInfoVO> patientHealthInfoDetail = phrHealthInfoService.getPatientHealthInfoDetail(id);
        System.out.println(patientHealthInfoDetail);
    }
}

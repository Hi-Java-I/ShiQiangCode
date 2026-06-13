package com.drstrong.health.user.service.activity.bindStrategy;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import com.drstrong.health.user.dto.DoctorOperationResultDTO;
import com.drstrong.health.user.remote.CMSRemotePlus;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@RunWith(SpringRunner.class)
@Slf4j
public class HuiYiDaoStrategyTest {

    @Resource
    private TaxStatusRemoteApi taxStatusRemoteApi;
    @Resource
    private CMSRemotePlus cmsRemotePlus;

    @Test
    public void cmsBindDoctor() {

        List<Long> addedDoctorIds = Arrays.asList(6318019L,6318016L);
//        Result<List<DoctorVO>> listResult = doctorService.selectByUcUserIds(addedDoctorIds);
//        Result<List<TaxStatusResponse>> listResult1 = taxStatusRemoteApi.selectByUcUserIdsAndAgencyId(addedDoctorIds, 2);



    }


    @Test
    public void selectByUcUserIdsAndAgencyId() {
        List<Long> addedDoctorIds = Arrays.asList(1003205L,1003206L);
        List<DoctorDetailsVO> doctorDetailsVOS = cmsRemotePlus.details(addedDoctorIds);
    }
}
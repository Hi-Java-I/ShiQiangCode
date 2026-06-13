package com.naiterui.ehp.bs.doctor.service.newfivedata.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.request.newfivedata.DaServiceRequest;
import com.drstrong.health.common.request.newfivedata.MyDataDoctorRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentDataRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentRequest;
import com.drstrong.health.common.response.newfivedata.DaServiceDetailInfoResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorByConfigResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.workBench.ReconsultInfoVO;
import com.drstrong.health.common.vo.workBench.VisitAppointmentDetailVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.DoctorCommonConfigItemDto;
import com.naiterui.ehp.bs.doctor.config.CommonBusinessConfig;
import com.naiterui.ehp.bs.doctor.enums.MyDataConfigEnum;
import com.naiterui.ehp.bs.doctor.remote.pro.AssistantFeignPlus;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.config.DoctorConfigService;
import com.naiterui.ehp.bs.doctor.service.newfivedata.NewFiveDataService;
import com.naiterui.ehp.bs.doctor.utils.DoctorDefaultCircuitBreaker;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NewFiveDataServiceImpl implements NewFiveDataService {

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    IDoctorService doctorService;
    @Resource
    DoctorConfigService doctorConfigService;
    @Resource
    CommonBusinessConfig commonBusinessConfig;

    @Resource
    private CircuitBreakerRegistry doctorCircuitBreakerRegistry;

    @Override
    public MyDataDoctorResponse getMyData(MyDataDoctorRequest myDataRequest) {
        return Optional.ofNullable(assistantFeignPlus.getDoctorNewFiveData(myDataRequest)).orElse(new MyDataDoctorResponse());
    }

    @Override
    public List<MyDataDoctorByConfigResponse> getMyDataByConfig(MyDataDoctorRequest myDataRequest) {
        MyDataDoctorResponse doctorNewFiveData;
        if (ObjectUtil.equals(Boolean.FALSE, commonBusinessConfig.getFiveDataMockFlag())) {
            // 将业务逻辑包装在断路器中执行
            CircuitBreaker circuitBreaker = doctorCircuitBreakerRegistry.circuitBreaker(DoctorDefaultCircuitBreaker.DEFAULT_CIRCUIT_BREAKER_NAME);
            try {
                doctorNewFiveData = circuitBreaker.executeSupplier(() -> assistantFeignPlus.getDoctorNewFiveData(myDataRequest));
            } catch (CallNotPermittedException e) {
                log.error("获取医生新五数据失败,接口进行降级,返回默认值,当前医生id为:{}", UserUtil.getUserId(), e);
                doctorNewFiveData = MyDataDoctorResponse.buildDefaultValue();
            }
        } else {
            log.info("获取医生新五数据将使用mock查询,全部返回默认值,当前医生id为:{}", UserUtil.getUserId());
            doctorNewFiveData = MyDataDoctorResponse.buildDefaultValue();
        }
        if (ObjectUtil.isNull(doctorNewFiveData)) {
            return Lists.newArrayList();
        }
        // 2.查询医生个性化配置信息,并组装最终返回值
        DoctorCommonConfigItemDto doctorCommonConfigItemDto = doctorConfigService.queryDoctorCommonConfigItem(null, null, UserUtil.getUserId());
        if (ObjectUtil.isNull(doctorCommonConfigItemDto) || StrUtil.isBlank(doctorCommonConfigItemDto.getMyFiveDataCode())) {
            return MyDataConfigEnum.buildMyDataDoctorByConfigResponseList(doctorNewFiveData, null);
        } else {
            List<Integer> businessCodeList = Arrays.stream(doctorCommonConfigItemDto.getMyFiveDataCode().split(",")).map(Integer::valueOf).collect(Collectors.toList());
            return MyDataConfigEnum.buildMyDataDoctorByConfigResponseList(doctorNewFiveData, businessCodeList);
        }
    }

    @Override
    public DaServiceDetailInfoResponse newServiceCntDetail(DaServiceRequest request) {
        return assistantFeignPlus.newServiceCntDetail(request);
    }

    @Override
    public VisitAppointmentDetailVO newSubsequentVisitAppointmentCntDetail(VisitAppointmentDataRequest request) {
        return assistantFeignPlus.newSubsequentVisitAppointmentCntDetail(request);
    }

    @Override
    public ReconsultInfoVO newSubsequentVisitCntDetail(VisitAppointmentRequest request) {
        return assistantFeignPlus.newSubsequentVisitCntDetail(request);
    }
}

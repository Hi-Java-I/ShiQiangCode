package com.naiterui.ehp.bs.doctor.controller.newfivedata;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.newfivedata.DaServiceRequest;
import com.drstrong.health.common.request.newfivedata.MyDataDoctorRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentDataRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentRequest;
import com.drstrong.health.common.response.newfivedata.DaServiceDetailInfoResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorByConfigResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorResponse;
import com.drstrong.health.common.vo.workBench.ReconsultInfoVO;
import com.drstrong.health.common.vo.workBench.VisitAppointmentDetailVO;
import com.naiterui.ehp.bs.doctor.service.newfivedata.NewFiveDataService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/new/data")
public class NewFiveDataController {

    @Resource
    private NewFiveDataService newFiveDataService;

    /**
     * 医生端获取五项数据 - 废弃
     *
     * @param myDataRequest
     * @return
     */
    @Deprecated
    @ApiOperation(value = "医生端新五项数据-我的数据")
    @PostMapping("/getMyData")
    public Result<MyDataDoctorResponse> getMyData(@RequestBody MyDataDoctorRequest myDataRequest){
        return Result.success(newFiveDataService.getMyData(myDataRequest));
    }

    /**
     * 医生端获取五项数据 - 支持根据医生配置化获取
     *
     * @author liuqiuyi
     * @date 2025/10/20 17:40
     */
    @ApiOperation(value = "医生端新五项数据-我的数据-支持医生配置化")
    @PostMapping("/getMyDataByConfig")
    public Result<List<MyDataDoctorByConfigResponse>> getMyDataByConfig(@RequestBody MyDataDoctorRequest myDataRequest){
        return Result.success(newFiveDataService.getMyDataByConfig(myDataRequest));
    }

    @ApiOperation("新五项数据-医助服务人次详情")
    @PostMapping("/serviceCnt/detail")
    public Result<DaServiceDetailInfoResponse> newServiceCntDetail(@RequestBody DaServiceRequest request) {
        return Result.success(newFiveDataService.newServiceCntDetail(request));
    }

    @ApiOperation("新五项数据-复诊确认数/复诊预约数详情")
    @PostMapping("/subsequentVisitAppointmentCnt/detail")
    public Result<VisitAppointmentDetailVO> newSubsequentVisitAppointmentCntDetail(@RequestBody VisitAppointmentDataRequest request) {
        return Result.success(newFiveDataService.newSubsequentVisitAppointmentCntDetail(request));
    }


    @ApiOperation("新五项数据-复诊数详情")
    @PostMapping("/newSubsequentVisitCntDetail/detail")
    public Result<ReconsultInfoVO> newSubsequentVisitCntDetail(@RequestBody VisitAppointmentRequest request) {
        return Result.success(newFiveDataService.newSubsequentVisitCntDetail(request));
    }

}

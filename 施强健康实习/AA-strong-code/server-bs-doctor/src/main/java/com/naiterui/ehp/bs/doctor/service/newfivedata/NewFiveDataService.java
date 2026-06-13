package com.naiterui.ehp.bs.doctor.service.newfivedata;


import com.drstrong.health.common.request.newfivedata.DaServiceRequest;
import com.drstrong.health.common.request.newfivedata.MyDataDoctorRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentDataRequest;
import com.drstrong.health.common.request.newfivedata.VisitAppointmentRequest;
import com.drstrong.health.common.response.newfivedata.DaServiceDetailInfoResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorByConfigResponse;
import com.drstrong.health.common.response.newfivedata.MyDataDoctorResponse;
import com.drstrong.health.common.vo.workBench.ReconsultInfoVO;
import com.drstrong.health.common.vo.workBench.VisitAppointmentDetailVO;

import java.util.List;

public interface NewFiveDataService {
    MyDataDoctorResponse getMyData(MyDataDoctorRequest myDataRequest);

    List<MyDataDoctorByConfigResponse> getMyDataByConfig(MyDataDoctorRequest myDataRequest);

    DaServiceDetailInfoResponse newServiceCntDetail(DaServiceRequest request);

    VisitAppointmentDetailVO newSubsequentVisitAppointmentCntDetail(VisitAppointmentDataRequest request);

    ReconsultInfoVO newSubsequentVisitCntDetail(VisitAppointmentRequest request);
}

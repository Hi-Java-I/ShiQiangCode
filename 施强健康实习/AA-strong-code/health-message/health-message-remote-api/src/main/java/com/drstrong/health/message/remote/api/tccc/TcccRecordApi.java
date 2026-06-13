package com.drstrong.health.message.remote.api.tccc;


import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.message.model.request.LatestCallersRequest;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.tccc.response.CdrVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "health-message", path = "/inner/tccc")
public interface TcccRecordApi {


    /**
     * 根据时间段查询 通话记录 （双向版本）
     */
    @PostMapping("/findListByUcCallerIdAndUcCalleeId")
    List<CdrVO> findListByUcCallerIdAndUcCalleeId(@RequestBody TcccTimeRequest request);


    /**
     * 根据时间段查询 通话记录 （单向版本）
     */
    @PostMapping("/findListByUcCallerIdAndUcCalleeIdOneWay")
    List<CdrVO> findListByUcCallerIdAndUcCalleeIdOneWay(@RequestBody TcccTimeRequest request);

    @PostMapping("/batchGetLatestCallerCdr")
    Map<Long, List<CdrVO>> batchGetLatestCallerCdr(@RequestBody LatestCallersRequest request);

    /**
     * 根据时间段查询 通话记录 （单向版本）
     */
    @PostMapping("/findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay")
    CdrVO findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(@RequestBody TcccTimeRequest request);

    /**
     * 根据工单ID，对应的BD/DA -> Doctor/patient 通话
     */
    @PostMapping("/findListByBusinessInfoAndUcUserId")
    List<CallDetailRecordVO> findListByBusinessInfoAndUcUserId(@RequestBody TcccInspectionRequest request);

    /**
     * 根据问诊ID，Doctor/patient 通话
     */
    @PostMapping("/findConsultCallRecords")
    List<CallDetailRecordVO> findConsultCallRecords(@RequestBody TcccInspectionRequest request);

    /**
     * 根据问诊IdList，查询对应的通话记录
     */
    @PostMapping("/findConsultCallRecordListByBusinessIdList")
    List<CallDetailRecordVO> findConsultCallRecordListByBusinessIdList(@RequestBody TcccInspectionRequest request);


    /**
     * 查询用户通话记录
     */
    @PostMapping("/findUserCallRecordList")
    List<CallDetailRecordVO> findUserCallRecordList(@RequestBody TcccInspectionRequest request);
}

package com.drstrong.health.user.api;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.UcBindDoctorInfoDTO;
import com.drstrong.health.user.dto.UcUserLocationDTO;
import com.drstrong.health.user.dto.UcUserSourceInfoDTO;
import com.drstrong.health.user.dto.request.UcScanAccompanyRequest;
import com.drstrong.health.user.dto.request.UserSearchPageRequest;
import com.drstrong.health.user.dto.request.UserSearchRequest;
import com.drstrong.health.user.dto.request.UserSourceRequest;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.vo.ABCVO;
import com.drstrong.health.user.vo.UcUserSourceVO;
import com.drstrong.health.user.vo.UserScanResponse;
import com.drstrong.health.user.vo.doctor.BindPatientInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/source")
@Api(tags = "用户来源API")
public interface UcUserSourceFacade {

    /**
     * 记录来源信息到缓存
     * @return
     */
    @PostMapping("/record-source-info")
    @ApiOperation("记录患者来源的信息")
    Result<Void> recordSourceInfo(@RequestBody UcUserSourceInfoDTO userSourceInfo);

    @PostMapping("/saveUserSource")
    @ApiOperation("记录用户来源的信息")
    Result<Void> saveUserSourceInfo(@RequestBody UcUserSourceInfoDTO userSourceInfo);

    /**
     * 获取用户来源
     * @return
     */
    @GetMapping("/getUserSourceByUcUserId")
    @ApiOperation("记录患者来源的信息")
    Result<Integer> getUserSource(@RequestParam("ucUserId")Long ucUserId, @RequestParam("accountType")Integer accountType);


    @PostMapping("/recordLocation")
    @ApiOperation("记录患者位置信息")
    Result<Void> recordLocation(@RequestBody UcUserLocationDTO ucUserLocationDTO);


    @GetMapping("/getLocation")
    @ApiOperation("获取患者位置信息")
    Result<UcUserLocationDTO> getLocation(@RequestParam("ucUserId")Long ucUserId);

    @GetMapping({"/getBindDoctorInfo"})
    @ApiOperation("获取患者绑定的医生信息")
    Result<PageResult<UcBindDoctorInfoDTO>> getBindDoctorInfo(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam(value = "current",defaultValue = "1",required = false) Integer current, @RequestParam(value = "size",defaultValue = "10",required = false) Integer size);

    @PostMapping("/getScanCount")
    @ApiOperation("获取扫码数")
    Result<Map<Long, Integer>> getScanCount(@RequestBody UserSearchRequest userSearchRequest);

    @PostMapping("/getScanList")
    @ApiOperation("获取扫码信息列表")
    Result<PageResult<UserScanResponse>> getScanList(@RequestBody UserSearchPageRequest userSearchPageRequest);

    @PostMapping("/getScanListByRequest")
    @ApiOperation("获取扫码信息列表")
    Result<List<UserScanResponse>> getScanListByRequest(@RequestBody UserSearchRequest userSearchRequest);

    @GetMapping("/getBindPatientInfoList")
    @ApiOperation("获取医生绑定的所有患者信息（包括名字模糊查询）")
    Result<List<ABCVO<BindPatientInfoVO>>> getBindPatientInfoList(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                  @RequestParam("patientName") String patientName);

    @GetMapping("/query-last-scan-record")
    @ApiOperation("根据unionId查询最后一次的扫码来源")
    Result<UcScanRecordResponse> queryLastScanRecord(@RequestParam("unionId") String unionId, @RequestParam(value = "source",required = false) Integer source);

    @PostMapping("/patient/common/handle")
    @ApiOperation("患者端bd陪诊来源公共处理")
    Result<Void> patientCommonHandle(@RequestBody PatientCommonHandleReq req);

    @PostMapping("/getUserSourceByRequest")
    @ApiOperation("获取绑定医生信息")
    Result<List<UcUserSourceVO>> getUserSourceByRequest(@RequestBody UserSourceRequest userSourceRequest);

    @GetMapping("/query-last-scan-list-record")
    @ApiOperation("批量根据unionId查询最后一次的扫码来源")
    Result<UcScanRecordResponse> queryLastScanListRecord(@RequestParam("unionId") String unionId, @RequestParam(value = "sources",required = false) List<Integer> sources);

    @GetMapping("/query-today-scan-record")
    @ApiOperation("根据unionId查询今日的扫码来源")
    Result<List<UcScanRecordResponse>> queryTodayScanRecord(@RequestParam("unionId") String unionId);

    @PostMapping("/query-receive-scan-record-list")
    @ApiOperation("查询接收的扫码来源列表")
    Result<List<UcScanRecordResponse>> queryReceiveScanRecordList(@RequestBody UcScanAccompanyRequest request);

    @PostMapping("/patient/common/handle/refresh")
    @ApiOperation("患者端bd陪诊来源公共处理-刷新认领")
    Result<Void> patientCommonHandleRefresh(@RequestBody PatientCommonHandleReq req);

    @PostMapping("/query-last-smart-scan")
    @ApiOperation("查询最后一次的智能处方扫码来源")
    Result<UcScanRecordResponse> queryLastSmartScan(@RequestParam("remark") String remark, @RequestParam(value = "sources") List<Integer> sources);

}

package com.drstrong.health.user.api;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordPageRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 活动量表记录 facade
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:48 2025/3/13
 * @description ：活动量表记录 facade
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activity/scale-record")
@Api(tags = "活动量表记录")
public interface ActivityProjectScaleRecordFacade {

    /**
     * 活动量表记录推送
     * @param pushRequest
     * @return
     */
    @PostMapping(value = "/push")
    @ApiOperation(value = "活动量表记录推送", notes = "活动量表记录推送", httpMethod = "POST")
    Result<ActivityRecordResponse> push(@RequestBody ActivityProjectScaleRecordPushRequest pushRequest);

    /**
     * 根据id查询活动量表推送记录
     * @param id
     * @return
     */
    @GetMapping(value = "/get-by-id")
    @ApiOperation(value = "根据id查询活动量表推送记录", notes = "根据id查询活动量表推送记录", httpMethod = "GET")
    Result<ActivityRecordResponse> getRecordById(@RequestParam("id") Long id);

    /**
     * 根据用户id、医生id、量表id查询最近一条记录
     * @param patientId
     * @param doctorId
     * @param scaleId
     * @return
     */
    @GetMapping(value = "/get-last-record")
    @ApiOperation(value = "根据用户id、医生id、量表id查询最近一条记录", notes = "根据用户id、医生id、量表id查询最近一条记录", httpMethod = "GET")
    Result<ActivityRecordResponse> getLastRecord(@RequestParam("patientId") Long patientId,
                                                 @RequestParam("doctorId") Long doctorId,
                                                 @RequestParam("scaleId") Long scaleId);

    /**
     * 查询活动量表记录列表
     * @param pageRequest
     * @return
     */
    @PostMapping(value = "/page")
    @ApiOperation(value = "查询活动量表记录列表", notes = "查询活动量表记录列表", httpMethod = "POST")
    Result<PageResult<ActivityRecordResponse>> getActivityRecordPage(@RequestBody ActivityRecordPageRequest pageRequest);

    /**
     * 根据id查询活动量表推送记录
     * @param ids
     * @return
     */
    @GetMapping(value = "/get-by-ids")
    @ApiOperation(value = "根据ids查询活动量表推送记录", notes = "根据ids查询活动量表推送记录", httpMethod = "GET")
    Result<List<ActivityRecordResponse>> getRecordByIds(@RequestParam("ids") List<Long> ids);

    /**
     * 根据项目和填写人查询量表结果填写地址
     *
     * @param pageRequest
     * @return
     */
    @PostMapping(value = "/getCityIdFromScaleResult")
    @ApiOperation(value = "根据项目和填写人查询量表结果填写地址", notes = "根据项目和填写人查询量表结果填写地址", httpMethod = "POST")
    Result<Long> getCityIdFromScaleResult(@RequestBody ActivityRecordPageRequest pageRequest);


    @GetMapping("/sendGnqScaleResultToMsg")
    @ApiOperation("发送更年期结果消息")
    Result<Void> sendGnqScaleResultToMsg(@RequestParam("groupType") Integer groupType, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam(value = "scaleRecordId",required = false) Long scaleRecordId);

    /**
     * 保存医生量表初始化数据
     *
     * @param pushRequest
     * @return
     */
    @PostMapping(value = "/saveDoctorScaleRecord")
    @ApiOperation(value = "保存医生量表初始化数据", notes = "保存医生量表初始化数据", httpMethod = "POST")
    Result<ActivityRecordResponse> saveDoctorScaleRecord(@RequestBody ActivityProjectScaleRecordPushRequest pushRequest);
}

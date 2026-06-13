package com.drstrong.health.cure.controller.api;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.dto.PatientCountDTO;
import com.drstrong.health.common.dto.cure.CureHealthPreQueryDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.dto.cure.CureReserveHealthPreDTO;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.*;
import com.drstrong.health.common.vo.PatientDoctorConsultInfoVO;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.common.vo.workBench.ReconsultPatientInfoVO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.dto.ConsultOrderQueryDTO;
import com.drstrong.health.cure.dto.CureConsultDTO;
import com.drstrong.health.cure.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.cure.dto.DoctorAssistantStartConsultDTO;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.NotFreeConsultSendPatientDisease;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ConsultSourceEnum;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.vo.LatestDoctorVO;
import com.drstrong.health.cure.vo.consult.CureConsultVO;
import com.drstrong.health.cure.vo.consult.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Api(tags = "问诊内部服务调用")
@RequestMapping("/cure")
public class ConsultApi {
    @Autowired
    ICureConsultOrderService iCureConsultOrderService;

    @Autowired
    ICureConsultService iCureConsultService;

    @Autowired
    IDrMessageConsultChargeService chargeService;

    @Autowired
    INotFreeConsultSendPatientDiseaseService iNotFreeConsultSendPatientDiseaseService;

    @Autowired
    ICureReserveOrderService cureReserveOrderService;

    @Autowired
    IReserveActionRecordService reserveActionRecordService;

    @Autowired
    ICureConsultService cureConsultService;

    @Autowired
    IReConsultationReservationWriteOffRecordService reConsultationReservationWriteOffRecordService;

    @Autowired
    private ICureReConsultRemindService cureReConsultRemindService;

    @Autowired
    IDrConsultChargeGlobalService drConsultChargeGlobalService;

    @Resource
    private IDoctorConsultationFeeConfigService doctorConsultationFeeConfigService;

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    /**
     * 分页获取问诊订单列表 ，cms服务调用
     *
     * @param current  当前页
     * @param size     每页显示条数
     * @param queryDTO 查询参数
     * @return
     */
    @PostMapping("/consult-order/list")
    @ApiOperation(value = "问诊订单列表", httpMethod = "POST")
    public PageResult<ConsultOrderListVO> listConsultOrder(
            @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
            @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
            @RequestBody ConsultOrderQueryDTO queryDTO) {
        return iCureConsultOrderService.listConsultOrder(current, size, queryDTO);
    }

    /**
     * 患者获取和医生的问诊状态和诊费，患者服务调用，患者获取医生列表需要显示问诊状态和诊费
     * @param patientId
     * @param doctorIds
     * @return
     * @throws Exception
     */
    @GetMapping("/consult/status")
    @ApiOperation(value = "患者获取和医生的问诊状态和诊费", httpMethod = "GET")
    public CommonResponse<List<PatientDoctorConsultInfoVO>> getConsultInfoByDoctorAndPatient(@RequestParam("patientId") Long patientId,
                                                                                               @RequestParam("doctorIds") List<Long> doctorIds){
        return iCureConsultService.getConsultInfoByDoctorAndPatient(patientId, doctorIds);
    }



    @GetMapping("/consult/getStatusById")
    @ApiOperation(value = "通过问诊ID获取问诊状态", httpMethod = "GET")
    public Result<Integer> getConsultInfoByDoctorAndPatient(@RequestParam("id") Long id){
        return Result.success(iCureConsultService.getCureConsultStatusVoById(id));
    }

    /**
     * 医生获取患者的问诊次数和上次咨询时间
     * @param doctorId 旧id
     * @param patientId 旧id
     * @return
     */
    @GetMapping("/consult/count")
    @ApiOperation(value = "医生获取患者的问诊次数", httpMethod = "GET")
    public CommonResponse<DoctorPatientConsultInfoVO> countConsultByDoctorIdAndPatientId(@RequestParam("doctorId") Long doctorId,
                                                                                         @RequestParam("patientId") Long patientId){
        return iCureConsultService.countConsultByDoctorIdAndPatientId(doctorId, patientId);
    }

    /**
     * 医生获取患者的问诊次数和上次咨询时间【批量】 单个医生
     * 【医生端】
     * @param params
     * @return
     */
    @PostMapping("/consult/count/batch")
    @ApiOperation(value = "医生批量获取患者的问诊次数", httpMethod = "POST")
    public CommonResponse<List<DoctorPatientConsultInfoVO>> batchCountConsultByDoctorIdAndPatientId(@RequestBody List<DoctorPatientConsultInfoVO> params){
        return iCureConsultService.batchCountConsultByDoctorIdAndPatientId(params);
    }

    /**
     * 获取医生和患者的问诊次数和上次咨询时间【批量】 多个医生
     * 【销售端】
     * @param params
     * @return
     */
    @PostMapping("/consult/count/batch-doctor")
    @ApiOperation(value = "医生批量获取患者的问诊次数", httpMethod = "POST")
    public CommonResponse<List<DoctorPatientConsultInfoVO>> batchGetDoctorPatientConsultInfo(@RequestBody List<DoctorPatientConsultInfoVO> params){
        return iCureConsultService.batchGetDoctorPatientConsultInfo(params);
    }


    /**
     * 根据问诊id获取问诊状态
     * @param consultId
     * @return
     */
    @GetMapping("/inner/consult/get-status-by-id")
    @ApiOperation(value = "根据问诊id获取问诊状态", httpMethod = "GET")
    public Integer getConsultStatusById(@RequestParam("consultId") Long consultId){
        CureConsult consult = iCureConsultService.getById(consultId);
        if (consult != null) {
            return consult.getConsultStatus();
        }
        return -1;
    }


    @PostMapping("/inner/batch-get-charge")
    @ApiOperation(value = "根据医生和患者id批量获诊费取", httpMethod = "POST")
    public List<SimpleConsultChargeVO> batchGetConsultChargeByDoctorIdsAndPatientIds(@RequestBody List<SimpleConsultChargeVO> list){
        return chargeService.batchGetConsultChargeByDoctorIdsAndPatientIds(list);
    }

    /**
     * 医生续方时，获取问诊id
     *
     * 续方底层逻辑改造（包括医生在IM中点击续方），续方发出后，需要把该处方和问诊关联
     * 1不在问诊中，自动生成一条免费的问诊；
     * 2在问诊中，正常发送，将该处方所产生的积分关联到该问诊中；
     * 3待接诊状态，自动接诊；
     * 4待支付状态关闭待支付订单，生成新问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param source 续方来源：6医生主动续方，7患者申请续方。问诊中需要保存此字段
     * @return 问诊id
     */
    @PostMapping("/inner/get-consult-id-for-xufang")
    public Long getConsultIdForXuFang(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId,  @RequestParam("source") Integer source){
        return iCureConsultService.getConsultIdForXuFang(ucDoctorId, ucPatientId, source);
    }

    @PostMapping("/inner/get-consult-id-for-xufang/v2")
    public Long getConsultIdForXuFangV2(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId,  @RequestParam("source") Integer source,
                                        @RequestParam(value = "patientProfileId", required = false) Long patientProfileId){
        return iCureConsultService.getConsultIdForXuFangV2(ucDoctorId, ucPatientId, source, patientProfileId);
    }

    /**
     * 医生团队医生接诊时，发起一个免费问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return 问诊id
     */
    @PostMapping("/inner/consult/doctorTeam-start")
    public Result<CureConsultVO> doctorTeamStartConsult(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(iCureConsultService.doctorTeamStartConsult(ucDoctorId, ucPatientId));
    }

    /**
     * 患者选择个人医生，系统以患者身份发起一个免费问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return 问诊id
     */
    @PostMapping("/inner/consult/patientStartFree")
    public Result<CureConsultVO> patientStartFreeConsultProjectAutoStart(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("groupId") String groupId) {
        return Result.success(iCureConsultService.patientStartFreeConsultProjectAutoStart(ucDoctorId, ucPatientId, groupId, ConsultSourceEnum.PROJECT_BIND_CONSULT.getValue()));
    }

    /**
     * 医助发起问诊
     * @param groupId
     * @param consultType
     * @param ucDoctorId
     * @param ucPatientId
     * @param ucDoctorAssistantId
     * @return
     */
    @PostMapping("/inner/consult/doctorAssistant-start")
    @ApiOperation(value = "医助发起问诊", httpMethod = "POST")
    public Result<Long> doctorAssistantStartConsult(@RequestParam("groupId") String groupId,
                                                    @RequestParam("consultType") Integer consultType,
                                                    @RequestParam("ucDoctorId") Long ucDoctorId,
                                                    @RequestParam("ucPatientId") Long ucPatientId,
                                                    @RequestParam("ucDoctorAssistantId") Long ucDoctorAssistantId,
                                                    @RequestParam("patientDiseaseId") String patientDiseaseId) {
        DoctorAssistantStartConsultDTO dto = new DoctorAssistantStartConsultDTO(groupId, consultType, ucDoctorId, ucPatientId, ucDoctorAssistantId, BusinessConstant.IsDoctorAssistantStart.DOCTORASSISTANT_START, patientDiseaseId);
        CommonResponse<SimpleCureConsultVO> commonResponse = iCureConsultService.doctorAssistantStartConsult(dto);
        if (commonResponse.isSuccess()) {
            if (commonResponse.getData().getConsultOrderId() == null) {
                return Result.success(-1L, commonResponse.getMsg());
            } else {
                return Result.success(commonResponse.getData().getConsultOrderId(), commonResponse.getMsg());
            }
        } else {
            return Result.failed(commonResponse.getMsg());
        }
    }

    /**
     * 根据问诊id和群组id获取获取医助id和患者就诊记录id
     * @param consultId
     * @param groupId
     * @return
     */
    @GetMapping("/inner/consult/get-msgInfo-by-consultIdAndGroupId")
    @ApiOperation(value = "根据问诊id和群组id获取获取医助id和患者就诊记录id", httpMethod = "GET")
    public Result<Map<String, Object>> getMsgInfoByConsultIdAndGroupId(@RequestParam("consultId") Long consultId, @RequestParam("groupId") String groupId){
        QueryWrapper<NotFreeConsultSendPatientDisease> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(NotFreeConsultSendPatientDisease::getConsultId, consultId)
                .eq(NotFreeConsultSendPatientDisease::getGroupId, groupId);
        NotFreeConsultSendPatientDisease entity = iNotFreeConsultSendPatientDiseaseService.getOne(wrapper);
        Map<String, Object> map = JSON.parseObject(JSON.toJSONString(entity), Map.class);
        return Result.success(map);
    }

    /**
     * 信息发送成功后修改状态
     * @param consultId
     * @param groupId
     * @return
     */
    @PostMapping("/inner/consult/change-send-status")
    @ApiOperation(value = "信息发送成功后修改状态", httpMethod = "POST")
    public Result<Void> changeSendStatus(@RequestParam("consultId") Long consultId, @RequestParam("groupId") String groupId){
        Wrapper<NotFreeConsultSendPatientDisease> updateWrapper = Wrappers.<NotFreeConsultSendPatientDisease>lambdaUpdate()
                .set(NotFreeConsultSendPatientDisease::getSendStatus, 1)
                .eq(NotFreeConsultSendPatientDisease::getConsultId, consultId)
                .eq(NotFreeConsultSendPatientDisease::getGroupId, groupId);
        iNotFreeConsultSendPatientDiseaseService.update(updateWrapper);
        return Result.success();
    }

    /**
     * 查询预约挂号记录的状态  0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方
     * @param reserveId
     * @return
     */
    @GetMapping("/inner/reserve/state")
    @ApiOperation(value = "查询预约挂号记录的状态  0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方", httpMethod = "GET")
    public Result<Integer> getReserveState(@RequestParam("reserveId") Long reserveId){
        // 预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方
        if (reserveId != null) {
            CureReserveOrder reserve = cureReserveOrderService.getById(reserveId);
            if (reserve != null) {
                return Result.success(reserve.getReserveState());
            }
        }
        log.error("getReserveState 未查询到对应预约记录：reserveId={}", reserveId);
        return Result.success(-1);
    }


    /**
     * 查询预约挂号记录的状态  0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方
     * @param reserveId
     * @return
     */
    @GetMapping("/inner/reserve/stateBySn")
    @ApiOperation(value = "查询预约挂号记录的状态  0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方", httpMethod = "GET")
    public Result<Integer> getReserveStateBySn(@RequestParam("reserveSn") String reserveSn){
        // 预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方
        if (reserveSn != null && !reserveSn.equals("")) {
            CureReserveOrder reserve = cureReserveOrderService.getOne(new LambdaQueryWrapper<CureReserveOrder>().eq(CureReserveOrder::getReserveSn,reserveSn));
            if (reserve != null) {
                return Result.success(reserve.getReserveState());
            }
        }
        log.error("getReserveState 未查询到对应预约记录：reserveSn={}", reserveSn);
        return Result.success(-1);
    }

    /**
     * 筛选预约单状态为待确认的预约记录ids
     * @param reserveIdsMap  key： toConfirm
     * @return
     */
    @PostMapping("/inner/reserve/filter/state")
    @ApiOperation(value = "筛选预约单状态为待确认的预约记录ids", httpMethod = "POST")
    public Result<List<Long>> getFilterReserveIds(@RequestBody Map<String, List<Long>> reserveIdsMap) {
        List<Long> toConfirmReserveIds = reserveIdsMap.get("toConfirm");
        if (CollectionUtil.isEmpty(toConfirmReserveIds)) {
            log.error("getFilterReserveIds reserveIdsMap.get(toConfirm) is empty!");
            return Result.failed("参数不能为空");
        }
        List<CureReserveOrder> list = cureReserveOrderService.list(Wrappers.<CureReserveOrder>lambdaQuery()
                .in(CureReserveOrder::getId, toConfirmReserveIds)
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_BE_CONTACTED.getValue()));
        List<Long> result = CollectionUtil.isEmpty(list) ? new ArrayList<>()
                : list.stream().map(CureReserveOrder::getId).collect(Collectors.toList());
        log.info("getFilterReserveIds reserveIdsMap={}, result={}", reserveIdsMap, result);
        return Result.success(result);
    }

    /**
     * 根据患者id和医生id查询最新问诊时间
     * @param ucPatientId
     * @return
     */
    @PostMapping("/inner/getNewCureDateByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据患者id和医生id查询最新问诊时间", httpMethod = "POST")
    public Result<Date> getNewCureDateByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId")Long ucPatientId, @RequestParam("ucDoctorId")Long ucDoctorId) {
        if (ucPatientId == null || ucDoctorId == null) {
            return Result.failed("参数不能为空");
        }
        Date date = iCureConsultService.getNewCureDateByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId);
        return Result.success(date);
    }

    /**
     * 根据时间范围，患者用户中心id和医生用户中心id查询符合条件的问诊信息
     * @param request
     * @return
     */
    @PostMapping("/inner/getCureTimeByDateAndId")
    @ApiOperation(value = "根据时间范围，患者用户中心id和医生用户中心id查询符合条件的问诊信息", httpMethod = "POST")
    public Result<List<CureConsultPatientDateVO>> getCureTimeByDateAndId(@RequestBody SimpleIdTimeRequest request) {
        List<CureConsultPatientDateVO> reList = iCureConsultService.getCureTimeByDateAndId(request);
        return Result.success(reList);
    }

    @GetMapping("/inner/selectCureCountByDateAndIdAndCreatTime")
    @ApiOperation(value = "根据创建时间范围，查询患者新增问政数量", httpMethod = "GET")
    public Result<Integer> selectCureCountByDateAndIdAndCreatTime(
            @RequestParam("ucPatientId") Long ucPatientId
            ,@RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    ) {
        return Result.success(iCureConsultService.selectCountByDateAndIdAndCreatTime(ucPatientId,timeFrom,timeTo));
    }



    @GetMapping("/inner/selectCureReserveCountByDateAndIdAndCreatTime")
    @ApiOperation(value = "根据创建时间范围，查询患者新增预约挂号数量", httpMethod = "GET")
    public Result<Integer> selectCureReserveCountByDateAndIdAndCreatTime(
            @RequestParam("ucPatientId")  Long ucPatientId
            ,@RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    ) {
        return Result.success(cureReserveOrderService.selectCureReserveCountByDateAndIdAndCreatTime(ucPatientId,timeFrom,timeTo));
    }



    @PostMapping("/inner/getListDoctorConsults")
    @ApiOperation(value = "批量获取医生问诊记录", httpMethod = "POST")
    public Result<List<InCureConsultVO>> getListDoctorConsults(@RequestParam("ucDoctorIdList")List<Long> ucDoctorIdList) {
        return iCureConsultService.getListDoctorConsults(ucDoctorIdList);
    }

    @GetMapping("/inner/getWaitConfirmCount")
    @ApiOperation(value = "获取待确认预约挂号数", httpMethod = "GET")
    public Result<Integer> getWaitConfirmCount(@RequestParam("erpId") String erpId) {
        return Result.success(cureReserveOrderService.getWaitConfirmCount(erpId));
    }

    @GetMapping("/inner/getCureConsultCount")
    @ApiOperation(value = "获取待接诊问诊订单信息", httpMethod = "GET")
    public Result<List<InCureConsultVO>> getCureConsultCount(@RequestParam("ucDoctorIdList")List<Long> ucDoctorIdList) {
        return Result.success(iCureConsultService.getCureConsultList(ucDoctorIdList));
    }



    @GetMapping("/inner/getDoctorFee")
    @ApiOperation(value = "获取医生诊费", httpMethod = "GET")
    public SimpleConsultChargeVO getDoctorFee(@RequestParam("ucDoctorId")Long ucDoctorId, @RequestParam("ucPatientId")Long ucPatientId) {
        return chargeService.getDoctorFeeByUcId(ucDoctorId, ucPatientId);
    }

    /**
     * 查询状态为待确认的预约挂号记录
     * @return
     */
    @PostMapping("/inner/reserve/getCureReserveList")
    @ApiOperation(value = "查询状态为待确认的预约挂号记录", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getCureReserveList(){
        List<CureReserveWorkOrderDTO> list = cureReserveOrderService.getCureReserveList();
        return Result.success(list);
    }

    @GetMapping(value = "/inner/getCureByDateAndStatus")
    @ApiOperation(value = "通过问诊日期和状态获取", httpMethod = "GET")
    public Result<List<PatientDoctorCureVO>> getCureByDateAndStatus(@RequestParam("startDate") LocalDate startDate, @RequestParam("consultStatus") Integer consultStatus) {
        return Result.success(iCureConsultService.getCureByDateAndStatus(startDate, consultStatus));
    }

    @GetMapping(value = "/inner/listCureByDate")
    @ApiOperation(value = "通过日期获取问诊记录", httpMethod = "GET")
    public Result<List<PatientCountDTO>> listCureByDate(@RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd", iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        return Result.success(iCureConsultService.listCureByDate(startDate));
    }


    @GetMapping("/inner/doctor/latest")
    @ApiOperation(value = "获取最近一次处方医生信息", httpMethod = "GET")
    public Result<LatestDoctorVO> getLatestDoctor(@RequestParam("ucPatientId")Long ucPatientId) {
        return iCureConsultService.getLatestDoctor(ucPatientId);
    }


    @PostMapping("/inner/getYesterdayCureConsults")
    @ApiOperation(value = "查询患者昨天问诊信息", httpMethod = "POST")
    public Result<List<CureConsultPatientDateVO>> getYesterdayCureConsults(@RequestBody Set<Long> ucPatientIds) {
        return Result.success(iCureConsultService.getYesterdayCureConsults(ucPatientIds));
    }

    @GetMapping("/inner/getCureReverseRemindFlagById")
    @ApiOperation(value = "根据id查询复诊预约单是否推送医嘱消息", httpMethod = "GET")
    public Integer getCureReverseRemindFlagById(@RequestParam("cureReserveId") Long cureReserveId) {
        if (cureReserveId != null) {
            CureReserveOrder reserve = cureReserveOrderService.getOne(new LambdaQueryWrapper<CureReserveOrder>().eq(CureReserveOrder::getId, cureReserveId));
            if (reserve != null) {
                return reserve.getIsRemindFlag();
            }
        }
        log.error("getCureReverseRemindFlagById 未查询到对应预约记录：cureReserveId = {}", cureReserveId);
        return YesNoEnum.YES.getValue();
    }

    @PostMapping("/inner/updateCureReverseRemindFlagById")
    @ApiOperation(value = "根据id修改复诊预约单医嘱消息推送状态", httpMethod = "POST")
    public void updateCureReverseRemindFlagById(@RequestParam("cureReserveId") Long cureReserveId) {
        cureReserveOrderService.updateCureReverseRemindFlagById(cureReserveId);
    }


    @PostMapping("/inner/getYesterdayCureReserves")
    @ApiOperation(value = "根据患者id集合获取昨日的预约单", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getYesterdayCureReserves(@RequestBody Set<Long> ucPatientIds) {
        return Result.success(cureReserveOrderService.getYesterdayCureReserves(ucPatientIds));
    }

    @PostMapping("/inner/getTomorrowWaitForCureReserves")
    @ApiOperation(value = "获取明日医生待就诊预约单数", httpMethod = "POST")
    public Result<List<CureReserveDoctorNumDTO>> getTomorrowWaitForCureReserves(@RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getTomorrowWaitForCureReserves(localDate));
    }


    @PostMapping("/inner/getUnFinishIdByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据患者医生和时间是否存在预约单", httpMethod = "POST")
    public Result<Long> getUnFinishIdByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
            return Result.success(cureReserveOrderService.getUnFinishIdByUcPatientIdAndUcDoctorIdAndDate(ucPatientId, ucDoctorId, null, null));
    }


    @PostMapping("/inner/getListByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据患者医生时间查询待就诊预约单列表", httpMethod = "POST")
    public Result<Long> getListByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime) {
        log.info("根据患者医生时间查询待就诊预约单列表ucPatientId:{} ucDoctorId:{} startTime：{} endTime：{}", ucPatientId, ucDoctorId, startTime, endTime);
        List<CureReserveOrder> listByUcPatientIdAndUcDoctorId = cureReserveOrderService.getListByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId, startTime, endTime);
        log.info("根据患者医生时间查询待就诊预约单列表listByUcPatientIdAndUcDoctorId：{} ucPatientId:{} ucDoctorId:{} startTime：{} endTime：{}", listByUcPatientIdAndUcDoctorId, ucPatientId, ucDoctorId, startTime, endTime);
        if (CollectionUtils.isEmpty(listByUcPatientIdAndUcDoctorId)) {
            return Result.success(0L);
        } else {
            return Result.success((long) listByUcPatientIdAndUcDoctorId.size());
        }
    }


    @PostMapping("/inner/getYesterdayNotCompletedCureReserves")
    @ApiOperation(value = "获取昨天未完成的预约单", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getYesterdayNotCompletedCureReserves(@RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getYesterdayNotCompletedCureReserves(localDate));
    }

    @PostMapping("/inner/getUnconfirmedCureReservesByDate")
    @ApiOperation(value = "根据日期获取待确认的预约单", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getUnconfirmedCureReservesByDate(@RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getUnconfirmedCureReservesByDate(localDate));
    }

    @PostMapping("/inner/getToConsultCureReservesByDate")
    @ApiOperation(value = "根据日期获取待就诊的预约单", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getToConsultCureReservesByDate(@RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getToConsultCureReservesByDate(localDate));
    }

    @GetMapping("/inner/getToConsultCureReservesByDoctorPatientAndDate")
    @ApiOperation(value = "根据医患ID和日期查询待就诊的预约单列表", httpMethod = "GET")
    public Result<List<CureReserveWorkOrderDTO>> getToConsultCureReservesByDoctorPatientAndDate(
            @RequestParam(value = "ucDoctorId") Long ucDoctorId,
            @RequestParam(value = "ucPatientId") Long ucPatientId,
            @RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getToConsultCureReservesByDoctorPatientAndDate(
                ucDoctorId, ucPatientId, localDate));
    }

    @PostMapping("/inner/getOfflineToConsultCureReservesByDate")
    @ApiOperation(value = "根据日期获取线下门诊待就诊的预约单", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getOfflineToConsultCureReservesByDate(@RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getOfflineToConsultCureReservesByDate(localDate));
    }

    @PostMapping("/inner/getContactedCureReservesByDate")
    @ApiOperation(value = "根据日期获取已完成的预约单", httpMethod = "POST")
    public Result<List<CureReserveWorkOrderDTO>> getContactedCureReservesByDate(@RequestParam("localDate") LocalDate localDate) {
        return Result.success(cureReserveOrderService.getContactedCureReservesByDate(localDate));
    }

    /**
     * 根据医患ID及处方ID查询已有的复诊预约信息
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/inner/getEffectiveReserveInfo")
    @ApiOperation(value = "根据医患ID及处方ID查询已有的复诊预约信息", httpMethod = "POST")
    public Result<CureReserveInfoResponse> getEffectiveReserveInfo(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        return cureReserveOrderService.getEffectiveReserveInfo(cureReserveInfoRequest);
    }

    /**
     * 预保存复诊预约记录
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/inner/preSaveReserve")
    @ApiOperation(value = "预保存复诊预约记录", httpMethod = "POST")
    public Result<CureReserveInfoResponse> preSaveReserve(@RequestBody @Valid CureReserveInfoRequest cureReserveInfoRequest) {
        return cureReserveOrderService.preSaveReserve(cureReserveInfoRequest);
    }

    /**
     * 确认保存复诊预约记录
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/inner/confirmSaveReserve")
    @ApiOperation(value = "确认保存复诊预约记录", httpMethod = "POST")
    public Result<CureReserveInfoResponse> confirmSaveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        return cureReserveOrderService.confirmSaveReserve(cureReserveInfoRequest);
    }

    /**
     * 更新复诊预约记录 只更新数据不处理业务
     *
     * @param updateCureReserveInfoRequest
     * @return
     */
    @PostMapping("/inner/updateReserve")
    @ApiOperation(value = "更新复诊预约记录 只更新数据不处理业务", httpMethod = "POST")
    public Result<CureReserveInfoResponse> updateReserve(@RequestBody @Valid UpdateCureReserveInfoRequest updateCureReserveInfoRequest) {
        return cureReserveOrderService.updateReserve(updateCureReserveInfoRequest);
    }

    /**
     * 失效并新增复诊预约记录
     *
     * @param invalidAndCreatReserveRequest
     * @return
     */
    @PostMapping("/inner/invalidAndCreatReserve")
    @ApiOperation(value = "失效并新增复诊预约记录", httpMethod = "POST")
    public Result<CureReserveInfoResponse> invalidAndCreatReserve(@RequestBody @Valid InvalidAndCreatReserveRequest invalidAndCreatReserveRequest) {
        return cureReserveOrderService.invalidAndCreatReserve(invalidAndCreatReserveRequest);
    }

    /**
     * 编辑复诊预约记录
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/updateReserveAll")
    @ApiOperation(value = "编辑复诊预约记录 包含相关业务", httpMethod = "POST")
    public Result<CureReserveInfoResponse> updateReserveAll(@RequestBody @Valid UpdateCureReserveInfoRequest request) {
        return cureReserveOrderService.updateReserveAll(request);
    }

    /**
     * 保存复诊预约记录(支持预保存)
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/inner/saveReserve")
    @ApiOperation(value = "保存复诊预约记录(支持预保存)", httpMethod = "POST")
    public Result<CureReserveInfoResponse> saveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        return cureReserveOrderService.saveReserve(cureReserveInfoRequest);
    }

    /**
     * 作废处方时失效复诊预约
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/inner/invalidReserve")
    @ApiOperation(value = "作废处方时失效复诊预约", httpMethod = "POST")
    public Result<Void> invalidReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        return cureReserveOrderService.invalidReserve(cureReserveInfoRequest);
    }

    /**
     * 预约列表内部接口
     *
     * @param cureReserveOrderNewRequest
     * @return
     */
    @PostMapping("/inner/reserve/list")
    @ApiOperation(value = "新版预约列表内部接口", httpMethod = "POST")
    Result<PageResult<CureReserveInfoResponse>> reserveList(@RequestBody CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        return Result.success(cureReserveOrderService.reserveList(cureReserveOrderNewRequest));
    }

    @PostMapping("/inner/reserve/queryList")
    @ApiOperation(value = "预约单列表通用查询接口", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> queryList(@RequestBody CureReserveOrderNewRequest request) {
        return Result.success(cureReserveOrderService.queryList(request));
    }

    /**
     * 预约详情
     *
     * @param reserveId
     * @return
     */
    @GetMapping("/inner/baseDetail")
    @ApiOperation(value = "预约详情", httpMethod = "GET")
    public Result<CureReserveInfoResponse> baseDetail(@RequestParam(value = "reserveId") Long reserveId) {
        return Result.success(cureReserveOrderService.baseDetail(reserveId));
    }

    @GetMapping("/inner/baseDetailToMap")
    @ApiOperation(value = "预约单详情Map", httpMethod = "GET")
    public Result<Map<Long, CureReserveInfoResponse>> baseDetailToMap(@RequestParam(value = "reserveIds") List<Long> reserveIds) {
        return Result.success(cureReserveOrderService.baseDetailToMap(reserveIds));
    }

    @GetMapping("/inner/baseDetailList")
    @ApiOperation(value = "预约单列表", httpMethod = "GET")
    public Result<List<CureReserveInfoResponse>> baseDetailList(@RequestBody CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        return Result.success(cureReserveOrderService.baseDetailList(cureReserveOrderNewRequest));
    }

    @PostMapping("/inner/haveFutureToConsultCureReserve")
    @ApiOperation(value = "根据医患id查询是否存在未来的复诊日期", httpMethod = "POST")
    Result<Boolean> haveFutureToConsultCureReserve(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureReserveOrderService.haveFutureToConsultCureReserve(ucPatientId, ucDoctorId));
    }

    @PostMapping("/inner/getSourceReserveByUcDoctorIdAndPatientId")
    @ApiOperation(value = "根据医患id查询是否存在有来源且确定的复诊日期", httpMethod = "POST")
    Result<Boolean> getSourceReserveByUcDoctorIdAndPatientId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureReserveOrderService.getSourceReserveByUcDoctorIdAndPatientId(ucPatientId, ucDoctorId));
    }

    @ApiOperation(value = "根据业务id和类型查询复诊预约单", httpMethod = "GET")
    @GetMapping(value = "/inner/getCureReserveByBusinessTypeAndId")
    Result<CureReserveDTO> getCureReserveByBusinessTypeAndId(@RequestParam("businessType") Integer businessType, @RequestParam("businessId") String businessId) {
        return Result.success(cureReserveOrderService.getCureReserveBySource(businessType, businessId));
    }

    @GetMapping(value = "/inner/getCureReserveByBusinessTypeAndIds")
    Result<List<CureReserveDTO>> getCureReserveByBusinessTypeAndIds(@RequestParam("businessType") Integer businessType, @RequestParam("businessIds") List<String> businessIds) {
        return Result.success(cureReserveOrderService.getCureReserveBySourceIds(businessType, businessIds));
    }

    @ApiOperation(value = "根据复诊预约单 id 批量查询", httpMethod = "POST")
    @PostMapping(value = "/inner/listByReserveIdListOrSnList")
    Result<List<CureReserveDTO>> listByReserveIdListOrSnList(@RequestBody CureReserveOrderCommonRequest cureReserveOrderCommonRequest) {
        return Result.success(cureReserveOrderService.listByReserveIdListOrSnList(cureReserveOrderCommonRequest));
    }

    @ApiOperation(value = "根据预约单id查询复诊预约单", httpMethod = "GET")
    @GetMapping(value = "/inner/getCureReserveDTOById")
    Result<CureReserveDTO> getCureReserveDTOById(@RequestParam("cureReserveId") Long cureReserveId) {
        return Result.success(cureReserveOrderService.getCureReserveDTOById(cureReserveId));
    }

    @GetMapping("/inner/existWriteOffRecord")
    @ApiOperation(value = "根据工单id查询是否存在核销记录", httpMethod = "GET")
    public Result<Boolean> existWriteOffRecord(@RequestParam(value = "workOrderId") Long workOrderId) {
        return Result.success(cureReserveOrderService.existWriteOffRecord(workOrderId));
    }

    @PostMapping("/inner/existReserveByUcUserIdAndTime")
    @ApiOperation(value = "根据工单id查询是否存在核销记录", httpMethod = "GET")
    public Result<Boolean> existReserveByUcUserIdAndTime(@RequestBody CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        return Result.success(cureReserveOrderService.existReserveByUcUserIdAndTime(cureReserveOrderNewRequest));
    }

    @GetMapping("/inner/getConsultRecently")
    @ApiOperation(value = "根据医患id查询最近一次支付成功的问诊信息", httpMethod = "GET")
    public Result<CureConsultRecentlyVO> getConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureConsultService.getConsultRecently(ucPatientId,ucDoctorId));
    }

    @GetMapping("/inner/getGraphicsOrPhoneConsultRecently")
    @ApiOperation(value = "根据医患id查询最近一次图文或电话支付成功的问诊信息", httpMethod = "GET")
    public Result<CureConsultRecentlyVO> getGraphicsOrPhoneConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureConsultService.getGraphicsOrPhoneConsultRecently(ucPatientId, ucDoctorId));
    }

    @GetMapping("/inner/getDoctorPhoneConfiguration")
    @ApiOperation(value = "根据医生ucId和患者ucId查询医生电话咨询配置", httpMethod = "GET")
    public Result<List<DoctorConsultationFeeConfigVo>> getDoctorPhoneConfiguration(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId, @RequestParam("ucDoctorIds") Set<Long> ucDoctorIds ,@RequestParam(value = "configStatus", required = false) Integer configStatus) {
        return Result.success(cureConsultService.getDoctorPhoneConfiguration(ucPatientId, ucDoctorIds, configStatus));
    }

    @GetMapping("/inner/getDoctorVideoConfiguration")
    @ApiOperation(value = "根据医生ucId和患者ucId查询医生视频咨询配置", httpMethod = "GET")
    public Result<List<DoctorConsultationFeeConfigVo>> getDoctorVideoConfiguration(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId, @RequestParam("ucDoctorIds") Set<Long> ucDoctorIds ,@RequestParam(value = "configStatus", required = false) Integer configStatus) {
        return Result.success(cureConsultService.getDoctorVideoConfiguration(ucPatientId, ucDoctorIds, configStatus));
    }


    @GetMapping("/inner/checkIfCombinedDate")
    @ApiOperation(value = "校验是否当天存在待就诊或待确认预约单", httpMethod = "GET")
    public Result<Boolean> checkIfCombinedDate(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam(value = "reserveDate", required = false) Date reserveDate) {
        return Result.success(cureReserveOrderService.checkIfCombinedDate(ucPatientId, ucDoctorId, reserveDate));
    }

    @PostMapping("/inner/writeOffAndCancelCureReserve")
    @ApiOperation(value = "先核销再取消预约单逻辑", httpMethod = "POST")
    public Result<Boolean> writeOffAndCancelCureReserve(@RequestBody CureReserveWriteOffAndCancelRequest request) {
        return Result.success(cureReserveOrderService.writeOffAndCancelCureReserve(request));
    }

    @GetMapping("/inner/getCureReserveByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据医生和患者ucUserId查询待确定和待就诊的预约单", httpMethod = "GET")
    public Result<List<CureReserveInfoResponse>> getCureReserveByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureReserveOrderService.getCureReserveByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId));
    }

    @GetMapping("/inner/reserve/getCureReserveListAndOrder")
    @ApiOperation(value = "预约单列表通用查询接口", httpMethod = "GET")
    Result<List<CureReserveInfoResponse>> getCureReserveListAndOrder(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureReserveOrderService.getCureReserveListAndOrder(ucPatientId,ucDoctorId,new Date()));
    }

    @GetMapping("/inner/consult/get-by-id")
    @ApiOperation(value = "/根据问诊id查询问诊信息")
    Result<CureConsultResponse> getCureConsultById(@RequestParam("consultId") Long consultId) {
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        return Result.success(Optional.ofNullable(cureConsult).map(item -> BeanUtil.copyProperties(item, CureConsultResponse.class)).orElse(null));
    }

    @PostMapping("/inner/consult/get-by-ids")
    @ApiOperation(value = "/根据问诊id批量查询问诊信息")
    Result<List<CureConsultResponse>> getCureConsultByIds(@RequestBody List<Long> consultIds) {
        List<CureConsult> cureConsults = iCureConsultService.listByIds(consultIds);
        if (CollectionUtil.isEmpty(cureConsults)) {
            return Result.success(new ArrayList<>());
        }
        List<CureConsultResponse> cureConsultResponses = BeanUtil.copyToList(cureConsults, CureConsultResponse.class);
        return Result.success(cureConsultResponses);
    }

    @GetMapping("/inner/consult/getLatestBefore")
    @ApiOperation(value = "/根据时间查询最新问诊信息")
    Result<CureConsultResponse> getLatestConsultBefore(@RequestParam("Long") Long beforeTime, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        CureConsult cureConsult = iCureConsultService.getLatestConsultBefore(beforeTime, ucPatientId, ucDoctorId);
        return Result.success(Optional.ofNullable(cureConsult).map(item -> BeanUtil.copyProperties(item, CureConsultResponse.class)).orElse(null));
    }

    @GetMapping("/inner/reconsult/get-by-workOrderId")
    @ApiOperation(value = "根据工单id查询复诊核销记录")
    Result<List<ReConsultWriteOffRecordResponse>> getReConsultWriteOffRecordByWorkOrderId(@RequestParam("workOrderId") Long workOrderId) {
        return Result.success(reConsultationReservationWriteOffRecordService.getReConsultWriteOffRecordByWorkOrderId(workOrderId));
    }

    @GetMapping("/inner/getCureReserveInfo")
    @ApiOperation(value = "根据条件获取预约单ID集合", httpMethod = "GET")
    public Result<List<Long>> getCureReserveInfo(@RequestParam(value = "idList",required = false) List<Long> idList, @RequestParam(value = "reserveState",required = false) Integer reserveState,@RequestParam(value = "formDateTime",required = false) String formDateTime,@RequestParam(value = "toDateTime",required = false) String toDateTime) {
        return Result.success(cureReserveOrderService.getCureReserveInfo(idList,reserveState,formDateTime,toDateTime));
    }

    @PostMapping("/inner/selectConsultChargeGlobalVOById")
    @ApiOperation(value = "通过ucDoctorId/doctorId查询医生的基本配置信息", httpMethod = "POST")
    public Result<ConsultChargeGlobalVO> selectConsultChargeGlobalVOById(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId,
                                                    @RequestParam(value = "doctorId",required = false) Long doctorId) {
        return Result.success(drConsultChargeGlobalService.selectById(ucDoctorId, doctorId));
    }

    @GetMapping("/inner/getDoctorFeeOrDefault")
    @ApiOperation(value = "获取医生诊费或默认诊费", httpMethod = "GET")
    public Result<Integer> getDoctorFeeOrDefault(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                 @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(chargeService.getDoctorFeeOrDefaultByUcId(ucDoctorId, ucPatientId));
    }

    @PostMapping("/inner/getDoctorFeeOrDefaultListByUcId")
    @ApiOperation(value = "批量获取医生对患者的诊费或默认诊费", httpMethod = "GET")
    public Result<Map<Long, Integer>> getDoctorFeeOrDefaultListByUcId(@RequestBody CureChargeFeeRequest request) {
        return Result.success(chargeService.getDoctorFeeOrDefaultListByUcId(request.getUcDoctorId(), request.getUcPatientIds()));
    }

    @PostMapping("/inner/getDoctorFeeOrDefaultListByUcId/new")
    @ApiOperation(value = "批量获取医生对患者的诊费或默认诊费New", httpMethod = "GET")
    public Result<Map<Long, List<CureConsultFeeResponse>>> getDoctorFeeOrDefaultListByUcIdNew(@RequestBody CureChargeFeeRequest request) {
        if (request.getUcPatientId() != null) {
            HashSet<Long> patientIds = new HashSet<>(Arrays.asList(request.getUcPatientId()));
            if (!CollectionUtils.isEmpty(request.getUcPatientIds())) {
                patientIds.addAll(request.getUcPatientIds());
            }
            request.setUcPatientIds(patientIds);
        }
        return Result.success(chargeService.getDoctorFeeOrDefaultListByUcIdNew(request.getUcDoctorId(), request.getUcPatientIds()));
    }

    @PostMapping("/inner/getDoctorFeeListByUcId/new")
    @ApiOperation(value = "批量获取医生对患者的诊费New", httpMethod = "GET")
    public Result<Map<Long, List<CureConsultFeeResponse>>> getDoctorFeeListByUcIdNew(@RequestBody CureChargeFeeRequest request) {
        if (request.getUcPatientId() != null) {
            HashSet<Long> patientIds = new HashSet<>(Arrays.asList(request.getUcPatientId()));
            if (!CollectionUtils.isEmpty(request.getUcPatientIds())) {
                patientIds.addAll(request.getUcPatientIds());
            }
            request.setUcPatientIds(patientIds);
        }
        return Result.success(chargeService.getDoctorFeeListByUcIdNew(request.getUcDoctorId(), request.getUcPatientIds()));
    }

    @PostMapping("/inner/getChargeSetDefaultOrDoctor")
    @ApiOperation(value = "批量获取诊费是默认的还是医生设置的", httpMethod = "GET")
    public Result<Map<Long, Integer>> getChargeSetDefaultOrDoctor(@RequestBody CureChargeFeeRequest request) {
        return Result.success(chargeService.getChargeSetDefaultOrDoctor(request.getUcDoctorId(), request.getUcPatientIds()));
    }

    @PostMapping(value = "/inner/getCureReserveByBusinessTypeAndBusinessIds")
    public Result<List<CureReserveDTO>> getCureReserveByBusinessTypeAndBusinessIds(@RequestBody CureReserveOrderCommonRequest request) {
        return Result.success(cureReserveOrderService.getCureReserveBySourceIds(request.getBusinessType(), request.getBusinessIds()));
    }

    @GetMapping(value = "/inner/getCureReserveByReserveDateConfirmTime")
    public Result<List<CureReserveDTO>> getCureReserveByReserveDateConfirmTime(@RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime) {
        return Result.success(cureReserveOrderService.getCureReserveByReserveDateConfirmTime(startTime, endTime));
    }

    @PostMapping("/inner/getNoFollowUpReconsultCnt")
    @ApiOperation(value = "获取复诊无开方数量(已问诊数中没有开方的数量)", httpMethod = "POST")
    public Result<Integer> getNoFollowUpReconsultCnt(@RequestBody NoFollowUpReconsultCntRequest request) {
        return Result.success(cureConsultService.getNoFollowUpReconsultCnt(request));
    }

    @PostMapping("/inner/getNoFollowUpReconsultPatients")
    @ApiOperation(value = "获取复诊无开方数量(已问诊数中没有开方的患者)", httpMethod = "POST")
    public Result<List<ReconsultPatientInfoVO>> getNoFollowUpReconsultPatients(@RequestBody NoFollowUpReconsultCntRequest request) {
        return Result.success(cureConsultService.getNoFollowUpReconsultPatients(request));
    }

    @PostMapping("/inner/getNoFollowUpReconsultCntGroupByDoctor")
    @ApiOperation(value = "获取复诊无开方数量(已问诊数中没有开方的数量)，分组统计", httpMethod = "POST")
    public Result<List<NoFollowUpReconsultCntResponse>> getNoFollowUpReconsultCntGroupByDoctor(@RequestBody NoFollowUpReconsultCntRequest request) {
        return Result.success(cureConsultService.getNoFollowUpReconsultCntGroupByDoctor(request));
    }

    @GetMapping("/inner/getCureReserveListByCreateAndUcPatientId")
    @ApiOperation(value = "根据创建日期和医生列表获取预约单信息", httpMethod = "GET")
    public Result<List<CureReserveInfoResponse>> getCureReserveListByCreateAndUcPatientId(@RequestParam("localDate") LocalDateTime createTime, @RequestParam(value = "ucPatientIds", required = false) List<Long> ucPatientIds) {
        return Result.success(cureReserveOrderService.getCureReserveListByCreateAndUcPatientId(createTime, ucPatientIds));
    }

    @GetMapping("/inner/getCureReserveListByCreateAndDoctorPatient")
    @ApiOperation(value = "根据开始、结束时间、医生、患者查询所有待确认和待就诊预约单", httpMethod = "GET")
    public Result<List<CureReserveInfoResponse>> getCureReserveListByCreateAndDoctorPatient(@RequestBody List<CureReserveOrderRequireRequest> request) {
        return Result.success(cureReserveOrderService.getCureReserveListByCreateAndDoctorPatient(request));
    }

    @GetMapping("/inner/getOnlyConsultRecently")
    @ApiOperation(value = "查询最近一次的问诊信息", httpMethod = "GET")
    public Result<CureConsultPatientDateVO> getOnlyConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureConsultService.getOnlyConsultRecently(ucPatientId, ucDoctorId));
    }

    @GetMapping("/inner/selectCureRecently")
    @ApiOperation(value = "查询最近一次的预约单信息", httpMethod = "GET")
    public Result<CureReserveInfoResponse> selectCureRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(cureReserveOrderService.selectCureRecently(ucPatientId, ucDoctorId));
    }

    @GetMapping("/inner/updateSendSmsStatus")
    @ApiOperation(value = "修改预约单待确认短信发送状态", httpMethod = "GET")
    public Result<Void> updateSendSmsStatus(@RequestParam("reserveId") Long reserveId, @RequestParam("sendSmsStatus") Integer sendSmsStatus) {
        cureReserveOrderService.updateSendSmsStatus(reserveId, sendSmsStatus);
        return Result.success();
    }

    @PostMapping("/inner/selectCureReserveList")
    @ApiOperation(value = "查询条件获取预约单信息", httpMethod = "POST")
    public Result<List<CureReserveHealthPreDTO>> selectCureReserveList(@RequestBody CureHealthPreQueryDTO cureHealthPreQueryDTO) {
        return Result.success(cureReserveOrderService.selectCureReserveList(cureHealthPreQueryDTO));
    }

    @GetMapping("/inner/getReservationWriteOffList")
    @ApiOperation(value = "查询预约单核销记录", httpMethod = "POST")
    public Result<List<DoctorFollowUpCntResponse>> getReservationWriteOffList(@RequestBody DoctorFollowUpCntRequest request) {
        return Result.success(cureReserveOrderService.getReservationWriteOffList(request));
    }

    @GetMapping("/inner/last-info")
    @ApiOperation(value = "查询最近一条问诊信息", httpMethod = "GET")
    public Result<CureConsultPatientDateVO> getLastInfo(@RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(cureConsultService.getLastInfo(ucPatientId));
    }

    @PostMapping("/inner/start/consult")
    @ApiOperation(value = "医生发起问诊", httpMethod = "POST")
    public CommonResponse<SimpleCureConsultVO> startConsult(@RequestBody CureConsultDTO cureConsultDTO) {
        return iCureConsultService.startConsult(cureConsultDTO);
    }

    @PostMapping(value = "/inner/getAfterTodayOfflineCureReserveOrder")
    @ApiOperation(value = "获取今天之后线下就诊的问诊单", httpMethod = "POST")
    public Result<List<CureReserveInfoResponse>> getAfterTodayOfflineCureReserveOrder(){
        return Result.success(cureReserveOrderService.getAfterTodayOfflineCureReserveOrder());
    }

    @GetMapping("/inner/doctor-fee-config/get")
    @ApiOperation("获取医生诊疗费配置")
    public Result<DoctorConsultationFeeConfigVo> getFeeConfig(@RequestParam Long ucDoctorId, @RequestParam(required = false, defaultValue = "0") Long ucPatientId) {
        DoctorConsultationFeeConfigVo doctorConsultationFeeConfigVo = doctorConsultationFeeConfigService.getFeeConfig(ucDoctorId, ucPatientId);
        return Result.success(doctorConsultationFeeConfigVo);
    }

    @PostMapping("/inner/queryCureConsultInfoList")
    @ApiOperation("查询问诊列表数据")
    public Result<List<com.drstrong.health.common.vo.cure.CureConsultVO>> queryCureConsultInfoList(@RequestBody List<Long> cureConsultIdList) {
        return Result.success(cureConsultService.queryCureConsultInfoList(cureConsultIdList));
    }

    @GetMapping("/inner/consult/getConsultReservationInfoByConsultId")
    @ApiOperation("查询电话咨询详情")
    public Result<ConsultReservationInfoResponse> getConsultReservationInfoByConsultId(@RequestParam("consultId") Long consultId) {
        return Result.success(consultReservationInfoService.getSimpleInfoByConsultId(consultId));
    }

    @PostMapping("/inner/selectConsultChargeBySource")
    @ApiOperation(value = "查询是否首诊免费", httpMethod = "POST")
    public Result<Boolean> selectConsultChargeBySource(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                       @RequestParam(value = "doctorId", required = false) Long doctorId,
                                                       @RequestParam(value = "source", required = false) Integer source) {
        return Result.success(drConsultChargeGlobalService.selectConsultChargeBySource(ucDoctorId, doctorId, source));
    }

    @PostMapping("/inner/patientClaimPrescription")
    @ApiOperation(value = "处理合并处理认领和完善个人信息", httpMethod = "POST")
    public Result<Void> patientClaimPrescription(@RequestParam("prescriptionSn") String prescriptionSn) {
        cureReConsultRemindService.asynRetryPatientClaimPrescription(null, null, null, 1L, prescriptionSn);
        return Result.success();
    }

    @PostMapping("/inner/patientClaimPrescription/getCache")
    @ApiOperation(value = "处理合并处理认领和完善个人信息", httpMethod = "POST")
    public Result<Void> patientClaimPrescriptionGetCache(@RequestParam("key") String key) {
        return Result.success(cureReConsultRemindService.getCache(key));
    }

}

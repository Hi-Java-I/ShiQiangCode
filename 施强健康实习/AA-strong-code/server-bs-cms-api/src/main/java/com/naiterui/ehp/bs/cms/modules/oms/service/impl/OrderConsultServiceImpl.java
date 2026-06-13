package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.ConsultOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.ConsultEvaluationQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.ConsultOrderQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.EvaluationConsultVO;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.EfEvaluationMapper;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.OrderConsultMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.IEvaluationService;
import com.naiterui.ehp.bs.cms.modules.oms.service.OrderConsultService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/10/15
 * @Description:
 */
@Service
public class OrderConsultServiceImpl extends ServiceImpl<OrderConsultMapper, OrderConsultVO>  implements OrderConsultService {

    @Autowired
    private IDictService iDictService;

    @Value("${health.cms.rocketmq.tag.health-log}")
    private String logTag;

    @Value("${health.cure.rocketmq.topic.health-log}")
    private String logTopic;

    @Autowired
    ConsultOrderFeignClient consultOrderFeignClient;

    @Autowired
    EfEvaluationMapper efEvaluationMapper;


    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    IEvaluationService iEvaluationService;

    //0待支付、1进行中、2已结束、5已取消
    private final String[] ORDER_STATUS_STR = new String[]{"待支付" ,"进行中","已结束", "", "", "已取消" };
//    private final String[] ORDER_STATUS_STR = new String[]{"" ,"待支付","进行中","已结束","已取消","已删除" };
    private final String[] PAY_STATUS_STR = new String[]{ "", "待支付", "支付成功", "支付失败", "支付中","关闭","退款","免费","取消" };
    @Override
    public PageVO<OrderConsultVO> queryPage(NewPageParamsVO pageParamsVO, OrderConsultVO orderConsult) {
        //日期或者月加1
        pageParamsVO.handleDateLte();
        if(pageParamsVO.getOrderBy() == null || pageParamsVO.getOrderByField() == null){
            pageParamsVO.setOrderByField("dmco.created_at");
            pageParamsVO.setOrderBy(OtherContants.SORT_DESC);
        }
        QueryWrapper<OrderConsultVO> orderVOQueryWrapper = buildEntityWrapper(pageParamsVO, orderConsult);
        Page<OrderConsultVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), orderVOQueryWrapper);
        return  PageVO.toPageVo(page);
    }

    @Override
    public void export(NewPageParamsVO pageParamsVO, ConsultOrderQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {

//        List<OrderConsultExcelVO> orderConsultList = this.baseMapper.selectAllOrderConsult(orderVOQueryWrapper);

        List<OrderConsultExcelVO> list = consultOrderFeignClient.listMyConsultsExports(queryDTO).getData();
        if (list == null) {
            list = new ArrayList<>();
        }
        list.forEach(o->{
            if (o.getDiscountAmount() != null){
                o.setDiscountAmount(o.getDiscountAmount() * -1);
                if (o.getConsultPrice() != null){
                    o.setRealPayAmount(o.getConsultPrice() + o.getDiscountAmount());
                }
            }
            o.setStatusStr(ORDER_STATUS_STR[o.getStatus()==null ? 0:o.getStatus()]);
            o.setPayStatusStr(PAY_STATUS_STR[o.getPayStatus()==null ? 0 : o.getPayStatus()]);
        });
        String name = "问诊订单";
        this.setExportResponse(response, name);
        EasyExcel.write(response.getOutputStream(), OrderConsultExcelVO.class).sheet(name).doWrite(list);
    }

    @Override
    public void exportConsultEvaluate(ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException{
        CommonResponse<List<EvaluationConsultVO>> commonResponse = iEvaluationService.listEvaluation(queryDTO);
        List<EvaluationConsultVO> evaluationConsultVOList = Optional.ofNullable(commonResponse).map(CommonResponse::getData).orElse(new ArrayList<>());

        List<EvalConsultExcelVO> resultList = evaluationConsultVOList.stream().map(evaluationConsultVO -> {
            EvalConsultExcelVO evalConsultExcelVO = new EvalConsultExcelVO();
            BeanUtils.copyProperties(evaluationConsultVO, evalConsultExcelVO);
            // 0待评价，1已评价
            if (evaluationConsultVO.getEvaluateStatus() == 0) {
                evalConsultExcelVO.setChangedAt(null);
                evalConsultExcelVO.setScore(null);
                evalConsultExcelVO.setEvaluateStatusStr("待评价");
            }else {
                evalConsultExcelVO.setEvaluateStatusStr("已评价");
            }
            return evalConsultExcelVO;
        }).collect(Collectors.toList());

        String name = "问诊评价";
        this.setExportResponse(response, name);
        EasyExcel.write(response.getOutputStream(), EvalConsultExcelVO.class).sheet(name).doWrite(resultList);
    }

    /**
     * 设置导出excel的response
     */
    private void setExportResponse(HttpServletResponse response, String name) throws UnsupportedEncodingException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode(name, "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
    }

    @Override
    public CommonResponse<Boolean> auditEvaluation(EvaluationUpdateDTO auditEvaluationDTO) {
        JwtUser user = UserUtils.getUser();
        auditEvaluationDTO.setOperatorId(user.getId());
        auditEvaluationDTO.setOperator(user.getUsername());
        //查找审核过的评价,可能部分评价已经处理，这部分不用发送日志
        List<Long> evaluationIdList =efEvaluationMapper.getAuditIds(auditEvaluationDTO.getEvaluationIdList());
        //审核评价
        CommonResponse<Boolean> auditEvaluationResponse = iEvaluationService.auditEvaluation(auditEvaluationDTO);
        if(auditEvaluationResponse.isSuccess()){
            //存储日志
            if(!CollectionUtils.isEmpty(evaluationIdList)) {
                for (Long id : evaluationIdList) {
                    //调用日志服务，存储操作日志
                    Map<String, String> contentMaps = new HashMap<>();
                    contentMaps.put("operatedById", auditEvaluationDTO.getOperatorId().toString());
                    contentMaps.put("operatedType", "运营后台");
                    contentMaps.put("operation", StringUtils.join("审核评价", auditEvaluationDTO.getAuditStatus() == 1 ? "通过" : "不通过"));
                    contentMaps.put("created_by", StringUtils.join("运营后台-", auditEvaluationDTO.getOperator()));
                    contentMaps.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
                    //构建消息体
                    BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, id.toString(), auditEvaluationDTO.getOperator(),
                            auditEvaluationDTO.getOperatorId().toString(), new Date(), contentMaps);
                    mqMessageHandler.sendMsg(logTopic, logTag, msg);
                }
            }
        }
        return auditEvaluationResponse;
    }

    @Override
    public void chosenEvaluation(EvaluationUpdateDTO auditEvaluationDTO) {
        JwtUser user = UserUtils.getUser();
        auditEvaluationDTO.setOperatorId(user.getId());
        auditEvaluationDTO.setOperator(user.getUsername());
        //查找精选过的评价,可能部分评价已经处理，这部分不用发送日志
        List<Long> evaluationIdList =efEvaluationMapper.selectChosenIds(auditEvaluationDTO.getEvaluationIdList());
        CommonResponse<Boolean> booleanCommonResponse = iEvaluationService.chosenEvaluation(auditEvaluationDTO);
        if(booleanCommonResponse.isSuccess()){
            if(!CollectionUtils.isEmpty(evaluationIdList)) {
                for (Long id : evaluationIdList) {
                    //调用日志服务，存储操作日志
                    Map<String, String> contentMaps = new HashMap<>();
                    contentMaps.put("operatedById", auditEvaluationDTO.getOperatorId().toString());
                    contentMaps.put("operatedType", "运营后台");
                    contentMaps.put("operation", "纳入精选评价");
                    contentMaps.put("created_by", StringUtils.join("运营后台-", auditEvaluationDTO.getOperator()));
                    contentMaps.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
                    //构建消息体
                    BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, id.toString(), auditEvaluationDTO.getOperator(),
                            auditEvaluationDTO.getOperatorId().toString(), new Date(), contentMaps);
                    mqMessageHandler.sendMsg(logTopic, logTag, msg);
                }
            }
        }
    }

    @Override
    public void exportAuditEvaluate(ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        CommonResponse<List<EvaluationConsultVO>> commonResponse = iEvaluationService.listEvaluation(queryDTO);
        List<EvaluationConsultVO> evaluationConsultVOList = Optional.ofNullable(commonResponse).map(CommonResponse::getData).orElse(new ArrayList<>());

        //转化为审核评价
        List<EvaluationAuditExcelVO> resultList = evaluationConsultVOList.stream()
                .map(EvaluationConsultVO::transformEvaluationAuditExcelVO).collect(Collectors.toList());

        //设置相应头
        String name = "问诊评价";
        this.setExportResponse(response, name);
        EasyExcelFactory.write(response.getOutputStream(), EvaluationAuditExcelVO.class).sheet(name).doWrite(resultList);
    }

    @Override
    public void exportChosenEvaluate(ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        CommonResponse<List<EvaluationConsultVO>> commonResponse = iEvaluationService.listEvaluation(queryDTO);
        List<EvaluationConsultVO> evaluationConsultVOList = Optional.ofNullable(commonResponse).map(CommonResponse::getData).orElse(new ArrayList<>());

        //转化为精选或发布评价列表
        List<EvaluationChosenExcelVO> resultList = evaluationConsultVOList.stream()
                .map(EvaluationConsultVO::transformEvaluationChosenExcelVO).collect(Collectors.toList());

        //设置相应头
        String name = "问诊评价";
        this.setExportResponse(response, name);
        EasyExcelFactory.write(response.getOutputStream(), EvaluationChosenExcelVO.class).sheet(name).doWrite(resultList);
    }

    private QueryWrapper<OrderConsultVO> buildEntityWrapper(NewPageParamsVO pageParamsVO, OrderConsultVO orderConsult) {
        QueryWrapper<OrderConsultVO> entityWrapper = pageParamsVO.getNewDateEntityWrapper("dmco");
        String orderSn = orderConsult.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "dmco.order_sn", orderSn);
        
        Integer payStatus = orderConsult.getPayStatus();
        entityWrapper.eq(payStatus != null, "dmco.pay_status", payStatus);
        Integer status = orderConsult.getStatus();
        entityWrapper.eq(status != null, "dmco.status", status);
        String orderTimeFrom = orderConsult.getOrderTimeFrom();
        String orderTimeTo = orderConsult.getOrderTimeTo();
        entityWrapper.ge(StringUtils.isNotBlank(orderTimeFrom),"DATE_FORMAT(dmco.created_at, '%Y-%m-%d')", orderTimeFrom);
        entityWrapper.le(StringUtils.isNotBlank(orderTimeTo), "DATE_FORMAT(dmco.created_at, '%Y-%m-%d')", orderTimeTo);
        String payTimeFrom = orderConsult.getPayTimeFrom();
        String payTimeTo = orderConsult.getPayTimeTo();
        entityWrapper.ge(StringUtils.isNotBlank(payTimeFrom), "DATE_FORMAT(spi.pay_time, '%Y-%m-%d')", payTimeFrom);
        entityWrapper.le( StringUtils.isNotBlank(payTimeTo),"DATE_FORMAT(spi.pay_time, '%Y-%m-%d')", payTimeTo);
        String channelTradeSn = orderConsult.getChannelTradeSn();
        entityWrapper.eq(StringUtils.isNotBlank(channelTradeSn), "spi.channel_trade_sn", channelTradeSn);
        
        Integer agencyId = orderConsult.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }
        }

        List<String> orderSns = orderConsult.getOrderSns();
        entityWrapper.in(!CollectionUtils.isEmpty(orderSns),"dmco.order_sn",orderSns);

        return entityWrapper;
    }

    /**
     * 导出ExcelWapper
     * @param pageParamsVO
     * @param orderConsultExcelVO
     * @return
     */
    private QueryWrapper<OrderConsultVO> buildExcelEntityWrapper(NewPageParamsVO pageParamsVO, OrderConsultExcelVO orderConsultExcelVO) {
        QueryWrapper<OrderConsultVO> entityWrapper = pageParamsVO.getNewDateEntityWrapper("dmco");
        
        String orderSn = orderConsultExcelVO.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "dmco.order_sn", orderSn);
        Integer payStatus = orderConsultExcelVO.getPayStatus();
        entityWrapper.eq(payStatus != null, "dmco.pay_status", payStatus);
        Integer status = orderConsultExcelVO.getStatus();
        entityWrapper.eq(status != null, "dmco.status", status);
        String orderTimeFrom = orderConsultExcelVO.getOrderTimeFrom();
        String orderTimeTo = orderConsultExcelVO.getOrderTimeTo();
        entityWrapper.ge(StringUtils.isNotBlank(orderTimeFrom),"DATE_FORMAT(dmco.created_at, '%Y-%m-%d')", orderTimeFrom);
        entityWrapper.le(StringUtils.isNotBlank(orderTimeTo), "DATE_FORMAT(dmco.created_at, '%Y-%m-%d')", orderTimeTo);
        String payTimeFrom = orderConsultExcelVO.getPayTimeFrom();
        String payTimeTo = orderConsultExcelVO.getPayTimeTo();
        entityWrapper.ge(StringUtils.isNotBlank(payTimeFrom), "DATE_FORMAT(spi.pay_time, '%Y-%m-%d')", payTimeFrom);
        entityWrapper.le( StringUtils.isNotBlank(payTimeTo),"DATE_FORMAT(spi.pay_time, '%Y-%m-%d')", payTimeTo);

        String channelTradeSn = orderConsultExcelVO.getChannelTradeSn();
        entityWrapper.eq(StringUtils.isNotBlank(channelTradeSn), "spi.channel_trade_sn", channelTradeSn);
        
        Integer agencyId = orderConsultExcelVO.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }
        }

        List<Long> orderSns = orderConsultExcelVO.getIds();
        entityWrapper.in(!CollectionUtils.isEmpty(orderSns),"cs.id",orderSns);
        return entityWrapper;
    }


    /**
     * 批量发消息
     * @param logTag
     * @param reserveSn
     * @param createdBy
     * @param createdById
     * @param createdAt
     * @param contentMaps
     * @return
     */
    private BaseMessage getLogBaseMqMsgInstance(String logTag, String reserveSn, String createdBy, String createdById, Date
            createdAt, Map<String, String> contentMaps) {
        BaseMessage baseMessage = new BaseMessage();
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.EVALUATION)
                .tag(logTag)
                .businessId(reserveSn)
                .createdBy(createdBy)
                .createdById(createdById)
                .createdAt(createdAt)
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }

}
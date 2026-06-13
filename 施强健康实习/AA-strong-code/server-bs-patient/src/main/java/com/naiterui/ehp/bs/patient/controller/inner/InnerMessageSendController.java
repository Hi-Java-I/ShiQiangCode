package com.naiterui.ehp.bs.patient.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishBO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IConsultSessionService;
import com.naiterui.ehp.bs.patient.service.IMessageConsultOrderService;
import com.naiterui.ehp.bs.patient.service.message.IMessageSendService;
import com.naiterui.ehp.bs.patient.vo.message.MessageVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @Date:2018/11/1
 * @Time:10:02
 * @Version:V1.0
 */
@RestController
@RequestMapping("/inner")
public class InnerMessageSendController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerMessageSendController.class);

    private final IMessageSendService messageSendService;

    @Autowired
    private IMessageConsultOrderService messageConsultOrderService;
    @Autowired
    private IConsultSessionService consultSessionService;

    public InnerMessageSendController(IMessageSendService messageSendService) {
        this.messageSendService = messageSendService;
    }

    /**
     * 模板消息测试
     */
    @RequestMapping("/test")
    public void test(){
        MessageVo messageVo = new MessageVo();
        messageVo.setPlatformId(2);
        messageVo.setTemplateId(19);
        Map<String, Object> map = new HashMap<>();
        map.put("doctorName", "张三");
        map.put("patientId", 1000586);
        map.put("checklistId",1511661244947046691l);
        messageVo.setParamData(map);
        messageSendService.sendMessage(messageVo);
    }

    /**
     * 推送模板消息
     *
     * @param messageVo
     *
     * @return
     */
    @RequestMapping("/push")
    public ResponseVO<Boolean> sendMessage(MessageVo messageVo) {

        int code = ExceptionCodes.SUCCESS;
        String msg = null;
        LOGGER.info("推送模板接口参数为：[{}]", JSONObject.toJSONString(messageVo));
        if (null != messageVo) {
            if (null != messageVo.getTemplateId() && null != messageVo.getPlatformId() && null != messageVo.getParamData()) {
                LOGGER.info("推送模板接口参数为：[{}]", messageVo.toString());
                code = messageSendService.sendMessage(messageVo);
            } else if (null == messageVo.getTemplateId()) {
                code = ExceptionCodes.DATA_ERR;
                LOGGER.info("推送模板接口失败,templateId 不能为空");
                msg = "templateId 不能为空";
            } else if (null == messageVo.getPlatformId()) {
                code = ExceptionCodes.DATA_ERR;
                LOGGER.info("推送模板接口失败,platformId 不能为空");
                msg = "platformId 不能为空";
            } else if (null == messageVo.getParamData()) {
                code = ExceptionCodes.DATA_ERR;
                LOGGER.info("推送模板接口失败,paramData 不能为空");
                msg = "paramData 不能为空";
            }
        } else {
            code = ExceptionCodes.DATA_ERR;
            LOGGER.info("推送模板接口失败,参数 不能为空");
            msg = "参数不能为空";
        }
        return PublicService.returnResponseVO(code, msg, true);
    }

    @PostMapping("/pushNew")
    public ResponseVO<Boolean> sendMessageNew(@RequestBody TemplateMessageVO messageVo) {
        return sendMessage(BeanUtil.toBean(messageVo, MessageVo.class));
    }


    @PostMapping("/wechat/reserve/send")
    public Result<Void> sendReserve(@RequestBody RequireReplyTemplateMsgBO param) {
        messageSendService.sendReserve(param);
        return Result.success();
    }


    @RequestMapping("/message/publish")
    public ResponseVO<MsgPublishBO> publishMessage(@RequestBody MsgPublishParamBO publishParamBO) {
        LOGGER.info("/message/publish publishParamBO:{}", JSONObject.toJSONString(publishParamBO));
        MsgPublishBO msgPublishBO = messageSendService.publishMessage(publishParamBO);
        return PublicService.returnResponseVO(msgPublishBO);
    }

    @GetMapping("audit/message/publish")
    public ResponseVO<MsgPublishBO> publishAuditMessage(Long patientId) {
        LOGGER.info("audit/message/publish:" + patientId);
        MsgPublishBO msgPublishBO = messageSendService.publishAuditMessage(patientId);
        return PublicService.returnResponseVO(msgPublishBO);
    }
    
    @GetMapping("message/sendPatientNeedPayMsg")  
    public ResponseVO<Void> sendPatientNeedPayMsg(Long patientId, Long doctorId,String doctorName,Integer consultPrice){
        LOGGER.info("message/sendPatientNeedPayMsg：patientId:{},doctorId:{},doctorName:{},consultPrice:{}",patientId,doctorId,doctorName,consultPrice);
        messageSendService.sendPatientNeedPayMsg(patientId, doctorId,doctorName,consultPrice);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }
    
    @GetMapping("message/sendPatientSendCondition")
    public ResponseVO<Void> sendPatientSendCondition(Long patientId, Long doctorId,String doctorName){
        LOGGER.info("message/sendPatientSendCondition：patientId:{},doctorId:{},doctorName:{}",patientId,doctorId,doctorName);
        messageSendService.sendPatientSendCondition(patientId,doctorId,doctorName);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }


    @PostMapping("consult/saveConsultOrder")
    public void saveConsultOrder(@RequestBody DrMessageConsultOrder drMessageConsultOrder){
        LOGGER.info("免费问诊创建问诊订单：drMessageConsultOrder：{}", drMessageConsultOrder);
        messageConsultOrderService.saveConsultOrder(drMessageConsultOrder);
    }

    @PostMapping("consult/updateConsultOrder")
    public void updateConsultOrder(@RequestBody DrMessageConsultOrder drMessageConsultOrder){
        LOGGER.info("结束问诊，更新问诊状态： drMessageConsultOrder：{}", drMessageConsultOrder);
        messageConsultOrderService.updateConsultOrder(drMessageConsultOrder);
    }

    @GetMapping("consult/handleToPayConsultOrder")
    public void handleToPayConsultOrder(@RequestParam("patientId") Long patientId, @RequestParam("doctorId")Long doctorId){
        LOGGER.info("查询待支付的问诊订单： patientId：{}, doctorId:{}", patientId, doctorId);
        //处理当前待支付的问诊订单
        messageConsultOrderService.handleToPayConsultOrder(patientId, doctorId);
    }


    @GetMapping("consult/getConsultSessionById")
    public ResponseVO<ConsultSession> getConsultSessionById(@RequestParam("sessionId") Long sessionId){
        ConsultSession session = consultSessionService.getConsultSessionById(sessionId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, session);
    }


}

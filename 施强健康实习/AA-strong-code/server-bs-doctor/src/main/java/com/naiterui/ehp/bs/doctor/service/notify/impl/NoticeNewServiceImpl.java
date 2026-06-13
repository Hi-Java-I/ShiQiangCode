package com.naiterui.ehp.bs.doctor.service.notify.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.model.constant.NoticePushConstant;
import com.drstrong.health.log.request.NoticePageQueryRequest;
import com.drstrong.health.log.vo.NoticePushVO;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bp.domain.NoticeInfo;
import com.naiterui.ehp.bp.domain.NoticeTopic;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bs.doctor.dao.INoticeInfoDao;
import com.naiterui.ehp.bs.doctor.domain.NoticeDetail;
import com.naiterui.ehp.bs.doctor.domain.NoticeType;
import com.naiterui.ehp.bs.doctor.enums.MessageTitleEnum;
import com.naiterui.ehp.bs.doctor.enums.NoticeSystemTypeEnum;
import com.naiterui.ehp.bs.doctor.enums.UserTypeEnum;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.MessagePushHistoryMapper;
import com.naiterui.ehp.bs.doctor.mapper.NoticeDetailMapper;
import com.naiterui.ehp.bs.doctor.mapper.NoticeTypeMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.CureRemoteFeignPlus;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.notify.INoticeNewService;
import com.naiterui.ehp.bs.doctor.utils.IMnoticeUtil;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeTypeVO;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zws
 * 医生消息通知
 */
@Service
@Slf4j
public class NoticeNewServiceImpl implements INoticeNewService {

    @Autowired
    private NoticeDetailMapper noticeDetailMapper;
    @Autowired
    private NoticeTypeMapper noticeTypeMapper;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private INoticeInfoDao noticeInfoDao;
    @Autowired
    private MessagePushHistoryMapper messagePushHistoryMapper;
    @Autowired
    private LogFacade logFacade;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private CureRemoteFeignPlus cureRemoteFeignPlus;

    private static final String NOTICETYPE_DYNAMIC_DEFAULT_TITLE = "还没有系统消息哦";
    private static final String OPERATE_ACTIVITY_DEFAULT_TITLE = "还没有活动消息哦";

    @Override
    public List<NoticeTypeVO> getTypeList(Long ucDoctorId) {
        //1.获取全部的通知类型
        LambdaQueryWrapper<NoticeType> wrapper = Wrappers.<NoticeType>lambdaQuery()
                .eq(NoticeType::getNoticeTypeStatus, YesNoEnum.YES.getValue());
        List<NoticeType> noticeTypeList = this.noticeTypeMapper.selectList(wrapper);
        List<NoticeTypeVO> noticeTypeVOList = NoticeTypeVO.buildListByNoticeTypeList(noticeTypeList);

        //2.每个通知类型的最近一条通知
        Doctor doctor = doctorService.getDoctorByUcId(ucDoctorId);
        for (NoticeTypeVO noticeTypeVO : noticeTypeVOList) {
            Integer noticeType = noticeTypeVO.getNoticeType();
            NoticeTypeEnum noticeTypeEnum = NoticeTypeEnum.getNoticeTypeEnumByType(noticeType);
            if (Objects.isNull(noticeTypeEnum)) {
                continue;
            }
            switch (noticeTypeEnum) {
                case NOTICETYPE_SYSTEM:
                    //最近一条系统公告
                    this.dealLastSystemType(noticeTypeVO, doctor);
                    break;
                case NOTICETYPE_DYNAMIC:
                    // 最近一条系统通知
                    this.dealLastDynamicType(noticeTypeVO, doctor);
                    break;
                case FOLLOWUP_CALLBACK:
                    // 最近一条随访结果
                    this.dealLastFollowupType(noticeTypeVO, doctor);
                    break;
                case DR_RESERVE_STATISTICS:
                    // 最近一条明日复诊预约
                    this.dealLastDrReserveStatistics(noticeTypeVO, doctor);
                    break;
                case OPERATE_ACTIVITY:
                    // 最近一条运营通知
                    this.dealLastOperateActivityType(noticeTypeVO, doctor);
                    break;
                default:
                    log.info("没有该通知类型noticeType:{}", noticeType);
                    throw new BusinessException("没有该通知类型");
            }
        }
        //3.系统通知和运营通知为常驻通知，其他没有消息就不显示
        noticeTypeVOList = noticeTypeVOList.stream().filter(noticeTypeVO ->
                NoticeTypeEnum.IsPermanentNotice(noticeTypeVO.getNoticeType()) || CharSequenceUtil.isNotBlank(noticeTypeVO.getTitle())).collect(Collectors.toList());

        // 排序 处理null
        noticeTypeVOList.sort(Comparator.comparing(NoticeTypeVO::getSendTime, Comparator.nullsLast(Comparator.reverseOrder())));
        return noticeTypeVOList;
    }

    @Override
    public PageResult<NoticeVO> getDetailList(Long ucDoctorId, Integer noticeType, PageRequestDTO pageRequestDTO) {
        //1.查询该医生的该类型的通知类型
        //获取noticeType转化的source
        NoticeTypeEnum noticeTypeEnum = NoticeTypeEnum.getNoticeTypeEnumByType(noticeType);
        Ensure.that(noticeTypeEnum).isNotNull().orThrowBusinessException("noticeType参数错误");
        NoticePageQueryRequest noticePageQueryRequest = new NoticePageQueryRequest();
        List<Long> ucUserIdList = new ArrayList<>();
        ucUserIdList.add(ucDoctorId);
        noticePageQueryRequest.setUserIdList(ucUserIdList)
                .setAccountType(AccountTypeEnum.DOCTOR.getValue())
                .setSource(noticeTypeEnum.getSource())
                .setPageRequestDTO(pageRequestDTO);
        PageResult<NoticePushVO> noticePushVoPageResult = Optional.ofNullable(logFacade.queryNotice(noticePageQueryRequest).getData())
                .orElse(new PageResult<>(null, 0, 0, 0));
        List<NoticePushVO> noticePushVoList = Optional.ofNullable(noticePushVoPageResult.getList())
                .orElse(new ArrayList<>());
        log.info("通知推送noticePushVoList:{}", noticePushVoList);

        //2.获取推送对应的通知详情
        List<String> noticeIdList = noticePushVoList.stream().map(NoticePushVO::getBusinessId).collect(Collectors.toList());
        List<NoticeDetail> noticeDetailList = new ArrayList<>();
        if (CollUtil.isNotEmpty(noticeIdList)) {
            LambdaQueryWrapper<NoticeDetail> noticeDetailWrapper = Wrappers.<NoticeDetail>lambdaQuery()
                    .in(NoticeDetail::getId, noticeIdList);
            noticeDetailList = this.noticeDetailMapper.selectList(noticeDetailWrapper);
        }
        log.info("推送对应的通知详情noticeDetailList:{}", noticeDetailList);
        List<NoticeVO> noticePageVoList = NoticeVO.buildList(noticePushVoList, noticeDetailList);
        return new PageResult<>(noticePageVoList, noticePushVoPageResult.getTotalCount(), pageRequestDTO.getPageNo(), pageRequestDTO.getPageSize());
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendDoctorNotice(NoticePushMqRequest noticePushMqRequest) {
        log.info("发送医生通知noticePushMqRequest:{}", noticePushMqRequest);
        //1.校验参数和医生账号是否正常
        List<Doctor> doctorList = this.checkParamNoticePushMqRequest(noticePushMqRequest);
        List<Long> doctorIdList = doctorList.stream().map(Doctor::getId).distinct().collect(Collectors.toList());

        //2.不通类型消息不同处理
        Integer noticeTypeId = noticePushMqRequest.getNoticeTypeId();
        NoticeTypeEnum noticeTypeEnum = NoticeTypeEnum.getNoticeTypeEnumByType(noticeTypeId);
        switch (noticeTypeEnum) {
            case NOTICETYPE_SYSTEM:
                //系统公告
            case NOTICETYPE_DYNAMIC:
                //系统通知
                this.sendDoctorSystemNotice(noticePushMqRequest, doctorIdList);
                break;
            case FOLLOWUP_CALLBACK:
            default:
                log.info("未知消息类型，不会推送noticePushMqRequest:{}", noticePushMqRequest);
        }
    }

    @Override
    public Long sendDoctorNoticeToMiddleGround(NoticePushMqRequest noticePushMqRequest) {
        NoticeDetail noticeDetail = BeanUtil.toBean(noticePushMqRequest, NoticeDetail.class);
        noticeDetail.setNoticeDetailClientType(UserTypeEnum.DOCTOR.getCode());
        noticeDetailMapper.insert(noticeDetail);
        //发送医生系统通知
        noticePushMqRequest.setBusinessId(noticeDetail.getId().toString());
        this.sendDoctorNotice(noticePushMqRequest);
        return noticeDetail.getId();
    }

    /**
     * 医生系统消息类型处理
     */
    private void sendDoctorSystemNotice(NoticePushMqRequest noticePushMqRequest, List<Long> doctorIdList) {
        //获取消息的来源
        NoticeSystemTypeEnum noticeSystemTypeEnum = NoticeSystemTypeEnum.getNoticeSystemTypeEnumByDes(noticePushMqRequest.getNoticeDetailSource());
        if (NoticeTypeEnum.NOTICETYPE_SYSTEM.getSource().equals(noticePushMqRequest.getNoticeDetailSource())) {
            //系统公告，消息类型为 账户动态
            noticeSystemTypeEnum = NoticeSystemTypeEnum.ACCOUNT_INFORMATION;
        }
        Ensure.that(noticeSystemTypeEnum).isNotNull().orThrowBusinessException("未知消息来源，不会推送");

        //消息推送去重
        LambdaQueryWrapper<MessagePushHistory> pushMessageWrapper = Wrappers.<MessagePushHistory>lambdaQuery().in(MessagePushHistory::getDoctorId, doctorIdList)
                .eq(MessagePushHistory::getContent, noticePushMqRequest.getNoticeDetailTitle())
                .eq(MessagePushHistory::getType, noticeSystemTypeEnum.getCode())
                .eq(MessagePushHistory::getCreatedAt, noticePushMqRequest.getNoticeDetailSendTime());
        List<MessagePushHistory> existPushMessageList = messagePushHistoryMapper.selectList(pushMessageWrapper);
        List<Long> existDoctorIdList = existPushMessageList.stream().map(MessagePushHistory::getDoctorId).collect(Collectors.toList());
        doctorIdList = doctorIdList.stream().filter(doctorId -> !existDoctorIdList.contains(doctorId)).collect(Collectors.toList());

        //消息存储和推送
        List<MessagePushHistory> messagePushHistoryList = new ArrayList<>();
        for (Long doctorId : doctorIdList) {
            MessagePushHistory messagePushHistory = new MessagePushHistory();
            messagePushHistory.setDoctorId(doctorId);
            messagePushHistory.setContent(noticePushMqRequest.getNoticeDetailTitle());
            messagePushHistory.setType(noticeSystemTypeEnum.getCode());
            messagePushHistory.setCreatedAt(noticePushMqRequest.getNoticeDetailSendTime());
            // 设置消息标题
            messagePushHistory.setTitle(MessageTitleEnum.getTitleByMessage(noticePushMqRequest.getNoticeDetailTitle()));
            if (StrUtil.isNotEmpty(noticePushMqRequest.getBusinessId())) {
                messagePushHistory.setRecordId(Long.valueOf(noticePushMqRequest.getBusinessId()));
            }
            messagePushHistoryMapper.insert(messagePushHistory);
            messagePushHistoryList.add(messagePushHistory);
        }
        //异步通知推送 将来可能需要
    }


    /**
     * 校验参数和医生账号是否正常
     */
    private List<Doctor> checkParamNoticePushMqRequest(NoticePushMqRequest noticePushMqRequest) {
        Ensure.that(Objects.nonNull(noticePushMqRequest)).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(Objects.nonNull(noticePushMqRequest.getNoticeTypeId())).isTrue().orThrowBusinessException("通知类型为空");
        Ensure.that(CharSequenceUtil.isNotEmpty(noticePushMqRequest.getNoticeDetailTitle())).isTrue().orThrowBusinessException("通知标题为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getNoticeDetailSendTime())).isTrue().orThrowBusinessException("发送时间为空");
        List<Long> ucDoctorIdList = noticePushMqRequest.getUcUserIdList().stream().distinct().collect(Collectors.toList());
        noticePushMqRequest.setUcUserIdList(ucDoctorIdList);
        Ensure.that(CollUtil.isNotEmpty(ucDoctorIdList)).isTrue().orThrowBusinessException("接收人医生ucId为空");

        //医生账号是否正常
        LambdaQueryWrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().in(Doctor::getUcUserId, ucDoctorIdList);
        List<Doctor> doctorList = doctorMapper.selectList(doctorWrapper);
        for (Doctor doctor : doctorList) {
            // 判断目标用户账号正常
            if (doctor.getAccountStatus() == 1) {
                log.info("医生账号异常：{}", doctor.getId());
            }
        }
        Ensure.that(CollUtil.isNotEmpty(doctorList)).isTrue().orThrowBusinessException("无有效医生id");
        return doctorList;
    }

    /**
     * 最近一条系统公告
     */
    private void dealLastSystemType(NoticeTypeVO noticeTypeVO, Doctor doctor) {
        Integer noticeType = noticeTypeVO.getNoticeType();
        // 最近一条系统公告
        NoticeInfo systemNotice = noticeInfoDao.getLateNoticeInfo(doctor, Long.valueOf(noticeType));
        if (systemNotice != null) {
            // 标题内容
            noticeTypeVO.setTitle(systemNotice.getTitle());
            // 发送时间
            noticeTypeVO.setSendTime(systemNotice.getStartTime().getTime());
            // linkUrl
            NoticeTopic systemTopic = new NoticeTopic();
            systemTopic.setId((long) noticeTypeVO.getNoticeType());
            systemTopic.setName(noticeTypeVO.getName());
            String systemTargetUrl = IMnoticeUtil.getTargetUrl(systemTopic);
            try {
                noticeTypeVO.setLinkUrl(AppJumpProtocol.DR_WEB.parse(systemTargetUrl));
            } catch (Exception e) {
                throw new BusinessException(e);
            }
        }
    }

    /**
     * 最近一条系统通知
     */
    private void dealLastDynamicType(NoticeTypeVO noticeTypeVO, Doctor doctor) {
        MessagePushHistory dynamicMsg = this.getLastMessage(doctor.getId(), MessagePushHistory.DINAMIC_INFO);
        if (dynamicMsg != null) {
            // 标题内容
            noticeTypeVO.setTitle(dynamicMsg.getContent());
            // 发送时间
            noticeTypeVO.setSendTime(dynamicMsg.getCreatedAt().getTime());
            // linkUrl
            try {
                noticeTypeVO.setLinkUrl(AppJumpProtocol.DR_WEB.parse());
            } catch (Exception e) {
                throw new BusinessException(e);
            }
        } else {
            noticeTypeVO.setTitle(NOTICETYPE_DYNAMIC_DEFAULT_TITLE);
        }
    }

    /**
     * 最近一条随访结果
     */
    private void dealLastFollowupType(NoticeTypeVO noticeTypeVO, Doctor doctor) {
        MessagePushHistory message = this.getLastMessage(doctor.getId(), MessagePushHistory.FOLLOW_UP_INFO);
        if (message != null) {
            // 标题内容
            noticeTypeVO.setTitle(message.getContent());
            // 发送时间
            noticeTypeVO.setSendTime(message.getCreatedAt().getTime());
            // linkUrl
            try {
                noticeTypeVO.setLinkUrl(AppJumpProtocol.DR_WEB.parse());
            } catch (Exception e) {
                throw new BusinessException(e);
            }
        }
    }

    /**
     * 最近一条明日预约复诊
     */
    private void dealLastDrReserveStatistics(NoticeTypeVO noticeTypeVO, Doctor doctor) {
        ReserveStatisticsResponse drReserveStatistics = cureRemoteFeignPlus.getLastDrReserveStatistics(doctor.getUcUserId());
        if (drReserveStatistics != null) {
            // 标题内容
            noticeTypeVO.setTitle(drReserveStatistics.getContent());
            // 发送时间
            noticeTypeVO.setSendTime(drReserveStatistics.getCreatedAt().getTime());
            // 未读数
            noticeTypeVO.setUnReadCount(drReserveStatistics.getUnReadCount());
            // linkUrl
            try {
                noticeTypeVO.setLinkUrl(AppJumpProtocol.DR_WEB.parse());
            } catch (Exception e) {
                throw new BusinessException(e);
            }
        }
    }

    /**
     * 旧消息获取最后一条
     */
    private MessagePushHistory getLastMessage(Long doctorId, Integer type) {
        LambdaQueryWrapper<MessagePushHistory> wrapper = Wrappers.<MessagePushHistory>lambdaQuery().eq(MessagePushHistory::getDoctorId, doctorId)
                .eq(MessagePushHistory::getType, type)
                .orderByDesc(MessagePushHistory::getId)
                .last(" limit 1");
        return messagePushHistoryMapper.selectOne(wrapper);
    }

    /**
     * 最近一条运营通知
     */
    private void dealLastOperateActivityType(NoticeTypeVO noticeTypeVO, Doctor doctor) {

        //查询运营活动推送记录
        NoticePageQueryRequest noticePageQueryRequest = new NoticePageQueryRequest();
        List<Long> ucUserIdList = new ArrayList<>();
        ucUserIdList.add(doctor.getUcUserId());
        noticePageQueryRequest.setUserIdList(ucUserIdList)
                .setAccountType(AccountTypeEnum.DOCTOR.getValue())
                .setSource(NoticePushConstant.SOURCE_DOCTOR_OPERATE_ACTIVITY);
        noticePageQueryRequest.setPageNo(1);
        noticePageQueryRequest.setPageSize(1);
        PageResult<NoticePushVO> noticePushVoPageResult = logFacade.queryNotice(noticePageQueryRequest).getData();

        List<NoticePushVO> noticePushVOList = Optional.ofNullable(noticePushVoPageResult).map(PageResult::getList).orElse(new ArrayList<>());
        NoticePushVO noticePushVO = noticePushVOList.stream().findFirst().orElse(null);
        log.info("最近一条运营通知noticePushVO:{}", noticePushVO);

        //查询通知详情
        if (Objects.nonNull(noticePushVO)) {
            Integer noticeType = noticeTypeVO.getNoticeType();
            String businessId = noticePushVO.getBusinessId();
            LambdaQueryWrapper<NoticeDetail> noticeDetailWrapper = Wrappers.<NoticeDetail>lambdaQuery()
                    .eq(NoticeDetail::getId, businessId)
                    .eq(NoticeDetail::getNoticeTypeId, noticeType);
            NoticeDetail noticeDetail = this.noticeDetailMapper.selectOne(noticeDetailWrapper);
            // 标题内容
            noticeTypeVO.setTitle(noticeDetail.getNoticeDetailTitle());
            // 发送时间
            noticeTypeVO.setSendTime(noticePushVO.getCreatedAt().getTime());
            // linkUrl
            try {
                noticeTypeVO.setLinkUrl(AppJumpProtocol.DR_WEB.parse());
            } catch (Exception e) {
                throw new BusinessException(e);
            }
        } else {
            noticeTypeVO.setTitle(OPERATE_ACTIVITY_DEFAULT_TITLE);
        }
    }
}

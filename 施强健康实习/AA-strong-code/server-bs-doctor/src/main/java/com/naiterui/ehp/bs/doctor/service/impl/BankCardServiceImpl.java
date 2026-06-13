package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.sensitive.strategy.SensitiveBankCardStrategy;
import com.drstrong.health.common.sensitive.strategy.SensitiveIdCardStrategy;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.finance.model.enums.CardTypeEnum;
import com.drstrong.health.third.party.model.verify.enums.IdCardVerifyCodeEnum;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcLaborRelationsFacade;
import com.drstrong.health.user.api.UcUserContractFacade;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.enums.LaborRelationEnum;
import com.drstrong.health.user.enums.SceneTypeEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Bank;
import com.naiterui.ehp.bp.domain.BankCard;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.api.TencentApi;
import com.naiterui.ehp.bs.doctor.config.HealthLogConfig;
import com.naiterui.ehp.bs.doctor.dao.IBankCardDao;
import com.naiterui.ehp.bs.doctor.dao.IBankDao;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dao.user.ILicenceDao;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import com.naiterui.ehp.bs.doctor.enums.cardTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.BankCardMapper;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mq.SystemAlarmProducer;
import com.naiterui.ehp.bs.doctor.remote.pro.FinanceRemoteApiPlus;
import com.naiterui.ehp.bs.doctor.request.BankCardRequest;
import com.naiterui.ehp.bs.doctor.service.IBankCardService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoH5VO;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoVO;
import com.naiterui.ehp.bs.doctor.vo.BankCardVO;
import com.naiterui.ehp.bs.doctor.vo.BankVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Property;
import org.hibernate.criterion.Restrictions;
import org.redisson.executor.CronExpression;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author gaoliangliang
 * @date 2020/6/11 11:03 上午
 * @since 1.0.0
 */
@RefreshScope
@Slf4j
@Service
@RequiredArgsConstructor
public class BankCardServiceImpl implements IBankCardService {

    private final IBankCardDao bankCardDao;
    private final IBankDao bankDao;
    private final IDoctorDao doctorDao;
    private final ILicenceDao licenceDao;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private BankCardMapper bankCardMapper;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    UcLaborRelationsFacade ucLaborRelationsFacade;

    @Autowired
    UcUserContractFacade ucUserContractFacade;

    @Autowired
    DoctorFacade doctorFacade;

    /**
     * 未备案
     */
    public static final int RECORD_NOT_PASS = 1;
    /**
     * 银行卡页
     */
    public static final int BANK_CARD = 2;
    /**
     * 委托协议页
     */
    public static final int TRUST_AGREEMENT = 3;

    @Value("${health.rocketmq.topic.backlog}")
    private String backlogTopic;

    /**
     * 校验银行卡开关
     */
    @Value("${doctor.bankCard.check:false}")
    private Boolean checkSwitch;

    @Value("${doctor.bankCard.cuePhrases}")
    private String cuePhrases;

    @Value("${doctor.bankCard.cuePhrases.error}")
    private String errorCuePhrases;

    @Value("${doctor.bankCard.time.cron}")
    private String cron;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private HealthLogConfig healthLogConfig;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private FinanceRemoteApiPlus remoteApiPlus;

    /**
     * 待办失效时间
     */
    public final static int BACKLOG_EXPIRE_DAYS = 7;
    /**
     * 默认CRON
     */
    public final static String DEFAULT_CRON = "* * * ? * 3,5";
    /**
     * 默认提示语
     */
    public final static String DEFAULT_CRON_PHRASES = "仅支持非周二或周四时间添加银行卡。请改天再试。";

    @Value("${bank.card.url}")
    private String bankCardUrl;

    /**
     * 获取支持的银行列表
     *
     * @return
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<BankVO> bankList() {
        List<Bank> bankVOS = (List<Bank>) RedisUtil.valueOps().getObject(CommonConstant.REDIS_PRE_DR + "bank_cache");
        if (CollectionUtils.isEmpty(bankVOS)) {
            bankVOS = bankDao.loadAll();
            RedisUtil.valueOps().setObject(CommonConstant.REDIS_PRE_DR + "bank_cache", bankVOS, 60 * 60);
        }
        return Optional.ofNullable(bankVOS)
                       .map(bankS -> bankS.stream().map(bank -> BankVO.builder()
                                                                      .bankName(bank.getbName())
                                                                      .bankId(bank.getbId())
                                                                      .bankIcon(StringUtils.isNotBlank(bank.getbIcon()) && !bank.getbIcon().startsWith("http") ?
                                                                              ImageUrlUtil.genNoticePath(bank.getbIcon()) : bank.getbIcon())
                                                                      .bankCode(bank.getbCode())
                                                                      .build()).collect(Collectors.toList()))
                       .orElse(Collections.emptyList());
    }

    public List<BankVO> bankListNew() {
        List<Bank> bankList = (List<Bank>) RedisUtil.valueOps().getObject(CommonConstant.REDIS_PRE_DR + "bank_cache");
        if (CollUtil.isEmpty(bankList)) {
            bankList = bankDao.loadAll();
            RedisUtil.valueOps().setObject(CommonConstant.REDIS_PRE_DR + "bank_cache", bankList, 60 * 60);
        }
        return Optional.ofNullable(bankList)
                .map(bankS -> bankS.stream().map(bank -> BankVO.builder()
                        .bankName(bank.getbName())
                        .bankId(bank.getbId())
                        .bankIcon(StringUtils.isNotBlank(bank.getbIcon()) && !bank.getbIcon().startsWith("http") ?
                                bankCardUrl + bank.getbIcon() : bank.getbIcon())
                        .color(StringUtils.isNotBlank(bank.getColor()) && !bank.getColor().startsWith("http") ?
                                bankCardUrl + bank.getColor() : bank.getColor())
                        .bankCode(bank.getbCode())
                        .build()).collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    private String getIdcard(Long doctorId, String idcard) throws BusinessException {
    	if (StringUtils.isNotBlank(idcard)) {
    		return idcard.trim();
    	}
    	Licence idcardLicence = licenceDao.getLicenceByType(doctorId, Licence.DOCTOR_LICENCE_TYPE_IDCARD);
        if (idcardLicence == null) {
            throw new BusinessException(ExceptionCodes.CARD_ID_NUM_NOT_FILL);
        }
		return idcardLicence.getNumber();
    }

    /**
     * 医生添加银行卡
     *
     * @param doctorId
     * @param bankId
     * @param branch
     * @param bankNum
     */
    @Override
    public void addBankcard(Long doctorId, Long bankId, String branch, String bankNum, String name, String idcard, Integer cardType) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS);
        }

        Bank bank = bankDao.get(bankId);
        if (bank == null) {
            throw new BusinessException(ExceptionCodes.BALANCEPOINT_BANKID_NULL);
        }

        DetachedCriteria detachedCriteria = bankCardDao.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("userId", doctorId));
        detachedCriteria.add(Restrictions.eq("userType", 1));
        detachedCriteria.addOrder(Property.forName("createdAt").desc());
        List<BankCard> bankCards = bankCardDao.findByCriteria(detachedCriteria);
        if (CollectionUtils.isNotEmpty(bankCards)) {
            throw new BusinessException(ExceptionCodes.BANKCARD_REPEAT);
        }

        if (!checkBankNum(bankNum)) {
            throw new BusinessException(Integer.parseInt(IdCardVerifyCodeEnum.ERROR_POPUP.getCode()), "该银行卡已经绑定其他账号，无法操作");
        }

        //获取医生信息 校验身份证
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoById(Collections.singletonList(doctorId));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException(ExceptionCodes.FAILED, "请先完成认证备案");
        }
        DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = doctorList.get(0);
        if (cardTypeEnum.isMyCard(cardType) && !doctorSimpleUserInfoResponse.getIdCard().equalsIgnoreCase(idcard)) {
            throw new BusinessException(ExceptionCodes.FAILED, "请添加与本人账号认证的身份证号一致的银行卡");
        }

        String nameValue = StringUtils.isNotBlank(name) ? name.trim() : doctor.getName();
        String idcardValue = getIdcard(doctorId, idcard);
        TencentApi.bankCardVerification(doctorId, bankNum, idcardValue, nameValue);

        BankCard bankCard = new BankCard();
        bankCard.setBankCardNum(bankNum);
        bankCard.setBankName(bank.getbName());
        bankCard.setBankId(bankId);
        bankCard.setBranch(branch);
        bankCard.setCreatedAt(new Date());
        bankCard.setIsDefault(0);
        bankCard.setName(nameValue);
        bankCard.setIdcard(idcardValue);
        bankCard.setUserId(doctorId);
        bankCard.setUserType(1);
        //默认只有 本人卡新增
        bankCard.setCardType(cardType);
        bankCardDao.save(bankCard);

        //医生添加银行卡作废待办
        expireBacklog(doctor);

        //发送存储日志
        try {
            sendBankCardLog(doctor.getUcUserId(), doctor.getName(), OperateTypeEnum.DOCTOR.getCode(), doctorId, false, null);
        } catch (Exception e) {
            log.info("用户【{}】，银行卡号【{}】，日志存储失败：{}", doctorId, bankNum, e);
        }
    }

    private void expireBacklog(Doctor doctor) {
        //判断是否存在 授权代理协议状态 = 签署成功 or 签署失败
        Result<Boolean> contractResult = getContractExist(doctor);
        if (Objects.nonNull(contractResult) && contractResult.getData()) {
            //生成过 银行卡待办作废
            try {
                BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                        .setBacklogType(BacklogTypeEnum.DOCTOR_BIND_BANK_CARD.getValue())
                        .setBacklogOperation(BacklogOperationEnum.DOCTOR_BIND_BANK_CARD_CLOSE.getValue())
                        .setBusinessId(doctor.getId());
                mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
            } catch (Exception e) {
                log.error("关闭医生银行卡待办异常，businessId={}", doctor.getId(), e);
            }
        }
    }


    /**
     * 医生移除银行卡
     *
     * @param doctorId
     * @param bankId
     */
    @Override
    public void removeBankcard(Long doctorId, Long bankCardId) {
        BankCard bankCard = bankCardDao.get(bankCardId);
        Integer cardType = bankCard.getCardType();
        bankCardDao.removeById(bankCardId);
        //合同为亲属卡 作废合同
        if (cardTypeEnum.isRelativityCard(cardType)) {
            List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoById(Collections.singletonList(doctorId));
            DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = doctorList.get(0);
            ucUserContractFacade.repealContract(doctorSimpleUserInfoResponse.getUcDoctorId(), TemplateCodeEnum.RELATIVITY_CARD_AUTHORIZATION_AGREEMENT.getCode());
            //作废代办
            repealBacklog(doctorSimpleUserInfoResponse.getUcDoctorId());
        }
    }

    /**
     * 获取医生银行卡列表
     *
     * @param doctorId
     *
     * @return
     */
    @Override
    public List<BankCardVO> bankcardList(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS);
        }
        DetachedCriteria detachedCriteria = bankCardDao.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("userId", doctorId));
        detachedCriteria.add(Restrictions.eq("userType", 1));
        detachedCriteria.addOrder(Property.forName("createdAt").desc());
        List<BankCard> bankCards = bankCardDao.findByCriteria(detachedCriteria);
        Map<Long, BankVO> bankVOMap = this.bankList().stream().collect(Collectors.toMap(BankVO::getBankId, o -> o));

        return bankCards.stream().map(bankcard -> BankCardVO.builder()
                .bankCardId(bankcard.getId())
                .doctorId(doctorId)
                .bankCode(Optional.ofNullable(bankVOMap.get(bankcard.getBankId())).map(BankVO::getBankCode).orElse(""))
                .name(doctor.getName())
                .bankName(bankcard.getBankName())
                .branch(bankcard.getBranch())
                .color("")
                .cardType(bankcard.getCardType())
                .createdAt(bankcard.getCreatedAt())
                .icon(Optional.ofNullable(bankVOMap.get(bankcard.getBankId())).map(BankVO::getBankIcon).orElse(""))
                .isDefault(0)
                .longNum(bankcard.getBankCardNum())
                .shortNum(getShortNum(bankcard.getBankCardNum()))
                .build()).collect(Collectors.toList());
    }




    @Override
    public Integer bankcardPreCheck(Long doctorId) {
        if (!checkSwitch){
            return BANK_CARD;
        }
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Doctor doctor = doctorService.get(doctorId);
        if(!RecordUserInfo.STATUS_PASS.equals(doctor.getRecordStatus())){
            //备案未通过
            return RECORD_NOT_PASS;
        }
        //调用 user 查询劳务关系 判断是否为灵工
        Result<Integer> result = null;
        try {
            result = ucLaborRelationsFacade.getLaborRelations(doctor.getUcUserId());
        } catch (Exception e) {
            log.error("调用用户中心获取劳务关系失败 param:{}",doctor.getUcUserId(), e);
        }
        if(Objects.nonNull(result) && Objects.nonNull(result.getData()) && LaborRelationEnum.isLabor(result.getData())){
            //非灵工显示银行卡
            return BANK_CARD;
        }
        //是否生成过委托协议
        Result<Boolean> contractResult = getContractExist(doctor);
        if(Objects.nonNull(contractResult) && contractResult.getData()){
            //生成过 显示银行卡
            return BANK_CARD;
        }
        return TRUST_AGREEMENT;
    }

    @Override
    public BankCardInfoVO bankcardInfo(Long bankCardId, Long doctorId) {
        BankCardInfoVO bankCardInfoVO = new BankCardInfoVO();
        //1.获取医生信息
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoById(Collections.singletonList(doctorId));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException(ExceptionCodes.FAILED, "请先完成认证备案");
        }
        DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = doctorList.get(0);
        bankCardInfoVO.setDoctorId(doctorId);
        bankCardInfoVO.setDoctorName(doctorSimpleUserInfoResponse.getName());
        bankCardInfoVO.setDoctorIdCard(doctorSimpleUserInfoResponse.getIdCard());
        //2.获取绑定银行卡信息
        if (bankCardId != null) {
            BankCard bankCard = this.getBankCardById(bankCardId);
            BeanUtil.copyProperties(bankCard, bankCardInfoVO);
            bankCardInfoVO.setBankNum(bankCard.getBankCardNum());
            bankCardInfoVO.setBankCardId(bankCard.getId());
            bankCardInfoVO.setIdCard(bankCard.getIdcard());
        }
        bankCardInfoVO.setCuePhrases(cuePhrases);
        return bankCardInfoVO;
    }

    @Override
    public void saveBankCard(BankCardRequest bankCardRequest) {
        //1.CRON校验
        boolean validExpression = CronExpression.isValidExpression(cron);
        if (!validExpression){
            //检验未通过，企微预警
            systemAlarmProducer.sendSystemAlarm("CRON表达式校验未通过", "/health-doctor/bankcard/save", "CRON表达式校验失败",1);
        }
        //2.时间校验
        CronExpression cronExpression = new CronExpression(validExpression ? cron : DEFAULT_CRON);
        boolean resCron = cronExpression.isSatisfiedBy(new Date());
        if (resCron) {
            throw new BusinessException(Integer.parseInt(IdCardVerifyCodeEnum.ERROR_POPUP.getCode()),validExpression ? errorCuePhrases : DEFAULT_CRON_PHRASES);
        }
        //2.保存医生银行卡
        saveDoctorBankCard(bankCardRequest);

    }

    @Override
    public void saveBankCardForCms(BankCardRequest bankCardRequest) {
        //1.保存银行卡
        boolean isNotModify = this.saveDoctorBankCard(bankCardRequest);
        //2.亲属卡
        if (cardTypeEnum.isRelativityCard(bankCardRequest.getCardType())) {
            List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoById(Collections.singletonList(bankCardRequest.getDoctorId()));
            DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = doctorList.get(0);
            //2.1 检验是否修改 开户姓名，银行卡号，开户银行
            if (bankCardRequest.getBankCardId() != null) {
                if (isNotModify) {
                    log.info("用户【{}】检验银行卡未修改，请求体【{}】", doctorSimpleUserInfoResponse.getUcDoctorId(), bankCardRequest);
                } else {
                    //2.2 推送生成最新的亲属卡签署协议代办
                    generateRelativityCardBacklog(doctorSimpleUserInfoResponse);
                }
            } else {
                generateRelativityCardBacklog(doctorSimpleUserInfoResponse);
            }
        }
    }

    @Override
    public BankCardInfoH5VO bankcardInfoH5(Long ucDoctorId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return doctorService.selectDoctorBankCardInfoByUcUserId(ucDoctorId);
    }

    @Override
    public void initRelativityCard(Integer batchSize) {
        List<Long> doctorIds = bankCardMapper.selectDoctorIdByCardType(CardTypeEnum.RELATIVITY_CARD.getValue());
        if (CollUtil.isEmpty(doctorIds)) {
            log.info("初始化亲属卡医生集合为空");
            return;
        }

        List<DoctorSimpleUserInfoResponse> doctorSimpleUserInfoResponses = doctorService.selectDoctorSimpleUserInfoById(doctorIds);

        List<List<DoctorSimpleUserInfoResponse>> lists = ListUtil.split(doctorSimpleUserInfoResponses, batchSize);
        AtomicInteger counter = new AtomicInteger(0);
        lists.forEach(x -> {
            x.forEach(this::generateRelativityCardBacklog);
            log.info("初始化亲属卡待办，已初始化:{}, 共计：{}", counter.addAndGet(x.size()), doctorSimpleUserInfoResponses.size());
        });
    }

    @Override
    public BankCardVO bankcardDoctorDetail(Long doctorId) {
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new com.drstrong.health.common.exception.BusinessException("医生不存在");
        }
        LambdaQueryWrapper<BankCard> wrapper = Wrappers.<BankCard>lambdaQuery()
                .eq(BankCard::getUserId, doctorId)
                .eq(BankCard::getUserType, YesNoEnum.YES.getValue())
                .orderByDesc(BankCard::getCreatedAt)
                .last(" limit 1");
        BankCard bankcard = bankCardMapper.selectOne(wrapper);
        if (Objects.isNull(bankcard)) {
            return new BankCardVO();
        }
        Boolean judgeIsModelTwo = remoteApiPlus.judgeIsModelTwo(doctor.getUcUserId());
        Map<Long, BankVO> bankVoMap = this.bankListNew().stream().collect(Collectors.toMap(BankVO::getBankId, o -> o));
        return BankCardVO.builder()
                .bankCardId(bankcard.getId())
                .doctorId(doctorId)
                .bankCode(Optional.ofNullable(bankVoMap.get(bankcard.getBankId())).map(BankVO::getBankCode).orElse(""))
                .name(doctor.getName())
                .bankName(bankcard.getBankName())
                .branch(bankcard.getBranch())
                .color(Optional.ofNullable(bankVoMap.get(bankcard.getBankId())).map(BankVO::getColor).orElse(""))
                .cardType(bankcard.getCardType())
                .createdAt(bankcard.getCreatedAt())
                .icon(Optional.ofNullable(bankVoMap.get(bankcard.getBankId())).map(BankVO::getBankIcon).orElse(""))
                .isDefault(0)
                .longNum(bankcard.getBankCardNum())
                .shortNum(Optional.ofNullable(bankcard.getBankCardNum()).map(BankCardServiceImpl::getShortNum).orElse(""))
                .incomeModelTwo(judgeIsModelTwo)
                .build();
    }

    private void generateRelativityCardBacklog(DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse){
        try {
            BacklogMqMsg relativityCardBacklogMqMsg = new BacklogMqMsg()
                    .setOwnerId(Long.valueOf(doctorSimpleUserInfoResponse.getDoctorId()))
                    .setUcOwnerId(doctorSimpleUserInfoResponse.getUcDoctorId())
                    .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                    .setBacklogType(BacklogTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue())
                    //防止重复消费，设BusinessId为医生id
                    .setBusinessId(doctorSimpleUserInfoResponse.getUcDoctorId())
                    .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                    .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                    .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT)
                    .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                    .setExpiredTime(DateUtils.addDays(new Date(), BACKLOG_EXPIRE_DAYS))
                    .setRemindTime(DateUtils.addDays(new Date(), BACKLOG_EXPIRE_DAYS))
                    .setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue())
                    .setCreatedBy(doctorSimpleUserInfoResponse.getUcDoctorId())
                    .setChangedBy(doctorSimpleUserInfoResponse.getUcDoctorId());
            // 生成和关闭代办使用的同一个topic，用消息体中的字段区分这两个场景
            relativityCardBacklogMqMsg.setBacklogOperation(BacklogOperationEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_GENERATE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, relativityCardBacklogMqMsg);
        } catch (Exception e) {
            log.error("生成亲属卡协议待办异常，doctorId={}", doctorSimpleUserInfoResponse.getDoctorId());
        }
    }

    /**
     * 保存医生银行卡信息
     */
    private boolean saveDoctorBankCard(BankCardRequest bankCardRequest) {
        //获取医生信息
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoById(Collections.singletonList(bankCardRequest.getDoctorId()));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException(ExceptionCodes.FAILED, "请先完成认证备案");
        }
        DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = doctorList.get(0);
        String nameValue = cardTypeEnum.isRelativityCard(bankCardRequest.getCardType()) ? StrUtil.trim(bankCardRequest.getName()) : doctorSimpleUserInfoResponse.getName();
        String idCardValue = cardTypeEnum.isRelativityCard(bankCardRequest.getCardType()) ? StrUtil.trim(bankCardRequest.getIdCard()) : doctorSimpleUserInfoResponse.getIdCard();

        if (bankCardRequest.getBankCardId() != null) {
            //编辑银行卡
            BankCard bankCard = this.getBankCardById(bankCardRequest.getBankCardId());
            String name = bankCard.getName();
            String bankCardNum = bankCard.getBankCardNum();
            Long bankId = bankCard.getBankId();
            //是否修改 开户姓名，银行卡号，开户银行
            boolean isNotModify = name.equalsIgnoreCase(bankCardRequest.getName()) && bankCardNum.equalsIgnoreCase(bankCardRequest.getBankNum()) && bankId.equals(bankCardRequest.getBankId());
            updateBankCard(bankCardRequest, nameValue, idCardValue, doctorSimpleUserInfoResponse, bankCard);
            if (!isNotModify) {
                //失效合同
                ucUserContractFacade.repealContract(doctorSimpleUserInfoResponse.getUcDoctorId(), TemplateCodeEnum.RELATIVITY_CARD_AUTHORIZATION_AGREEMENT.getCode());
                //作废代办
                repealBacklog(doctorSimpleUserInfoResponse.getUcDoctorId());
            }
            return isNotModify;
        } else {
            //保存银行卡
            this.addBankcard(bankCardRequest.getDoctorId(), bankCardRequest.getBankId(), bankCardRequest.getBranch(), bankCardRequest.getBankNum(), nameValue, idCardValue, bankCardRequest.getCardType());
            if (cardTypeEnum.isRelativityCard(bankCardRequest.getCardType())){
                return false;
            }
        }
        return false;
    }

    /**
     * 发送保存日志
     */
    private void sendBankCardLog(Long operateId, String operateName, Integer operateType, Long doctorId, boolean isUpdate, String remark) {
        Map<String, String> contentMaps = new HashMap<>(2);
        contentMaps.put("operation", isUpdate ? "修改银行卡" : "新增银行卡");
        contentMaps.put("remark", remark);
        HealthLog healthLog = HealthLog.builder()
                .tag(healthLogConfig.getLogTag())
                .source(HealthLogConstant.THEME_BANK_CARD)
                .businessId(doctorId.toString())
                .createdBy(operateName)
                .createdById(operateId.toString())
                .uploaderType(operateType)
                .createdAt(new Date())
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);

        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        mqMessageHandler.sendMsg(healthLogConfig.getLogTopic(), healthLogConfig.getLogTag(), baseMessage);
    }

    private void updateBankCard(BankCardRequest bankCardRequest, String name, String idCard, DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse, BankCard bankCard) {
        Bank bank = bankDao.get(bankCardRequest.getBankId());
        if (bank == null) {
            throw new BusinessException(ExceptionCodes.BALANCEPOINT_BANKID_NULL);
        }

        //3.1 检查银行卡号是否唯一
        if (!bankCard.getBankCardNum().equalsIgnoreCase(bankCardRequest.getBankNum())) {
            if (!checkBankNum(bankCardRequest.getBankNum())) {
                throw new BusinessException(Integer.parseInt(IdCardVerifyCodeEnum.ERROR_POPUP.getCode()), "该银行卡已经绑定其他账号，无法操作");
            }
        }
        //3.2 银行卡实名信息校验
        TencentApi.bankCardVerification(bankCardRequest.getDoctorId(), bankCardRequest.getBankNum(), idCard, name);

        //3.3 修改银行卡
        String remark = buildBankCardRemark(bankCard);
        //后期优化， created_at 为绑卡时间，后期增加绑卡时间字段
        if (!bankCard.getBankCardNum().equalsIgnoreCase(bankCardRequest.getBankNum())) {
            bankCard.setCreatedAt(new Date());
        }
        bankCard.setName(name);
        bankCard.setIdcard(idCard);
        bankCard.setBankCardNum(bankCardRequest.getBankNum());
        bankCard.setBankId(bankCardRequest.getBankId());
        bankCard.setBranch(bankCardRequest.getBranch());
        bankCard.setBankName(bank.getbName());
        bankCard.setCardType(bankCardRequest.getCardType());
        bankCard.setChangedAt(new Date());
        bankCardDao.update(bankCard);

        //4.发送存储日志

        sendBankCardLog(
                Optional.ofNullable(bankCardRequest.getOperateId()).orElse(doctorSimpleUserInfoResponse.getUcDoctorId()),
                Optional.ofNullable(bankCardRequest.getOperateName()).orElse(doctorSimpleUserInfoResponse.getName()),
                bankCardRequest.getOperateId() != null ? OperateTypeEnum.CMS.getCode() : OperateTypeEnum.DOCTOR.getCode(),
                Long.valueOf(doctorSimpleUserInfoResponse.getDoctorId()),
                true, remark);
    }

    /**
     * 检查银行卡号是否唯一
     */
    private Boolean checkBankNum(String bankCardNum) {
        LambdaQueryWrapper<BankCard> lambdaQueryWrapper = Wrappers.<BankCard>lambdaQuery()
                .eq(BankCard::getBankCardNum, bankCardNum)
                .ne(BankCard::getUserType, YesNoEnum.NO.getValue());
        List<BankCard> bankCards = bankCardMapper.selectList(lambdaQueryWrapper);
        return CollectionUtil.isEmpty(bankCards);
    }

    private static String getShortNum(String bankCardNum) {
        int preNum = NumberUtils.max(0, bankCardNum.length() - 4);
        return bankCardNum.substring(0, preNum).replaceAll("(\\d)", "*") + bankCardNum.substring(preNum);
    }

    private Result<Boolean> getContractExist(Doctor doctor) {
        Result<Boolean> contractResult = null;
        try {
            contractResult = ucUserContractFacade.getContractExist(doctor.getUcUserId(), SceneTypeEnum.LICENSE_COOPERATION.getCode());
            log.info("调用用户中心校验委托协议 paramUserId:{}, paramCode:{}, result:{}", doctor.getUcUserId(), SceneTypeEnum.LICENSE_COOPERATION.getCode(), contractResult.getData());
        } catch (Exception e) {
            log.error("调用用户中心校验委托协议失败 param:{}", doctor.getUcUserId(), e);
        }
        return contractResult;
    }

    private BankCard getBankCardById(Long bankCardId) {
        LambdaQueryWrapper<BankCard> lambdaQueryWrapper = Wrappers.<BankCard>lambdaQuery()
                .eq(BankCard::getId, bankCardId)
                .ne(BankCard::getUserType, YesNoEnum.NO.getValue())
                .last("limit 1");
        BankCard bankCard = bankCardMapper.selectOne(lambdaQueryWrapper);
        if (bankCard == null) {
            log.info("银行卡信息有误 bankCardId:{}", bankCardId);
            return new BankCard();
        }
        return bankCard;
    }

    private String buildBankCardRemark(BankCard bankCard){
        String template = "原银行卡类型：%s；开户姓名：%s；证件号：%s；开户银行：%s；开户行：%s；银行卡号：%s";
        return String.format(template,
                cardTypeEnum.getValueByCode(bankCard.getCardType()),
                bankCard.getName(),
                new SensitiveIdCardStrategy().desensitization(bankCard.getIdcard()),
                bankCard.getBankName(),
                bankCard.getBranch(),
                new SensitiveBankCardStrategy().desensitization(bankCard.getBankCardNum()));
    }

    private void repealBacklog(Long ucDoctorId) {
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_REPEAL.getValue())
                    .setBusinessId(ucDoctorId);
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
        } catch (Exception e) {
            log.error("关闭医生结算协议待办异常，businessId={}", ucDoctorId, e);
        }
    }
}

package com.naiterui.ehp.bs.cms.modules.bankCard.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Page;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.finance.model.enums.AuditStatusEnum;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.api.UcUserContractFacade;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.enums.ContractStatusEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.bankCard.dto.BankCardDTO;
import com.naiterui.ehp.bs.cms.modules.bankCard.enmus.CardTypeEnum;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardUpdateRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardDetailResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardExportResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardInfoResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.service.IBankCardService;
import com.naiterui.ehp.bs.cms.modules.oms.feign.LogFeign;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.HealthLogVO;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.settlement.response.OperateLogResponse;
import com.naiterui.ehp.bs.cms.modules.user.entity.Licence;
import com.naiterui.ehp.bs.cms.modules.user.mapper.BankCardMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.LicenceMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.UndeclaredThrowableException;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/26
 */
@Service
public class BankCardServiceImpl implements IBankCardService {

    @Autowired
    private BankCardMapper bankCardMapper;

    @Resource
    private ErpFacade erpInfo;

    @Resource
    private UcUserContractFacade ucUserContractFacade;

    @Value("${erp.page.size:300}")
    private Integer pagingErp;

    @Autowired
    private LicenceMapper licenceMapper;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private LogFeign logFeign;


    @Override
    public Page<BankCardResponse> bankcardList(BankCardRequest bankCardRequest) {
        List<BankCardDTO> bankCardList = bankCardMapper.getBankcardList(bankCardRequest);
        List<BankCardResponse> bankCardResponses = buildBankCardList(bankCardList);
        Long totalSize = bankCardMapper.getBankcardCount(bankCardRequest);
        Page<BankCardResponse> pageResult = new Page<>();
        pageResult.setDataList(bankCardResponses);
        pageResult.setTotalSize(totalSize.intValue());
        pageResult.setCurPage(bankCardRequest.getPageNo());
        pageResult.setPageSize(bankCardRequest.getPageSize());
        return pageResult;
    }

    @Override
    public void bankcardExport(BankCardRequest bankCardRequest, HttpServletRequest request, HttpServletResponse response) throws Exception{
        List<BankCardDTO> bankCardList = bankCardMapper.getBankcardExportList(bankCardRequest);
        List<BankCardExportResponse> bankCardExportResponses = buildBankCardExport(bankCardList);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("银行卡列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), BankCardExportResponse.class).sheet("银行卡列表").doWrite(bankCardExportResponses);
    }

    @Override
    public BankCardDetailResponse bankcardDetail(Long bankCardId) {

        BankCardDetailResponse response = new BankCardDetailResponse();
        BankCardDTO bankCardDTO = bankCardMapper.getBankcardById(bankCardId);

        Ensure.that(bankCardDTO).isNotNull().orThrowBusinessException("该银行卡不存在");

        BeanUtils.copyProperties(bankCardDTO, response);

        response.setCardTypeStr(CardTypeEnum.getValueByCode(bankCardDTO.getCardType()));


        //获取bd 信息
        Map<String, StaffInfoDTO> stringStaffInfoDTOMap = erpInfo(Lists.newArrayList(bankCardDTO));
        StaffInfoDTO staffInfoDTO = stringStaffInfoDTOMap.get(bankCardDTO.getErpId());
        if (Objects.nonNull(staffInfoDTO)){
            response.setBdDept(staffInfoDTO.getDptName());
            if (StringUtils.isNotBlank(bankCardDTO.getBdName())) {
                response.setBd(bankCardDTO.getBdName() + "(" + bankCardDTO.getErpId() +")");
            }
        }


        //获取亲属卡协议合同
        Result<List<UcContractDetailVO>> result = ucUserContractFacade.selectByTemplateCodeAndUserId(TemplateCodeEnum.RELATIVITY_CARD_AUTHORIZATION_AGREEMENT.getCode(), bankCardDTO.getDoctorUcUserId());
        if (result.isSuccess()){
            List<UcContractDetailVO> data = result.getData();
            List<UcContractDetailVO> list = data.stream().sorted(Comparator.comparing(UcContractDetailVO::getCreateTime).reversed()).collect(Collectors.toList());
            response.setAffiliatedContracts(list);
        }

        //获取操作日志
        response.setOperateLogs(getOperateRecordVOS(bankCardDTO.getDoctorId()));

        return response;

    }


    private List<OperateLogResponse> getOperateRecordVOS(Long doctorId) {
        List<OperateLogResponse> response = new ArrayList<>();
        //查询操作日志
        Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.THEME_BANK_CARD, doctorId.toString());
        if (data.isSuccess()) {
            for (HealthLogVO healthLogVO : data.getData()) {

                OperateLogResponse operateLogResponse = new OperateLogResponse();
                //获取操作人
                String createdBy = healthLogVO.getCreatedBy();

                operateLogResponse.setOperateName(createdBy);

                //获取备注
                String remark = healthLogVO.getContentMaps().get("remark");
                operateLogResponse.setRemarks(StringUtils.isNotBlank(remark) ? remark : "");

                //获取操作时间
                String createdAt = healthLogVO.getCreatedAt();
                operateLogResponse.setOperateTime(DateUtil.parseStrToDateTime(createdAt));

                //获取操作内容
                String operation = healthLogVO.getContentMaps().get("operation");
                operateLogResponse.setOperateContent(StringUtils.isNotBlank(operation) ? operation : "");

                response.add(operateLogResponse);
            }
        }
        return response;
    }



    @Override
    public void updateBankcard(BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException {
        //1.亲属卡类型校验证件号与原账号是否相同
        LambdaQueryWrapper<Licence> lambdaQueryWrapper = Wrappers.<Licence>lambdaQuery()
                .eq(Licence::getDoctorId, bankCardUpdateRequest.getDoctorId())
                .eq(Licence::getType, 4)
                .last("limit 1");
        Licence licence = licenceMapper.selectOne(lambdaQueryWrapper);
        if (licence == null || StrUtil.isEmpty(licence.getNumber())) {
            throw new BusinessException("用户信息异常");
        }
        if (CardTypeEnum.RELATIVITY_CARD.getCode().equals(bankCardUpdateRequest.getCardType()) && bankCardUpdateRequest.getIdCard().equals(licence.getNumber())) {
            throw new BusinessException("请选择非本人银行卡或修改银行卡类型为本人卡");
        }
        //2.保存银行卡
        try {
            doctorFeignClient.saveBankCardForCms(bankCardUpdateRequest);
        }catch (Exception e){
            throw new BusinessException(((UndeclaredThrowableException) e).getUndeclaredThrowable().getMessage());
        }
    }

    @Override
    public void addBankcard(BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException {
        //1.当前医生账号下是否已有银行卡
        checkBinding(bankCardUpdateRequest);

        //2.保存银行卡
        try {
            doctorFeignClient.saveBankCardForCms(bankCardUpdateRequest);
        }catch (Exception e){
            throw new BusinessException(((UndeclaredThrowableException) e).getUndeclaredThrowable().getMessage());
        }

    }

    private void checkBinding(BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException {
        LambdaQueryWrapper<Licence> lambdaQueryWrapper = Wrappers.<Licence>lambdaQuery()
                .eq(Licence::getDoctorId, bankCardUpdateRequest.getDoctorId())
                .eq(Licence::getType, 4)
                .last("limit 1");
        Licence licence = licenceMapper.selectOne(lambdaQueryWrapper);
        if (licence == null) {
            throw new BusinessException("该医生已绑定银行卡，不允许新增，仅允许编辑");
        }
        if (CardTypeEnum.RELATIVITY_CARD.getCode().equals(bankCardUpdateRequest.getCardType()) && bankCardUpdateRequest.getIdCard().equals(licence.getNumber())) {
            throw new BusinessException("请选择非本人银行卡");
        }
    }

    @Override
    public BankCardInfoResponse bankcardInfo(Long bankCardId, Long doctorId) throws BusinessException {
        try {
            BankCardInfoResponse bankCardInfoResponse = doctorFeignClient.bankcardInfo(bankCardId,doctorId);
            bankCardInfoResponse.setCuePhrases(StrUtil.EMPTY);
            return bankCardInfoResponse;
        }catch (Exception e){
            throw new BusinessException(((UndeclaredThrowableException) e).getUndeclaredThrowable().getMessage());
        }
    }

    /**
     * 封装银行卡列表响应体
     */
    private List<BankCardResponse> buildBankCardList(List<BankCardDTO> bankCardList) {
        List<BankCardResponse> bankCardResponses = new ArrayList<>();
        //批量获取销售信息
        Map<String, StaffInfoDTO> stringStaffInfoMap = erpInfo(bankCardList);
        for (BankCardDTO bankCardDTO : bankCardList) {
            StaffInfoDTO staffInfoDTO = stringStaffInfoMap.get(bankCardDTO.getErpId());
            BankCardResponse bankCardResponse = BeanUtil.toBean(bankCardDTO, BankCardResponse.class);
            bankCardResponse.setCardTypeStr(CardTypeEnum.getValueByCode(bankCardDTO.getCardType()));
            if (null != staffInfoDTO) {
                bankCardResponse.setBdDept(staffInfoDTO.getDptName());
            }
            if (StringUtils.isNotBlank(bankCardDTO.getBdName())) {
                bankCardResponse.setBd(bankCardDTO.getBdName() + "(" + bankCardDTO.getErpId() + ")");
            }
            bankCardResponses.add(bankCardResponse);
        }
        return bankCardResponses;
    }

    /**
     * 封装银行卡导出响应体
     */
    private List<BankCardExportResponse> buildBankCardExport(List<BankCardDTO> bankCardList) {
        List<BankCardExportResponse> bankCardExportResponses = new ArrayList<>();
        //批量获取销售信息
        Map<String, StaffInfoDTO> stringStaffInfoMap = erpInfo(bankCardList);
        //获取合同信息

        List<UcContractDetailVO> list = ucUserContractFacade.selectByTemplateCode(TemplateCodeEnum.RELATIVITY_CARD_AUTHORIZATION_AGREEMENT.getCode()).getData();
        Map<Long, Integer> contractMap = list.stream().sorted(Comparator.comparing(UcContractDetailVO::getCreateTime).reversed()).collect(Collectors.toMap(UcContractDetailVO::getUserId, UcContractDetailVO::getContractStatus, (k1, k2) -> k1));
        for (BankCardDTO bankCardDTO : bankCardList) {
            StaffInfoDTO staffInfoDTO = stringStaffInfoMap.get(bankCardDTO.getErpId());
            BankCardExportResponse bankCardResponse = BeanUtil.toBean(bankCardDTO, BankCardExportResponse.class);
            bankCardResponse.setCardTypeStr(CardTypeEnum.getValueByCode(bankCardDTO.getCardType()));
            bankCardResponse.setBankNum(bankCardResponse.getBankNum());
            if (null != staffInfoDTO) {
                bankCardResponse.setBdDept(staffInfoDTO.getDptName());
                bankCardResponse.setBdRegion(staffInfoDTO.getMajorAreaName());
            }
            if (StringUtils.isNotBlank(bankCardDTO.getBdName())) {
                bankCardResponse.setBd(bankCardDTO.getBdName());
            }
            if (bankCardDTO.getAgencyId() != null ) {
                bankCardResponse.setAgencyName(AgencyTypeEnum.getDescriptionByValue(bankCardDTO.getAgencyId()));
            }
            bankCardResponse.setTaxStatusStr(TaxStatusEnum.getDescriptionByValue(bankCardDTO.getTaxStatus()));
            bankCardResponse.setAuditStatusStr(AuditStatusEnum.getDescriptionByValue(bankCardDTO.getAuditStatus()));
            Integer contractStatus = contractMap.get(bankCardDTO.getDoctorUcUserId());
            bankCardResponse.setContractStatusStr(contractStatus != null ? ContractStatusEnum.getValueByCode(contractStatus) : "未签署");
            bankCardExportResponses.add(bankCardResponse);
        }
        return bankCardExportResponses;
    }

    /**
     * 批量获取销售信息
     */
    private Map<String, StaffInfoDTO> erpInfo(List<BankCardDTO> bankCardList) {
        List<String> erpIds = bankCardList.stream().filter(list -> null != list.getErpId()).collect(Collectors.toList()).stream().map(BankCardDTO::getErpId).collect(Collectors.toList());
        Map<String, StaffInfoDTO> stringStaffInfoMap = new HashMap<>();
        List<List<String>> partition = Lists.partition(erpIds, pagingErp);
        List<CompletableFuture<Map<String, StaffInfoDTO>>> futureTask = Lists.newArrayList();
        for (List<String> list : partition) {
            CompletableFuture<Map<String, StaffInfoDTO>> completableFuture = CompletableFuture.supplyAsync(() -> erpInfo.baseInfoList(list));
            futureTask.add(completableFuture);
        }
        futureTask.forEach(x -> stringStaffInfoMap.putAll(x.join()));
        return stringStaffInfoMap;
    }
}

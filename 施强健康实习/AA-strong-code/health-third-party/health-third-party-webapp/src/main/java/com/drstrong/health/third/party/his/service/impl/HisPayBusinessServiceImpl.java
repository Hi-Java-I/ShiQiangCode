package com.drstrong.health.third.party.his.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.order.OrderExtendResponse;
import com.drstrong.health.order.model.response.order.RecommDetailResponse;
import com.drstrong.health.payment.constants.ChannelType;
import com.drstrong.health.payment.constants.PayStatusEnum;
import com.drstrong.health.payment.model.request.inner.QueryTradeInfoRequest;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.model.response.inner.QueryByTradeSnBO;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.third.party.his.enums.HisApiErrorEnum;
import com.drstrong.health.third.party.his.service.HisPayBusinessService;
import com.drstrong.health.third.party.his.service.HisRemoteApiService;
import com.drstrong.health.third.party.his.service.plus.HisApiSelectPlusService;
import com.drstrong.health.third.party.model.his.enums.TradeStatusEnum;
import com.drstrong.health.third.party.model.his.request.OrderRefundConfirmRequest;
import com.drstrong.health.third.party.model.his.request.QueryAccountRequest;
import com.drstrong.health.third.party.model.his.request.QueryItemMatchRequest;
import com.drstrong.health.third.party.model.his.request.QueryOrgTipsRequest;
import com.drstrong.health.third.party.model.his.request.QueryPayResultRequest;
import com.drstrong.health.third.party.model.his.request.QueryUnsettleListRequest;
import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
import com.drstrong.health.third.party.model.his.vo.QueryAccountVO;
import com.drstrong.health.third.party.model.his.vo.QueryItemMatchVO;
import com.drstrong.health.third.party.model.his.vo.QueryOrgTipsResultVO;
import com.drstrong.health.third.party.model.his.vo.QueryPayResultVO;
import com.drstrong.health.third.party.model.his.vo.QueryUnsettleListVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2023/2/14 16:24
 */
@Service
@Slf4j
public class HisPayBusinessServiceImpl implements HisPayBusinessService {
	// 订单场景： ITNL_HOS -- 互联网医院订单
	private static final String SCENE = "ITNL_HOS";

	@Resource
	HisApiSelectPlusService hisApiSelectPlusService;

	@Resource
	HisRemoteApiService hisRemoteApiService;

	/**
	 * 4.1.9 查询患者账户信息
	 *
	 * @param queryAccountRequest
	 * @author liuqiuyi
	 * @date 2023/2/14 16:25
	 */
	@Override
	public QueryAccountVO queryAccount(QueryAccountRequest queryAccountRequest) {
		log.info("invoke queryAccount() param:{}", JSONUtil.toJsonStr(queryAccountRequest));
		// 1.查询根据身份证号,查询患者信息
		String idCard = queryAccountRequest.getCert_no();
		PatientVO patientVO = hisApiSelectPlusService.selectByIdCard(idCard);
		if (Objects.isNull(patientVO)) {
			throw new BusinessException(HisApiErrorEnum.USER_NO_EXIST);
		}
		QueryAccountVO queryAccountVO = QueryAccountVO.builder()
				.mdtrt_cert_type("02")
				.mdtrt_cert_no(idCard)
				.patient_type("01")
				.balance("0")
				.psn_cert_type("01")
				.cert_no(idCard)
				.psn_name(patientVO.getName())
				.account_type("01")
				.phone(patientVO.getPhone())
				.build();
		queryAccountVO.buildSuccessInfo();
		return queryAccountVO;
	}

	/**
	 * 4.1.10 查询患者待缴费费用列表
	 *
	 * @author liuqiuyi
	 * @date 2023/2/14 17:09
	 */
	@Override
	public QueryUnsettleListVO queryUnsettleList(QueryUnsettleListRequest queryUnsettleListRequest) {
		log.info("invoke queryUnsettleList() param:{}", JSONUtil.toJsonStr(queryUnsettleListRequest));
		String traceNo = queryUnsettleListRequest.getOrg_trace_no();
		String idCard = queryUnsettleListRequest.getCert_no();
		// 1.根据身份证号查询患者信息
		PatientVO patientVO = hisApiSelectPlusService.selectByIdCard(idCard);
		if (Objects.isNull(patientVO)) {
			throw new BusinessException(HisApiErrorEnum.USER_NO_EXIST);
		}
		// 2.调用支付服务换取 orderSn
		QueryTradeInfoRequest tradeInfoRequest = QueryTradeInfoRequest.builder()
				.ucUserId(patientVO.getUcUserId())
				.channelType(ChannelType.ALI_MOBILE_MEDICAL_PAY.getCode())
				.payStatus(PayStatusEnum.WAIT_PAY.getValue())
				.tradeStartTime(LocalDateTime.of(LocalDate.now(), LocalTime.MIN))
				.tradeEndTime(LocalDateTime.of(LocalDate.now(), LocalTime.MAX))
				.build();
		List<QueryByTradeSnBO> tradeSnBOList = hisApiSelectPlusService.queryTradeInfo(tradeInfoRequest);
		// 如果没有返回空值,不能抛错,否则会导致支付宝插件出现空白页面
		if (CollectionUtil.isEmpty(tradeSnBOList)) {
			log.error("该患者今天不存在待支付订单,或者订单不是待支付状态!查询条件为:{}", JSONUtil.toJsonStr(tradeInfoRequest));
			QueryUnsettleListVO queryUnsettleListVO = QueryUnsettleListVO.builder().unsettlelist(Lists.newArrayList()).build();
			queryUnsettleListVO.buildSuccessInfo();
			return queryUnsettleListVO;
		}
		// 如果入参中的traceNo不为空，说明是单个查询，需要进行筛选
		if (StrUtil.isNotBlank(traceNo)) {
			tradeSnBOList.removeIf(queryByTradeSnBO -> ObjectUtil.notEqual(queryByTradeSnBO.getTradeSn(), traceNo));
		}
		if (CollectionUtil.isEmpty(tradeSnBOList)) {
			log.error("根据入参中的值筛选后，该患者今天不存在待支付订单，或者订单不是待支付状态，参数为:{}", JSONUtil.toJsonStr(tradeInfoRequest));
			QueryUnsettleListVO queryUnsettleListVO = QueryUnsettleListVO.builder().unsettlelist(Lists.newArrayList()).build();
			queryUnsettleListVO.buildSuccessInfo();
			return queryUnsettleListVO;
		}
		// 3.通过 orderSn,查询订单信息
		Set<String> orderCombineSnList = tradeSnBOList.stream().map(QueryByTradeSnBO::getOrderSn).collect(Collectors.toSet());
		QueryOrderExtendRequest queryOrderExtendRequest = QueryOrderExtendRequest.builder().ucUserId(patientVO.getUcUserId()).orderCombineSnList(orderCombineSnList).build();
		OrderExtendResponse orderExtendResponse = hisApiSelectPlusService.queryOrderExtend(queryOrderExtendRequest);
		if (Objects.isNull(orderExtendResponse) || CollectionUtil.isEmpty(orderExtendResponse.getWesternRecommDetailResponseList())) {
			log.error("根据虚拟父订单号未查询到处方信息,查询参数为:{},返回结果为:{}", JSONUtil.toJsonStr(queryOrderExtendRequest), JSONUtil.toJsonStr(orderExtendResponse));
			throw new BusinessException(HisApiErrorEnum.RECOMM_IS_NULL);
		}
		// 5.组装参数返回
		return buildQueryUnsettleListVO(tradeSnBOList, orderExtendResponse.getWesternRecommDetailResponseList(), idCard, patientVO.getGender());
	}

	private QueryUnsettleListVO buildQueryUnsettleListVO(List<QueryByTradeSnBO> tradeSnBOList, List<RecommDetailResponse> westernRecommDetailResponseList, String idCard, Integer gender) {
		List<QueryUnsettleListVO.UnsettleVO> unsettleVOList = Lists.newArrayListWithCapacity(westernRecommDetailResponseList.size());
		// 根据虚拟父订单号分组，获取父订单号对应的处方信息
		Map<String, List<RecommDetailResponse>> orderCombineSnRecommDetailResponseListMap = westernRecommDetailResponseList.stream().collect(Collectors.groupingBy(RecommDetailResponse::getOrderCombineSn));
		// 循环今天的订单，并组装设值
		for (QueryByTradeSnBO queryByTradeSnBO : tradeSnBOList) {
			List<RecommDetailResponse> recommDetailResponseList = orderCombineSnRecommDetailResponseListMap.getOrDefault(queryByTradeSnBO.getOrderSn(), Lists.newArrayList());
			if (CollectionUtil.isEmpty(recommDetailResponseList)) {
				log.error("根据虚拟父订单未找到处方信息，请检查数据！虚拟父订单号为：{}", queryByTradeSnBO.getOrderSn());
				continue;
			}
			// 组装处方的诊断明细和药品信息
			List<QueryUnsettleListVO.DiagVO> diaglist = Lists.newArrayListWithCapacity(recommDetailResponseList.size());
			List<QueryUnsettleListVO.RtVO> rxlist = Lists.newArrayListWithCapacity(recommDetailResponseList.size());
			recommDetailResponseList.forEach(recommDetailResponse -> {
				String businessCreateTime = DateUtil.parseDateToString(recommDetailResponse.getBusinessCreateTime(), DateUtil.DATE_TIME_FORMAT);
				String deptId = recommDetailResponse.getDepartmentId().toString();
				String departmentName = recommDetailResponse.getDepartmentName();
				String doctorName = recommDetailResponse.getDoctorName();
				String doctorNationMedicalCode = recommDetailResponse.getDoctorNationMedicalCode();
				// 组装诊断明细
				for (int i = 0; i < recommDetailResponse.getDiagnosisDetailDTOList().size(); i++) {
					RecommDetailResponse.WesternDiagnosisDetailDTO westernDiagnosisDetailDTO = recommDetailResponse.getDiagnosisDetailDTOList().get(i);
					QueryUnsettleListVO.DiagVO diagVO = QueryUnsettleListVO.DiagVO.builder()
							.diag_srt_no(String.valueOf(i + 1))
							.diag_code(westernDiagnosisDetailDTO.getDiagnosisId().toString())
							.diag_name(westernDiagnosisDetailDTO.getName())
							.diag_dept(deptId)
							.diag_dept_name(departmentName)
							.dise_dor_name(doctorName)
							.dise_dor_no(doctorNationMedicalCode)
							.diag_time(businessCreateTime)
							.vali_flag("1")
							.maindiag_flag("0")
							.diag_type("1")
							.build();
					diaglist.add(diagVO);
				}
				// 组装处方明细,包含具体的药品
				recommDetailResponse.getMedicineDetailDTOList().forEach(westernMedicineDetailDTO -> {
					String prdDays = convertPrdDays(westernMedicineDetailDTO.getDrugCycle(), westernMedicineDetailDTO.getDrugCycleUnit());
					BigDecimal pric = BigDecimalUtil.F2Y(westernMedicineDetailDTO.getSalePrice());
					Integer quantity = westernMedicineDetailDTO.getQuantity();
					QueryUnsettleListVO.RtVO rtVo = QueryUnsettleListVO.RtVO.builder()
							.feedetl_sn(recommDetailResponse.getBusinessId() + "_" + westernMedicineDetailDTO.getSkuId())
							.medins_list_codg(westernMedicineDetailDTO.getSkuCode())
							.pric(pric.toString())
							.cnt(quantity.toString())
							.det_item_fee_sumamt(pric.multiply(new BigDecimal(quantity)).toString())
							.fee_ocur_time(businessCreateTime)
							.bilg_dr_name(doctorName)
							.bilg_dr_codg(doctorNationMedicalCode)
							.bilg_dept_codg(deptId)
							.bilg_dept_name(departmentName)
							.item_name(westernMedicineDetailDTO.getSkuName())
							.hi_item("Y")
							.item_emp(westernMedicineDetailDTO.getPackingUnit())
							.list_type("101")
							.used_frqu_dscr(westernMedicineDetailDTO.getMedicationDefaultUsageId().toString())
							.sin_dos_dscr(StrUtil.emptyToDefault(westernMedicineDetailDTO.getEachDosageCount(), "1"))
							.prd_days(prdDays)
							.medc_way_dscr(westernMedicineDetailDTO.getUsageMethod())
							.item_spec(westernMedicineDetailDTO.getSkuPackingSpec())
							.dos_form("")
							.emp_medc_emp(westernMedicineDetailDTO.getEachDoseUnit())
							.drug_to_int(westernMedicineDetailDTO.getQuantity().toString())
							.drug_to_int_emp(westernMedicineDetailDTO.getPackingUnit())
							.drug_medc_way_code(westernMedicineDetailDTO.getUsageMethod())
							.drug_cnt_days(prdDays)
							.build();
					rxlist.add(rtVo);
				});
			});
			// 组装最外层对象
			RecommDetailResponse recommDetailResponse = recommDetailResponseList.get(0);
			QueryUnsettleListVO.UnsettleVO unsettleVO = QueryUnsettleListVO.UnsettleVO.builder()
					.org_trace_no(queryByTradeSnBO.getTradeSn())
					.doc_trace_no(queryByTradeSnBO.getTradeSn())
					.patient_type("01")
					.mdtrt_cert_type("02")
					.mdtrt_cert_no(idCard)
					.cert_no(idCard)
					.gend(ObjectUtil.equal(gender, 1) ? "1" : "2")
					.dise_codg(CollectionUtil.isNotEmpty(diaglist) ? diaglist.get(0).getDiag_code() : "")
					.dise_name(CollectionUtil.isNotEmpty(diaglist) ? diaglist.get(0).getDiag_name() : "")
					.dept_code(recommDetailResponse.getDepartmentId().toString())
					.dept_name(recommDetailResponse.getDepartmentName())
					.atddr_no(recommDetailResponse.getDoctorNationMedicalCode())
					.dr_name(recommDetailResponse.getDoctorName())
					.chfpdr_no(recommDetailResponse.getDoctorNationMedicalCode())
					.chfpdr_name(recommDetailResponse.getDoctorName())
					.medfee_sumamt(BigDecimalUtil.F2Y(recommDetailResponse.getTotalAmount()).toString())
					.psn_setlway("01")
					.acct_used_flag("1")
					.med_type("11")
					.scene(SCENE)
					.diaglist(diaglist)
					.rxlist(rxlist)
					.begn_time(DateUtil.formatDate(recommDetailResponse.getB2cOrderCreateTime(), DateUtil.DATE_TIME_FORMAT))
					.build();
			unsettleVOList.add(unsettleVO);
		}
		QueryUnsettleListVO queryUnsettleListVO = QueryUnsettleListVO.builder().unsettlelist(unsettleVOList).build();
		queryUnsettleListVO.buildSuccessInfo();
		return queryUnsettleListVO;
	}

	/**
	 * 按照医保接口要求，对天数进行转换，取值范围为 1-99
	 */
	private String convertPrdDays(Double drugCycle, String drugCycleUnit) {
		if (ObjectUtil.isNull(drugCycle) || StrUtil.isBlank(drugCycleUnit)) {
			return "";
		}
		int day = 1;
		if (StrUtil.equals("天", drugCycleUnit)) {
			day = drugCycle.intValue();
		} else if (StrUtil.equals("周", drugCycleUnit)) {
			day = drugCycle.intValue() * 7;
		} else if (StrUtil.equals("月", drugCycleUnit)) {
			day = drugCycle.intValue() * 30;
		}
		if (day > 99) {
			day = 99;
		}
		return String.valueOf(day);
	}

	/**
	 * 4.1.11 机构结算确认
	 *
	 * @param rechargeSettleRequest
	 * @author liuqiuyi
	 * @date 2023/2/16 14:48
	 */
	@Override
	public void rechargeSettle(RechargeSettleRequest rechargeSettleRequest) {
		log.info("invoke rechargeSettle() param:{}", JSONUtil.toJsonStr(rechargeSettleRequest));
		// 1.调用支付服务换取 orderSn,并判断支付状态,如果订单不是待支付,抛错
		QueryByTradeSnBO queryByTradeSnBO = hisApiSelectPlusService.queryByTradeSn(rechargeSettleRequest.getOrg_trace_no());
		if (Objects.isNull(queryByTradeSnBO) || ObjectUtil.notEqual(PayStatusEnum.WAIT_PAY.getValue(), queryByTradeSnBO.getPayStatus())) {
			log.error("未查询到支付记录,或者订单不是待支付状态!查询结果为:{}", JSONUtil.toJsonStr(queryByTradeSnBO));
			throw new BusinessException(HisApiErrorEnum.ORDER_NO_EXIST);
		}
		// 2.判断订单金额是否相等
		BigDecimal orderTotalFree = BigDecimalUtil.F2Y(queryByTradeSnBO.getTotalFee());
		BigDecimal feeSumAmt = new BigDecimal(rechargeSettleRequest.getFeesum_amt());
		if (ObjectUtil.notEqual(feeSumAmt, orderTotalFree)) {
			log.error("订单已支付金额和待支付金额不相等!已支付金额为:{},待支付金额为:{}", rechargeSettleRequest.getFeesum_amt(), orderTotalFree);
			throw new BusinessException(HisApiErrorEnum.ORDER_FREE_NO_EQUAL);
		}
		// 3.调用原有的结算确认逻辑
		hisApiSelectPlusService.rechargeSettle(rechargeSettleRequest);
	}

	/**
	 * 4.1.14 结算结果查询
	 *
	 * @param queryPayResultRequest
	 * @author liuqiuyi
	 * @date 2023/2/16 17:53
	 */
	@Override
	public QueryPayResultVO queryPayResult(QueryPayResultRequest queryPayResultRequest) {
		log.info("invoke queryPayResult() param:{}", JSONUtil.toJsonStr(queryPayResultRequest));
		// 1.根据 tradeSn 获取虚拟订单号
		QueryByTradeSnBO queryByTradeSnBO = hisApiSelectPlusService.queryByTradeSn(queryPayResultRequest.getOrg_trace_no());
		Assert.isTrue(Objects.nonNull(queryByTradeSnBO), () -> new BusinessException(HisApiErrorEnum.ORDER_NO_EXIST));
		// 2.判断是否属于当前查询人
		PatientVO patientVO = hisApiSelectPlusService.selectByIdCard(queryPayResultRequest.getMdtrt_cert_no());
		if (Objects.isNull(patientVO) || !Objects.equals(patientVO.getUcUserId(), queryByTradeSnBO.getPayerUcUserId())) {
			throw new BusinessException(HisApiErrorEnum.PERMISSION_DENIED);
		}
		// 3.获取支付结果
		PayQueryResultBO payQueryResultBO = hisApiSelectPlusService.payQuery(queryByTradeSnBO.getOrderSn());
		QueryPayResultVO queryPayResultVO = QueryPayResultVO.builder()
				.org_trace_no(queryPayResultRequest.getOrg_trace_no())
				.trade_status(Objects.equals(payQueryResultBO.getPayStatus(), 0) ? TradeStatusEnum.SUCCESS.getName() : TradeStatusEnum.FAIL.getName())
				.build();
		queryPayResultVO.buildSuccessInfo();
		return queryPayResultVO;
	}

	/**
	 * 4.1.16 机构退款确认
	 *
	 * @param orderRefundConfirmRequest
	 * @author liuqiuyi
	 * @date 2023/2/17 11:20
	 */
	@Override
	public void refundConfirm(OrderRefundConfirmRequest orderRefundConfirmRequest) {
		log.info("invoke refundConfirm() param:{}", JSONUtil.toJsonStr(orderRefundConfirmRequest));
		hisApiSelectPlusService.hisRefundCallback(orderRefundConfirmRequest);
	}

	/**
	 * 4.1.19查询机构提醒
	 *
	 * @param queryOrgTipsRequest
	 * @author liuqiuyi
	 * @date 2023/2/27 20:59
	 */
	@Override
	public QueryOrgTipsResultVO queryOrgTips(QueryOrgTipsRequest queryOrgTipsRequest) {
		// 本期不涉及到这块内容,但是接口一定要提供,只是返回值为空,后续根据业务情况添加
		QueryOrgTipsResultVO queryOrgTipsResultVO = QueryOrgTipsResultVO.builder().build();
		queryOrgTipsResultVO.buildSuccessInfo();
		return queryOrgTipsResultVO;
	}
}

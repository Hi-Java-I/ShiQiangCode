package com.naiterui.ehp.bs.cms.modules.healthmall.incentive;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.product.model.dto.product.SkuBaseDTO;
import com.drstrong.health.product.model.enums.OwnershipTypeEnum;
import com.drstrong.health.product.model.request.incentive.SaveAgreementSkuPolicyRequest;
import com.drstrong.health.product.model.request.incentive.SaveEarningNameRequest;
import com.drstrong.health.product.model.request.incentive.SaveOrUpdateSkuPolicyRequest;
import com.drstrong.health.product.model.request.sku.SaveOrUpdatePrescriptionRecommendPolicyRequest;
import com.drstrong.health.product.model.response.incentive.PackageIncentivePolicyDetailVO;
import com.drstrong.health.product.model.response.incentive.SkuIncentivePolicyDetailVO;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.drstrong.health.product.model.response.incentive.excel.PackageIncentivePolicyDetailExcelVO;
import com.drstrong.health.product.model.response.incentive.excel.SkuIncentivePolicyDetailExcelVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.incentive.IncentiveManageRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.activty.PackagePolicyDetailToExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.sku.SkuPolicyDetailToExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.request.AgreementSkuPolicyRequest;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IAssistantFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/6/7 15:33
 */
@RestController
@RequestMapping("/auth/store/incentive")
@Slf4j
@Api(tags = {"激励政策管理"}, description = "激励政策管理")
public class IncentiveManageController {
	@Resource
	IncentiveManageRemoteApi incentiveManageRemoteApi;

	@Resource
	IPrescriptionFeignClient prescriptionFeignClient;

	@Resource
	IAssistantFeignClient assistantFeignClient;

	@Resource
	DoctorMapper doctorMapper;

	@ApiOperation("收益名称保存")
	@PostMapping({"/save/earning-name"})
	@PreAuthorize("hasPermission(authenticated,'store:incentive:save:earningName')")
	ResultVO<Void> saveEarningName(@RequestBody @Valid SaveEarningNameRequest saveEarningNameRequest) {
		JwtUser user = UserUtils.getUser();
		saveEarningNameRequest.setOperatorId(user.getId());
		saveEarningNameRequest.setOperatorName(user.getUsername());
		return incentiveManageRemoteApi.saveEarningName(saveEarningNameRequest);
	}

	@ApiOperation("sku激励政策保存或更新")
	@PostMapping({"/save-or-update/sku/policy"})
	@PreAuthorize("hasPermission(authenticated,'store:incentive:saveOrUpdate:skuPolicy')")
	ResultVO<Void> saveOrUpdateSkuPolicy(@RequestBody @Valid SaveOrUpdateSkuPolicyRequest saveOrUpdateSkuPolicyRequest) {
		JwtUser user = UserUtils.getUser();
		saveOrUpdateSkuPolicyRequest.setOperatorId(user.getId());
		saveOrUpdateSkuPolicyRequest.setOperatorName(user.getUsername());
		return incentiveManageRemoteApi.saveOrUpdateSkuPolicy(saveOrUpdateSkuPolicyRequest);
	}

	@ApiOperation("查询sku激励政策")
	@GetMapping({"/query/sku/policy"})
	@PreAuthorize("hasPermission(authenticated,'store:incentive:query:skuPolicy')")
	ResultVO<SkuIncentivePolicyDetailVO> queryPolicyDetailBySkuCode(@RequestParam("skuCode") String skuCode) {
		return incentiveManageRemoteApi.queryPolicyDetailBySkuCode(skuCode);
	}

	@ApiOperation("套餐激励政策保存或更新")
	@PostMapping({"/save-or-update/package/policy"})
	@PreAuthorize("hasPermission(authenticated,'store:incentive:saveOrUpdate:packagePolicy')")
	ResultVO<Void> saveOrUpdatepackagePolicy(@RequestBody @Valid SaveOrUpdateSkuPolicyRequest saveOrUpdateSkuPolicyRequest) {
		JwtUser user = UserUtils.getUser();
		saveOrUpdateSkuPolicyRequest.setOperatorId(user.getId());
		saveOrUpdateSkuPolicyRequest.setOperatorName(user.getUsername());
		return incentiveManageRemoteApi.saveOrUpdatePackagePolicy(saveOrUpdateSkuPolicyRequest);
	}

	@ApiOperation("查询套餐激励政策")
	@GetMapping({"/query/package/policy"})
	@PreAuthorize("hasPermission(authenticated,'store:incentive:query:packagePolicy')")
	ResultVO<PackageIncentivePolicyDetailVO> queryPolicyDetailByPackageCode(@RequestParam("packageCode") String packageCode) {
		return incentiveManageRemoteApi.queryPolicyDetailByPackageCode(packageCode);
	}

	@ApiOperation("查询所有的套餐激励政策信息并导出")
	@PostMapping("/all/package/policy/export")
	@PreAuthorize("hasPermission(authenticated,'store:incentive:packagePolicy:export')")
	public void queryAllPackagePolicyDetailToExcel(@RequestBody SkuBaseDTO skuBaseDTO, HttpServletResponse response) throws Exception {
		Long backCategoryId = skuBaseDTO.getBackCategoryId();
		Long storeId = skuBaseDTO.getStoreId();
		if (Objects.isNull(backCategoryId) || Objects.isNull(storeId)) {
			throw new BusinessException("参数不能为空!");
		}
		ResultVO<PackageIncentivePolicyDetailExcelVO> packageIncentivePolicyDetailExcelVOResultVO = incentiveManageRemoteApi.queryAllPackagePolicyDetailToExcelVO(storeId, skuBaseDTO.getBackCategoryId());
		if (Objects.isNull(packageIncentivePolicyDetailExcelVOResultVO)
				|| Objects.isNull(packageIncentivePolicyDetailExcelVOResultVO.getData())
				|| CollectionUtils.isEmpty(packageIncentivePolicyDetailExcelVOResultVO.getData().getPackageIncentivePolicyDetailVOList())) {
			log.info("要导出的数据为空,请求的入参为:{}", JSONUtil.toJsonStr(backCategoryId));
			throw new RuntimeException("未查询到需要导出的数据");
		}
		PackageIncentivePolicyDetailExcelVO data = packageIncentivePolicyDetailExcelVOResultVO.getData();
		//组装参数,设置 excel 头和文件名
		PackagePolicyDetailToExcel packagePolicyDetailToExcel = PackagePolicyDetailToExcel.builder()
				.packageIncentivePolicyDetailExcelVO(data).build()
				.buildFileNameByProductType().buildHeader();
		//写出文件
		response.setContentType("application/vnd.ms-excel");
		response.setCharacterEncoding("utf-8");
		String fileName = URLEncoder.encode(packagePolicyDetailToExcel.getFileName(), "UTF-8");
		WriteSheet writeSheet = EasyExcel.writerSheet(0, packagePolicyDetailToExcel.getFileName()).build();
		response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
		// 创建居中样式
		WriteCellStyle centerCellStyle = new WriteCellStyle();
		centerCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
		centerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		EasyExcel.write(response.getOutputStream())
				.registerWriteHandler(new SimpleColumnWidthStyleStrategy(30))
				.registerWriteHandler(new HorizontalCellStyleStrategy(centerCellStyle, centerCellStyle))
				.head(packagePolicyDetailToExcel.getAllHeaderNames())
				.sheet(0, writeSheet.getSheetName())
				.doWrite(packagePolicyDetailToExcel.buildDataList());
	}

	@ApiOperation("查询所有的 sku 激励政策信息并导出")
	@PostMapping("/all/sku/policy/export")
	@PreAuthorize("hasPermission(authenticated,'store:incentive:skuPolicy:export')")
	public void queryAllSkuPolicyDetailToExcel(@RequestBody SkuBaseDTO skuBaseDTO, HttpServletResponse response) throws Exception {
		Long backCategoryId = skuBaseDTO.getBackCategoryId();
		Long storeId = skuBaseDTO.getStoreId();
		if (Objects.isNull(backCategoryId) || Objects.isNull(storeId)) {
			throw new BusinessException("参数不能为空!");
		}
		// 1.调用远程接口,获取结果
		ResultVO<SkuIncentivePolicyDetailExcelVO> skuIncentivePolicyDetailExcelVOResultVo = incentiveManageRemoteApi.queryAllSkuPolicyDetailToExcelVO(storeId, skuBaseDTO.getBackCategoryId());
		if (Objects.isNull(skuIncentivePolicyDetailExcelVOResultVo)
				|| Objects.isNull(skuIncentivePolicyDetailExcelVOResultVo.getData())
				|| CollectionUtils.isEmpty(skuIncentivePolicyDetailExcelVOResultVo.getData().getSkuIncentivePolicyDetailVOList())) {
			log.info("要导出的数据为空,请求的入参为:{}", JSONUtil.toJsonStr(backCategoryId));
			throw new RuntimeException("未查询到需要导出的数据");
		}
		SkuIncentivePolicyDetailExcelVO skuIncentivePolicyDetailExcelVO = skuIncentivePolicyDetailExcelVOResultVo.getData();
		// 2.组装参数,设置 excel 头和文件名
		SkuPolicyDetailToExcel skuPolicyDetailToExcel = SkuPolicyDetailToExcel.builder()
				.skuIncentivePolicyDetailExcelVO(skuIncentivePolicyDetailExcelVO).build()
				.buildFileNameByProductType().buildHeader();
		// 3.写出文件
		response.setContentType("application/vnd.ms-excel");
		response.setCharacterEncoding("utf-8");
		String fileName = URLEncoder.encode(skuPolicyDetailToExcel.getFileName(), "UTF-8");
		response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
		// 创建居中样式
		WriteCellStyle centerCellStyle = new WriteCellStyle();
		centerCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
		centerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		EasyExcel.write(response.getOutputStream())
				.registerWriteHandler(new SimpleColumnWidthStyleStrategy(20))
				.registerWriteHandler(new HorizontalCellStyleStrategy(centerCellStyle, centerCellStyle))
				.head(skuPolicyDetailToExcel.getAllHeaderNames())
				.sheet(skuPolicyDetailToExcel.getFileName())
				.doWrite(skuPolicyDetailToExcel.buildDataList());
	}

	@ApiOperation("保存或者更新协定方sku的政策信息，协定方合规化需要")
	@PostMapping("/save-or-update/agreement/policy")
	@PreAuthorize("hasPermission(authenticated,'saveOrUpdate:agreement:policy')")
	public ResultVO<Void> saveOrUpdateAgreementSkuPolicy(@RequestBody @Valid SaveAgreementSkuPolicyRequest saveAgreementSkuPolicyRequest) {
		JwtUser user = UserUtils.getUser();
		saveAgreementSkuPolicyRequest.setOperatorId(user.getId());
		saveAgreementSkuPolicyRequest.setOperatorName(user.getUsername());
		if (ObjectUtil.equals(saveAgreementSkuPolicyRequest.getOwnershipType(), OwnershipTypeEnum.DOCTOR.getCode())) {
			ProtocolPrescriptionDTO dto = new ProtocolPrescriptionDTO();
			dto.setPrescriptionSn(saveAgreementSkuPolicyRequest.getSkuCode());
			dto.setSourceUcId(saveAgreementSkuPolicyRequest.getUcDoctorId());
			dto.setOperatorUcId(user.getId());
			Boolean result = prescriptionFeignClient.updateSourceUcIdByPrescriptionSn(dto);
			if (Objects.isNull(result) || Objects.equals(Boolean.FALSE, result)) {
				throw new BusinessException("新增或者修改sku政策信息失败");
			}
		}
		return incentiveManageRemoteApi.saveOrUpdateAgreementSkuPolicy(saveAgreementSkuPolicyRequest);
	}

	@ApiOperation("保存或者更新协定方sku的政策信息，协定方合规化需要")
	@PostMapping("/save-or-update/agreement/policy/new")
	@PreAuthorize("hasPermission(authenticated,'saveOrUpdate:agreement:policy')")
	public ResultVO<Void> saveOrUpdateAgreementSkuPolicyNew(@RequestBody @Valid AgreementSkuPolicyRequest saveAgreementSkuPolicyRequest) {
		if (saveAgreementSkuPolicyRequest.getSourceType() == 3) {
			saveAgreementSkuPolicyRequest.setDoctorId(doctorMapper.getIdByUcUserId(saveAgreementSkuPolicyRequest.getUcDoctorId()));
			assistantFeignClient.handleIntendedDoctorForManager(saveAgreementSkuPolicyRequest.getDoctorId(), YesNoEnum.YES.getValue());
		}
		this.saveOrUpdateAgreementSkuPolicy(saveAgreementSkuPolicyRequest);
		return ResultVO.success();
	}

	@ApiOperation("查询协定方sku激励政策，协定方合规化需要")
	@GetMapping("/query/agreement/policy")
	@PreAuthorize("hasPermission(authenticated,'query:agreement:policy')")
	public ResultVO<SkuPolicyDetailVO> queryAgreementSkuPolicy(@RequestParam(value = "skuCode") String skuCode,
															   @RequestParam(value = "agencyId", required = false) Long agencyId,
															   @RequestParam(value = "storeId", required = false) Long storeId) {
		return incentiveManageRemoteApi.queryAgreementSkuPolicy(skuCode, agencyId, storeId);
	}

	@ApiOperation("保存或者更新推荐处方的政策信息")
	@PostMapping("/save-or-update/prescription-recommend/policy")
	@PreAuthorize("hasPermission(authenticated,'saveOrUpdate:prescriptionRecommend:policy')")
	public ResultVO<Void> saveOrUpdatePrescriptionRecommendPolicy(@RequestBody @Valid SaveOrUpdatePrescriptionRecommendPolicyRequest saveOrUpdatePrescriptionRecommendPolicyRequest) {
		JwtUser user = UserUtils.getUser();
		saveOrUpdatePrescriptionRecommendPolicyRequest.setOperatorId(user.getId());
		saveOrUpdatePrescriptionRecommendPolicyRequest.setOperatorName(user.getUsername());
		incentiveManageRemoteApi.saveOrUpdatePrescriptionRecommendPolicy(saveOrUpdatePrescriptionRecommendPolicyRequest);
		return ResultVO.success();
	}
}

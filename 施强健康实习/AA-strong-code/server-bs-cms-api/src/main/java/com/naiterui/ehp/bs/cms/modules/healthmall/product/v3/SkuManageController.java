package com.naiterui.ehp.bs.cms.modules.healthmall.product.v3;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.drstrong.health.product.model.dto.product.StoreSkuDetailDTO;
import com.drstrong.health.product.model.request.chinese.UpdateSkuStateRequest;
import com.drstrong.health.product.model.request.medicine.MedicineSpecRequest;
import com.drstrong.health.product.model.request.product.v3.ProductManageQueryRequest;
import com.drstrong.health.product.model.request.product.v3.SaveOrUpdateStoreSkuRequest;
import com.drstrong.health.product.model.request.product.v3.ScheduledSkuUpDownRequest;
import com.drstrong.health.product.model.request.sku.SkuOperationLogRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.medicine.MedicineSpecVO;
import com.drstrong.health.product.model.response.product.ProductOperationLogVO;
import com.drstrong.health.product.model.response.product.v3.AgreementSkuInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.SkuManageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.sku.SkuInfoVoExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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
 * @date 2023/6/13 15:29
 */
@RestController
@RequestMapping("/auth/store/sku")
@Slf4j
public class SkuManageController {

	@Resource
	SkuManageRemoteApi skuManageRemoteApi;

	@ApiOperation("sku管理页面查询")
	@PostMapping({"/page/query"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:page:query')")
	ResultVO<PageVO<AgreementSkuInfoVO>> pageQuerySkuManageInfo(@RequestBody ProductManageQueryRequest productManageQueryRequest) {
		return skuManageRemoteApi.pageQuerySkuManageInfo(productManageQueryRequest);
	}

	@ApiOperation("sku管理页面查询后导出")
	@PostMapping({"/query/all/export"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:query:export')")
	public void listSkuManageInfo(@RequestBody ProductManageQueryRequest productManageQueryRequest, HttpServletResponse response) throws Exception {
		// 1.调用远程接口,获取结果
		ResultVO<List<AgreementSkuInfoVO>> listResultVO = skuManageRemoteApi.listSkuManageInfo(productManageQueryRequest);
		if (Objects.isNull(listResultVO) || CollectionUtils.isEmpty(listResultVO.getData())) {
			log.info("要导出的数据为空,请求的入参为:{}", JSONUtil.toJsonStr(productManageQueryRequest));
			throw new RuntimeException("未查询到需要导出的数据");
		}
		// 2.组装参数,设置文件名
		SkuInfoVoExcel skuInfoVoExcel = SkuInfoVoExcel.builder()
				.productType(productManageQueryRequest.getProductType())
				.resultDataList(listResultVO.getData()).build();
		// 3.写出文件
		response.setContentType("application/vnd.ms-excel");
		response.setCharacterEncoding("utf-8");
		String fileName = URLEncoder.encode(skuInfoVoExcel.buildFileNameByProductType(), "UTF-8");
		response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
		WriteSheet writeSheet = EasyExcel.writerSheet(0, SkuInfoVoExcel.WESTERN_FILE_NAME).build();
		EasyExcel.write(response.getOutputStream())
				.registerWriteHandler(new SimpleColumnWidthStyleStrategy(20))
				.head(skuInfoVoExcel.buildHeader())
				.sheet(0, writeSheet.getSheetName())
				.doWrite(skuInfoVoExcel.buildDataList());
	}

	@ApiOperation("保存或更新店铺的 sku 信息(不包含中药)")
	@PostMapping({"/save-or-update"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:saveOrUpdate')")
	ResultVO<Void> saveOrUpdateStoreProduct(@RequestBody @Valid SaveOrUpdateStoreSkuRequest saveOrUpdateStoreProductRequest) {
		JwtUser user = UserUtils.getUser();
		saveOrUpdateStoreProductRequest.setOperatorId(user.getId());
		saveOrUpdateStoreProductRequest.setOperatorName(user.getUsername());
		return skuManageRemoteApi.saveOrUpdateStoreProduct(saveOrUpdateStoreProductRequest);
	}

	@ApiOperation("根据skuCode查询详情(不包含中药)")
	@GetMapping("/query/by-code")
	@PreAuthorize("hasPermission(authenticated,'store:sku:query:byCode')")
	ResultVO<StoreSkuDetailDTO> queryDetailByCode(@RequestParam("skuCode") String skuCode) {
		return skuManageRemoteApi.queryDetailByCode(skuCode);
	}

	@ApiOperation("批量上下架(不包含中药)")
	@PostMapping({"/update/sku-status"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:update:skuStatus')")
	ResultVO<Void> updateSkuStatus(@RequestBody @Valid UpdateSkuStateRequest updateSkuStateRequest) {
		JwtUser user = UserUtils.getUser();
		updateSkuStateRequest.setOperatorId(user.getId());
		updateSkuStateRequest.setOperatorName(user.getUsername());
		return skuManageRemoteApi.updateSkuStatus(updateSkuStateRequest);
	}

	@ApiOperation("预约上下架(不包含中药)")
	@PostMapping({"/scheduled/up-or-down"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:scheduled:upOrDown')")
	ResultVO<Void> scheduledSkuUpDown(@RequestBody @Valid ScheduledSkuUpDownRequest scheduledSkuUpDownRequest) {
		JwtUser user = UserUtils.getUser();
		scheduledSkuUpDownRequest.setOperatorId(user.getId());
		scheduledSkuUpDownRequest.setOperatorName(user.getUsername());
		return skuManageRemoteApi.scheduledSkuUpDown(scheduledSkuUpDownRequest);
	}

	@ApiOperation("更新sku排序")
	@GetMapping({"/update/sku-sort"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:update:sku-sort')")
	ResultVO<Void> updateSkuSort(@RequestParam("skuCode") String skuCode, @RequestParam("sort") Integer sort) {
		JwtUser user = UserUtils.getUser();
		return skuManageRemoteApi.updateSkuSort(skuCode,sort);
	}

	@ApiOperation("操作日志分页查询")
	@PostMapping({"/operationLog/pageQuery"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:update:operationLog-pageQuery')")
	ResultVO<PageVO<ProductOperationLogVO>> queryProductOperationLogByPage(@RequestBody SkuOperationLogRequest skuOperationLogRequest) {
		return skuManageRemoteApi.queryProductOperationLogByPage(skuOperationLogRequest);
	}

	@ApiOperation("操作日志详情")
	@GetMapping({"/log/detail"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:update:operationLog-detail')")
	ResultVO<StoreSkuDetailDTO> querySkuOperationLogDetail(@RequestParam("skuCode") String skuCode, @RequestParam("logId") String logId) {
		return skuManageRemoteApi.querySkuOperationLogDetail(skuCode, logId);
	}

	@ApiOperation("规格分页")
	@PostMapping({"/spec/info/page"})
	@PreAuthorize("hasPermission(authenticated,'store:sku:update:spec-pageQuery')")
	public ResultVO<PageVO<MedicineSpecVO>> queryMedicineSpecInfoPage(@RequestBody MedicineSpecRequest medicineRequest) {
		return skuManageRemoteApi.queryMedicineSpecInfoPage(medicineRequest);
	}
}

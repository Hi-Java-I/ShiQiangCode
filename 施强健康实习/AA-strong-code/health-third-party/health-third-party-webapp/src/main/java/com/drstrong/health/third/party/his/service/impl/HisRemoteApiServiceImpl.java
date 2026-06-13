package com.drstrong.health.third.party.his.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.third.party.his.constant.HisApiUriConstant;
import com.drstrong.health.third.party.his.service.HisRemoteApiService;
import com.drstrong.health.third.party.his.service.plus.HisApiSelectPlusService;
import com.drstrong.health.third.party.his.utils.HisHttpUtils;
import com.drstrong.health.third.party.model.his.request.CheckTradeDetRequest;
import com.drstrong.health.third.party.model.his.request.CheckTradeRequest;
import com.drstrong.health.third.party.model.his.request.DepartmentSyncRequest;
import com.drstrong.health.third.party.model.his.request.DiagnosisSyncRequest;
import com.drstrong.health.third.party.model.his.request.DrugSyncRequest;
import com.drstrong.health.third.party.model.his.request.FrequencySyncRequest;
import com.drstrong.health.third.party.model.his.request.OrderRefundRequest;
import com.drstrong.health.third.party.model.his.request.QueryHisPayResultRequest;
import com.drstrong.health.third.party.model.his.request.QueryItemMatchRequest;
import com.drstrong.health.third.party.model.his.request.QueryRefundResultRequest;
import com.drstrong.health.third.party.model.his.request.SubmitOrderRequest;
import com.drstrong.health.third.party.model.his.vo.CheckTradeDetResultVO;
import com.drstrong.health.third.party.model.his.vo.HisApiResponseCommonVO;
import com.drstrong.health.third.party.model.his.vo.OrderRefundVO;
import com.drstrong.health.third.party.model.his.vo.QueryHisPayResultVO;
import com.drstrong.health.third.party.model.his.vo.QueryItemMatchVO;
import com.drstrong.health.third.party.model.his.vo.QueryRefundResultVO;
import com.drstrong.health.third.party.model.his.vo.SubmitOrderVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/2/8 17:34
 */
@Slf4j
@Service
public class HisRemoteApiServiceImpl implements HisRemoteApiService {
	private static final String TMP = "/tmp/his_";

	private static final String CSV = ".csv";

	private static final String ZIP = ".zip";

	@Resource
	HisHttpUtils hisHttpUtils;

	@Resource
	HisApiSelectPlusService hisApiSelectPlusService;

	/**
	 * 4.1.1 疾病与诊断目录 同步
	 *
	 * @param diagnosisSyncDTO 诊断信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@Override
	public void diagnosisSync(DiagnosisSyncRequest diagnosisSyncDTO) {
		hisHttpUtils.execute(diagnosisSyncDTO, HisApiUriConstant.DIAGNOSIS_SYNC, HisApiResponseCommonVO.class);
	}

	/**
	 * 4.1.2 药品目录 同步
	 *
	 * @param drugSyncDTO 药品信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@Override
	public void drugSync(DrugSyncRequest drugSyncDTO) {
		hisHttpUtils.execute(drugSyncDTO, HisApiUriConstant.DRUG_SYNC, HisApiResponseCommonVO.class);
	}

	/**
	 * 4.1.6 科室信息 同步
	 *
	 * @param departmentSyncDTO 科室信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@Override
	public void departmentSync(DepartmentSyncRequest departmentSyncDTO) {
		hisHttpUtils.execute(departmentSyncDTO, HisApiUriConstant.DEPARTMENT_SYNC, HisApiResponseCommonVO.class);
	}

	/**
	 * 4.1.7 频次信息 同步
	 *
	 * @param frequencySyncDTO 频次信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@Override
	public void frequencySync(FrequencySyncRequest frequencySyncDTO) {
		hisHttpUtils.execute(frequencySyncDTO, HisApiUriConstant.FREQUENCY_SYNC, HisApiResponseCommonVO.class);
	}

	/**
	 * 4.1.8 支付下单
	 *
	 * @param submitOrderRequest 提交订单
	 * @return 响应结果
	 * @author liuqiuyi
	 * @date 2023/2/9 15:57
	 */
	@Override
	public SubmitOrderVO submitOrder(SubmitOrderRequest submitOrderRequest) {
		SubmitOrderVO submitOrderVO = hisHttpUtils.execute(submitOrderRequest, HisApiUriConstant.API_ORDER, SubmitOrderVO.class);
		submitOrderVO.setOrgId(hisHttpUtils.getMedOrgId());
		return submitOrderVO;
	}

	/**
	 * 4.1.12 退款申请
	 *
	 * @param orderRefundRequest
	 * @author liuqiuyi
	 * @date 2023/2/9 17:18
	 */
	@Override
	public OrderRefundVO orderRefund(OrderRefundRequest orderRefundRequest) {
		return hisHttpUtils.execute(orderRefundRequest, HisApiUriConstant.API_REFUND, OrderRefundVO.class);
	}

	/**
	 * 4.1.13 查询退款结果
	 *
	 * @param queryRefundResultRequest
	 * @author liuqiuyi
	 * @date 2023/2/9 17:19
	 */
	@Override
	public QueryRefundResultVO queryRefundResult(QueryRefundResultRequest queryRefundResultRequest) {
		return hisHttpUtils.execute(queryRefundResultRequest, HisApiUriConstant.API_QUERY_REFUND_RESULT, QueryRefundResultVO.class);
	}

	/**
	 * 4.1.15 订单支付结果查询
	 *
	 * @param queryHisPayResultRequest
	 * @author liuqiuyi
	 * @date 2023/2/9 17:19
	 */
	@Override
	public QueryHisPayResultVO queryPayResult(QueryHisPayResultRequest queryHisPayResultRequest) {
		return hisHttpUtils.execute(queryHisPayResultRequest, HisApiUriConstant.API_QUERY_PAY_RESULT, QueryHisPayResultVO.class);
	}

	/**
	 * 4.1.17 费用结算对总账
	 *
	 * @param checkTradeRequest
	 * @author liuqiuyi
	 * @date 2023/2/9 17:22
	 */
	@Override
	public void checkTrade(CheckTradeRequest checkTradeRequest) {
		hisHttpUtils.execute(checkTradeRequest, HisApiUriConstant.API_CHECK_TRADE, HisApiResponseCommonVO.class);
	}

	/**
	 * 4.1.18 费用结算对明细账
	 *
	 * @param checkTradeDetRequest 对账入参
	 * @author liuqiuyi
	 * @date 2023/3/6 11:37
	 */
	@Override
	public CheckTradeDetResultVO checkTradeDet(CheckTradeDetRequest checkTradeDetRequest) throws Exception {
		// 1.调用his接口获取对账文件压缩包并解压
		String zipString = hisHttpUtils.executeToByte(checkTradeDetRequest, HisApiUriConstant.API_CHECK_TRADE_DET);
		// 2.写到本地文件中
		String fileName = DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_TIME_FORMAT_MIN);
		File file = new File(TMP + fileName + "/" + fileName + ZIP);

		InputStream inputStream = null;
		try {
			// 写入本地文件
			FileUtils.writeStringToFile(file, zipString, StandardCharsets.ISO_8859_1);
			// 解压缩
			File unzipFile = ZipUtil.unzip(file, StandardCharsets.ISO_8859_1);
			// 获取解压缩后的csv文件的file
			File csvFile = unzipFile.listFiles()[0];
			// 读取到文件流中
			byte[] data = new byte[(int) csvFile.length()];
			inputStream = new FileInputStream(csvFile);
			inputStream.read(data);
			// 3.调用file服务上传文件
			List<String> urlList = hisApiSelectPlusService.uploadFile(11, CSV, data);
			log.info("请求对账文件的参数为：{}，上传七牛云得到的url为:{}", JSONUtil.toJsonStr(checkTradeDetRequest), JSONUtil.toJsonStr(urlList));
			return CheckTradeDetResultVO.builder()
					.fileUrl(CollectionUtil.isNotEmpty(urlList) ? urlList.get(0) : null)
					.build();
		} catch (Exception e) {
			log.error("对账文件处理失败，异常信息为：", e);
			throw e;
		} finally {
			try {
				if (Objects.nonNull(inputStream)) {
					inputStream.close();
				}
				if (file.exists()) {
					FileUtils.deleteDirectory(new File(TMP + fileName));
					log.info("删除临时目录完成，路径为：{}", TMP + fileName);
				}
			} catch (Exception e) {
				log.error("关闭数据流或者删除临时目录失败，错误信息为：", e);
			}
		}
	}

	/**
	 * 4.1.20 药品耗材收费项目对照查询
	 *
	 * @param queryItemMatchRequest
	 * @author liuqiuyi
	 * @date 2023/4/14 10:18
	 */
	@Override
	public QueryItemMatchVO queryItemMatch(QueryItemMatchRequest queryItemMatchRequest) {
		return hisHttpUtils.execute(queryItemMatchRequest, HisApiUriConstant.API_QUERY_ITEM_MATCH, QueryItemMatchVO.class);
	}
}

package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.json.JSONUtil;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.service.IChineseMedicinePrescriptionService;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import junit.framework.TestCase;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
@Slf4j
public class ChineseMedicineIPrescriptionServiceImplTest extends TestCase {

	@Resource
	IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

	@Test
	public void checkAddMedicineParamTest() {
		ChineseMedicinePrescriptionAddVO prescriptionAddVO = new ChineseMedicinePrescriptionAddVO();
		prescriptionAddVO.setDoctorId(1003737L);
		// 测试倍数不满足条件
		List<MedicineDetail> medicineDetails = Lists.newArrayList();
		MedicineDetail medicineDetail = new MedicineDetail();
		medicineDetail.setId(594L);
		medicineDetail.setName("制川乌");
		medicineDetail.setGram(new BigDecimal("1"));

		MedicineDetail medicineDetail_B = new MedicineDetail();
		medicineDetail_B.setId(1575L);
		medicineDetail_B.setName("桐庐无限库存");
		medicineDetail_B.setGram(new BigDecimal("3"));

		medicineDetails.add(medicineDetail);
		medicineDetails.add(medicineDetail_B);
		prescriptionAddVO.setMedicineDetails(medicineDetails);
		try {
			chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, null);
		} catch (Exception e) {
			log.error("发生指定错误!", e);
			Assert.assertTrue(e instanceof BusinessException);
		}
		// 测试倍数满足条件
		medicineDetail.setGram(new BigDecimal("6"));
		medicineDetail_B.setGram(new BigDecimal("4"));
		chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, "1.7.9");

		// 不存在相反药材测试
		chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, "3.8.9");
		// 相反药材测试
		MedicineDetail medicineDetail_C = new MedicineDetail();
		medicineDetail_C.setId(578L);
		medicineDetail_C.setName("白芨");
		medicineDetail_C.setGram(new BigDecimal("3"));
		medicineDetails.add(medicineDetail_C);
		try {
			chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, "3.8.9");
		} catch (Exception e) {
			log.error("发生指定错误!", e);
			Assert.assertTrue(e instanceof IllegalArgumentException);
		}
		// 相反药材但有医生说明,但是医生说明不正确
		prescriptionAddVO.setUseMedicineStatement("本人已确认处方安全");
		try {
			chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, "3.8.9");
		} catch (Exception e) {
			log.error("发生指定错误!", e);
			Assert.assertTrue(e instanceof IllegalArgumentException);
		}
		// 相反药材但有医生说明,且医生说明正确
		prescriptionAddVO.setUseMedicineStatement("本人已确认处方安全，愿意承担此次用药风险");
		chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, "3.8.9");

		// 最大剂量超过的场景
		medicineDetail_C.setGram(new BigDecimal("99999"));
		prescriptionAddVO.setUseMedicineStatement(null);
		try {
			chineseMedicinePrescriptionService.checkAddMedicineParam(prescriptionAddVO, "3.8.9");
		} catch (Exception e) {
			log.error("发生指定错误!", e);
			Assert.assertTrue(e instanceof IllegalArgumentException);
		}
	}

	@Test
	public void sendUseMedicineStatementMsgTest(){
		ChineseMedicinePrescriptionAddVO addVO = new ChineseMedicinePrescriptionAddVO();
		addVO.setUcDoctorId(999L);
		addVO.setDoctorId(120L);
		addVO.setDoctorName("测试医生");
		addVO.setPatientId(222L);
		addVO.setUcPatientId(222111L);
		addVO.setPatientName("测试患者");
		addVO.setUseMedicineStatement("本人已确认处方安全，愿意承担此次用药风险");
		chineseMedicinePrescriptionService.sendUseMedicineStatementMsg(addVO, 999888L);
	}

	@Test
	public void checkStockIsOkTest(){
		String jsonStr = "[{\"medicineId\":1594,\"gram\":50},{\"medicineId\":1561,\"gram\":80}]";
		List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = JSONUtil.toList(jsonStr, ChineseMedicineSaveVO.class);
		chineseMedicineSaveVOList.forEach(chineseMedicineSaveVO -> chineseMedicineSaveVO.setGram(BigDecimalUtil.g2mgAsBigDecimal(chineseMedicineSaveVO.getGram())));

		Set<Long> longSet = chineseMedicinePrescriptionService.checkStockIsOk(chineseMedicineSaveVOList, null);
		System.out.println("没有库存的药材id： " + JSONUtil.toJsonStr(longSet));
	}
}
package com.naiterui.ehp.bs.cms.modules.survey;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.alibaba.excel.EasyExcel;
import com.naiterui.ehp.bp.bo.patient.FamilyBO.GenderEnum;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySend;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySendAnswer;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveyQuestionVO;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveySendPageVO;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveySendVO;

/**
 * 数据导出工具类
 */
public abstract class ExportUtils {

	/**
	 * 导出随访推送记录到excel
	 */
	public static void exportSurveySendExcel(OutputStream output, SurveySendPageVO pageVo) {
		List<List<String>> heads = new ArrayList<>();
		List<List<String>> rowDatas = new ArrayList<>();
		
		for (String staticHead : Arrays.asList(
				"随访量表ID","随访计划ID","互联网医院",
				"发起人", "发起类别", 
				"医生姓名", "科室", "医院", 
				"患者姓名", "患者性别", "患者城市", 
				"发送时间", "提交时间", "量表状态",
				"填写时长", "医生指导", "指导时间")) {
			heads.add(Collections.singletonList(staticHead));
		}
		//量表问题列头
		for (SurveyQuestionVO question : pageVo.getQuestions()) {
			heads.add(Collections.singletonList(question.getQuestionName()));
		}
		
		List<SurveySendVO> sends = pageVo.getSendPage().getList();
		if (!CollectionUtils.isEmpty(sends)) {
			for (SurveySendVO send : sends) {
				List<String> rowData = new ArrayList<>();
				rowData.add(send.getId().toString());
				rowData.add(send.getAdPlanId().toString());
				rowData.add(send.getAgencyName());
				rowData.add(send.getSendPerson());
				rowData.add(send.getSendType());
				rowData.add(send.getDoctorName());
				rowData.add(send.getDoctorDepartmentName());
				rowData.add(send.getHospitalName());
				rowData.add(send.getPatientName());
				if (send.getPatientGender() != null) {
					GenderEnum gender = GenderEnum.val(send.getPatientGenderValue());
					rowData.add(gender != null ? gender.getName() : "");
				} else {
					rowData.add("");
				}
				rowData.add(send.getPatientCityName());
				if (send.getSendAt() != null) {
					rowData.add(send.getSendAt());
				} else {
					rowData.add("");
				}
				if (send.getWritingAt() != null) {
					rowData.add(send.getWritingAt());
				} else {
					rowData.add("");
				}
				rowData.add(SurveySend.statusText(send.getStatus()));
				rowData.add(send.getWritingDuration());
				rowData.add(send.getGuidance());
				if (send.getGuideAt() != null) {
					rowData.add(send.getGuideAt());
				} else {
					rowData.add("");
				}
				
				//量表回答
				List<SurveySendAnswer> answers = send.getAnswers();
				if (!CollectionUtils.isEmpty(answers)) {
					for (SurveySendAnswer answer : answers) {
						StringBuilder answerText = new StringBuilder();
						if (answer.getAnswerDetail() != null) {
							answerText.append(answer.getAnswerDetail());
						}
						if (answer.getAnswerScore() != null) {
							answerText.append("（").append(answer.getAnswerScore()).append("分）");
						}
						rowData.add(answerText.toString());
					}
				} else {
					for (int i = 0; i < pageVo.getQuestions().size(); i++) {
						rowData.add("");
					}
				}
				
				rowDatas.add(rowData);
			}
		}
		
		EasyExcel.write(output).sheet("Sheet1")
			.head(heads).doWrite(rowDatas);
	}
	
}

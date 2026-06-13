package com.drstrong.health.third.party.model.his.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/2/9 10:39
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.10查询患者待缴费费用列表 响应值")
public class QueryUnsettleListVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -7574923013117750615L;

	@ApiModelProperty("待结算列表")
	private List<UnsettleVO> unsettlelist;

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@ApiModel("待结算明细信息")
	public static class UnsettleVO implements Serializable {
		private static final long serialVersionUID = 923254360336112452L;

		@ApiModelProperty("医疗机构订单号")
		private String org_trace_no;

		@ApiModelProperty("单据流水号")
		private String doc_trace_no;

		@ApiModelProperty("患者费别")
		private String patient_type;

		@ApiModelProperty("就诊凭证类型")
		private String mdtrt_cert_type;

		@ApiModelProperty("就诊凭证编号")
		private String mdtrt_cert_no;

		@ApiModelProperty("证件号")
		private String cert_no;

		@ApiModelProperty("性别,男-1，女-2")
		private String gend;

		@ApiModelProperty("诊断编码")
		private String dise_codg;

		@ApiModelProperty("诊断名称")
		private String dise_name;

		@ApiModelProperty("科室名称")
		private String dept_name;

		@ApiModelProperty("科室编码")
		private String dept_code;

		@ApiModelProperty("医生编码")
		private String atddr_no;

		@ApiModelProperty("医生姓名")
		private String dr_name;

		@ApiModelProperty("主治医师编码")
		private String chfpdr_no;

		@ApiModelProperty("主治医师名称")
		private String chfpdr_name;

		@ApiModelProperty("医疗费总额")
		private String medfee_sumamt;

		@ApiModelProperty("个人结算方式")
		private String psn_setlway;

		@ApiModelProperty("个人账户使用标志（见字典")
		private String acct_used_flag;

		@ApiModelProperty("医疗类别（见字典）")
		private String med_type;

		@ApiModelProperty("诊断明细")
		private List<DiagVO> diaglist;

		@ApiModelProperty("处方明细")
		private List<RtVO> rxlist;

		@ApiModelProperty("就诊时间(yyyy-MM-dd HH:mm:ss) ")
		private String begn_time;

		@ApiModelProperty("订单场景。互联网医保场景固定传 ITNL_HOS")
		private String scene;
	}

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@ApiModel("诊断明细信息")
	public static class DiagVO implements Serializable {
		private static final long serialVersionUID = 4177395029398650540L;

		@ApiModelProperty("诊断排序号")
		private String diag_srt_no;

		@ApiModelProperty("诊断目录ID")
		private String diag_code;

		@ApiModelProperty("诊断名称")
		private String diag_name;

		@ApiModelProperty("诊断科室编号")
		private String diag_dept;

		@ApiModelProperty("诊断科室名称")
		private String diag_dept_name;

		@ApiModelProperty("诊断医生编码")
		private String dise_dor_no;

		@ApiModelProperty("诊断医生姓名")
		private String dise_dor_name;

		@ApiModelProperty("诊断时间 （yyyy-MM-dd HH:mm:ss)")
		private String diag_time;

		@ApiModelProperty("有效标志（见字典）")
		private String vali_flag;

		@ApiModelProperty("主诊断标志（见字典）")
		private String maindiag_flag;

		@ApiModelProperty("诊断类别（见字典）")
		private String diag_type;
	}

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@ApiModel("处方明细信息")
	public static class RtVO implements Serializable {
		private static final long serialVersionUID = -2769738095746101266L;

		@ApiModelProperty("费用明细流水号（单次就诊内唯一）")
		private String feedetl_sn;

		@ApiModelProperty("医药机构目录编码（对接接口3.1.2、3.2.3）")
		private String medins_list_codg;

		@ApiModelProperty("项目单价")
		private String pric;

		@ApiModelProperty("项目数量")
		private String cnt;

		@ApiModelProperty("明细项目费用总额")
		private String det_item_fee_sumamt;

		@ApiModelProperty("费用发生时间")
		private String fee_ocur_time;

		@ApiModelProperty("开单医师姓名")
		private String bilg_dr_name;

		@ApiModelProperty("开单医生编码")
		private String bilg_dr_codg;

		@ApiModelProperty("开单科室编码")
		private String bilg_dept_codg;

		@ApiModelProperty("开单科室名称")
		private String bilg_dept_name;

		@ApiModelProperty("项目名称")
		private String item_name;

		@ApiModelProperty("是否医保项目")
		private String hi_item;

		@ApiModelProperty("项目单位")
		private String item_emp;

		@ApiModelProperty("目录类别：见字典（目录类别list_type)")
		private String list_type;

		@ApiModelProperty("使用频次描述（药品必填）见字典")
		private String used_frqu_dscr;

		@ApiModelProperty("单次剂量描述（药品必填）")
		private String sin_dos_dscr;

		@ApiModelProperty("周期天数（药品必填）")
		private String prd_days;

		@ApiModelProperty("用药途径描述")
		private String medc_way_dscr;

		@ApiModelProperty("项目规格(药品不能为空)")
		private String item_spec;

		@ApiModelProperty("剂型(药品不能为空)")
		private String dos_form;

		@ApiModelProperty("单位用药单位(药品不能为空)")
		private String emp_medc_emp;

		@ApiModelProperty("取药总量（药品不能为空）")
		private String drug_to_int;

		@ApiModelProperty("取药总量单位（药品不能为空）")
		private String drug_to_int_emp;

		@ApiModelProperty("给药途径编码（药品能不为空）")
		private String drug_medc_way_code;

		@ApiModelProperty("药量天数 （药品不能为空）")
		private String drug_cnt_days;
	}
}

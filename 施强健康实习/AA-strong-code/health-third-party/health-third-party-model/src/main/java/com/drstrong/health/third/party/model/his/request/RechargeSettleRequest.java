package com.drstrong.health.third.party.model.his.request;

import com.drstrong.health.payment.model.request.BasePayNotifyBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/2/9 10:54
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("4.1.11 机构结算确认")
public class RechargeSettleRequest implements Serializable, BasePayNotifyBO {
	private static final long serialVersionUID = 2150026143666911649L;

	@ApiModelProperty("就诊凭证类型")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证编号")
	private String mdtrt_cert_no;

	@ApiModelProperty("机构订单号")
	@NotEmpty(message = "机构订单号不能为空")
	private String org_trace_no;

	@ApiModelProperty("单据流水号和查询患者待缴费费用时候返回的 doc_trace_no对应")
	private String doc_trace_no;

	@ApiModelProperty("账户类型: \n" +
			"01:门诊账户 \n" +
			"02:住院账户\n" +
			"如果为空，则默认为门诊 ")
	private String account_type;

	@ApiModelProperty("费用总额")
	private String feesum_amt;

	@ApiModelProperty("充值金额：用户通过“金融支付渠道”付费的金额")
	private String deposit_amount;

	@ApiModelProperty(" “充值方式” (金融支付渠道支付方式) ")
	private String deposit_type;

	@ApiModelProperty("渠道类型")
	private String channel_type;

	@ApiModelProperty("实际使用的“患者费别” ")
	private String used_patient_type;

	@ApiModelProperty("支付渠道订单号：支付渠道所返回的支付渠道订单号")
	private String pay_chnl_trace_no;

	@ApiModelProperty("商户订单号")
	private String mch_trace_no;

	@ApiModelProperty("当年余额")
	private String crt_year_balc;

	@ApiModelProperty("历年余额")
	private String cal_year_balc;

	@ApiModelProperty("结算时间（yyyy-MM-dd HH:mm:ss）")
	private String setl_time;

	@ApiModelProperty("支付平台订单号")
	private String order_id;

	/**
	 * 以下为医保结算结果字段（如“患者费别”为自费则传空）
	 */

	@ApiModelProperty("结算 ID")
	private String setl_id;

	@ApiModelProperty("就诊 ID")
	private String mdtrt_id;

	@ApiModelProperty("人员姓名")
	private String psn_name;

	@ApiModelProperty("医保人员编号")
	private String psn_no;

	@ApiModelProperty("人员证件类型")
	private String psn_cert_type;

	@ApiModelProperty("证件号码")
	private String cert_no;

	@ApiModelProperty("性别")
	private String gend;

	@ApiModelProperty("民族")
	private String naty;

	@ApiModelProperty("出生日期")
	private String brdy;

	@ApiModelProperty("年龄")
	private String age;

	@ApiModelProperty("险种类型")
	private String insutype;

	@ApiModelProperty("人员类别")
	private String psn_type;

	@ApiModelProperty("公务员标志")
	private String cvlserv_flag;

	@ApiModelProperty("个人账户支出")
	private String acct_pay;

	@ApiModelProperty("个人现金支出")
	private String psn_cash_pay;

	@ApiModelProperty("个人负担总金额")
	private String psn_part_amt;

	@ApiModelProperty("医院负担金额")
	private String hosp_part_amt;

	@ApiModelProperty("基金支付总额")
	private String fund_pay_sumamt;

	@ApiModelProperty("公务员医疗补助资金支出")
	private String cvlserv_pay;

	@ApiModelProperty("居民大病保险资金支出 ")
	private String hifmi_pay;

	@ApiModelProperty("职工大额医疗费用补助基金支出")
	private String hifob_pay;

	@ApiModelProperty("医疗费总额")
	private String medfee_sumamt;

	@ApiModelProperty("全自费金额")
	private String fulamt_ownpay_amt;

	@ApiModelProperty("超限价自费费用")
	private String overlmt_selfpay;

	@ApiModelProperty("先行自付金额")
	private String preselfpay_amt;

	@ApiModelProperty("符合政策范围金额")
	private String inscp_scp_amt;

	@ApiModelProperty("实际支付起付线")
	private String act_pay_dedc;

	@ApiModelProperty("结算时间")
	private String setl_time2;

	@ApiModelProperty("个人账户共济支付金额")
	private String acct_mulaid_pay;

	@ApiModelProperty("医疗类别")
	private String med_type;

	@ApiModelProperty("基本医疗保险统筹基金支出")
	private String hifp_pay;

	@ApiModelProperty("基本医疗保险统筹基金支付比例")
	private String pool_prop_selfpay;

	@ApiModelProperty("医疗救助基金支出")
	private String maf_pay;

	@ApiModelProperty("其他支出")
	private String oth_pay;

	@ApiModelProperty("企业补充")
	private String hifes_pay;

	@ApiModelProperty("医药机构结算ID")
	private String medins_setl_id;

	@ApiModelProperty("清算经办机构")
	private String clr_optins;

	@ApiModelProperty("清算方式")
	private String clr_way;

	@ApiModelProperty("清算类别")
	private String clr_type;

	@ApiModelProperty("医保个账余额")
	private String balc;

	@ApiModelProperty("伤残人员医疗保障基金支出")
	private String hifdm_pay;

	@ApiModelProperty("人员参保地区划")
	private String insuplc_admdvs;

	@ApiModelProperty("医保字段扩展")
	private String exp_content;

	@ApiModelProperty("结算基金分项明细")
	private List<SetldetailVO> setldetail;

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@ApiModel("结算基金分项明细")
	public static class SetldetailVO implements Serializable {
		private static final long serialVersionUID = -5882406310537091101L;

		@ApiModelProperty("基金支付类型")
		private String fund_pay_type;

		@ApiModelProperty("符合政策范围金额")
		private String inscp_scp_amt;

		@ApiModelProperty("本次可支付限额金额")
		private String crt_payb_lmt_amt;

		@ApiModelProperty("基金支付金额")
		private String fund_payamt;

		@ApiModelProperty("基金支付类型名称")
		private String fund_pay_type_name;

		@ApiModelProperty("结算过程信息")
		private String setl_proc_info;
	}
}

package com.naiterui.ehp.bs.cms.modules.file.enums;

import java.util.Objects;

/**
 * 上传类型的枚举类
 *
 * @author liuqiuyi
 * @date 2021/12/15 11:48
 */
public enum FileUploadEnum {

	/**
	 * 商城添加前台分类
	 */
	CATEGORY(0, "mall/category/"),
	/**
	 * 商城添加商品
	 */
	PRODUCT(1, "mall/product/"),
	/**
	 * 商城小程序首页的轮播图配置
	 */
	BANNER(2, "mall/banner/"),
	/**
	 * 售后单图片
	 */
	POSTSALE_MAIN(3,"mall/postsale/main"),

	/**
	 * 医生端轮播图
	 */
	DOCTOR_BANNER(10,"frontend/activity/%s"),

	/**
	 * 量表
	 */
	SURVEY(11, "user/%s/survey/"),

	/**
	 * 检查单
	 */
	PATIENT_CHECKLIST(12,"user/%s/checklist/"),

	/**
	 * 检查单
	 */
	FINANCE_UPLOAD(13,"finance/images/upload/%s/"),

	/**
	 * excel表格
	 */
	EXCEL(14,"excel/"),

	/**
	 * 活动图片
	 */
	ACTIVITY_IMG(15,"activity/manage/")
	;

	private Integer code;

	private String value;

	FileUploadEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getValueByCode(Integer code) {
		for (FileUploadEnum value : FileUploadEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}

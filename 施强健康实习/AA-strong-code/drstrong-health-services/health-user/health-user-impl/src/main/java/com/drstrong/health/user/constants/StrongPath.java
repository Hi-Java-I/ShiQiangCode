package com.drstrong.health.user.constants;

/**
 * @author Mars
 * @description 施强用户中台API路径常量类
 * @date 2021-08-30 16:20:52
 */
public class StrongPath {
	private StrongPath() {

	}

	/**
	 * 查询用户信息
	 */
	public static final String USER_INFO = "/strong-account/userManager/userInfo";

	/**
	 * 其他平台注册用户
	 */
	public static final String REGISTER_USER = "/strong-account/register/internal";

	/**
	 * 其他平台批量注册用户
	 */
	public static final String BATCH_REGISTER_USER = "/strong-account/register/internal/batch";

	/**
	 * 绑定第三方账号
	 */
	public static final String BIND_THIRD_PART = "/strong-account/userManager/bindThirdPartyAccount";

	/**
	 * 修改手机号
	 */
	public static final String MODIFY_PHONE = "/strong-account/userManager/updateMobile";

	/**
	 * 查询整颗部门树
	 */
	public static final String WHOLE_DEPARTMENT_TREE = "/strong-crm/erp/info/wholeDepartmentTree";

	/**
	 * 查询乐桃用户ID
	 */
	public static final String MAP_USERIDS_BY_STAFFLIST_URL = "/letao-org-center/inner/staff/mapUserIdsByStaffList";

	/**
	 * 注销帐号
	 */
	public static final String CANCEL_USER_ACCOUNT = "/strong-account/userManager/bindThirdPartyAccount";
}

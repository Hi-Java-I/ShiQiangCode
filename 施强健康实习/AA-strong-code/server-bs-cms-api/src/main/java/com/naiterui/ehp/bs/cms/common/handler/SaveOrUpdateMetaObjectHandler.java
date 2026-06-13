package com.naiterui.ehp.bs.cms.common.handler;

import java.util.Date;

import org.apache.ibatis.reflection.MetaObject;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;

/**
 * <pre>
 *      公共字段填充
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/4/16 上午10:20
 * @since 1.0.0
 */
public class SaveOrUpdateMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        Object createdAt = this.getFieldValByName("createdAt", metaObject);
        if (createdAt == null) {
            this.setFieldValByName("createdAt", new Date(), metaObject);
        }
        Object createdBy = this.getFieldValByName("createdBy", metaObject);
        if (createdBy == null) {
            this.setFieldValByName("createdBy", this.getModifyUserName(), metaObject);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.setFieldValByName("changedAt", new Date(), metaObject);
        this.setFieldValByName("changedBy", this.getModifyUserName(), metaObject);
    }

    /**
     * 获取当前记录操作人
     */
    private String getModifyUserName() {
        String modifyUserName;
        JwtUser user = null;
        try {
            user = UserUtils.getUser();
        } catch (Exception e) {
            return "system";
        }
        if (user == null) {
            modifyUserName = "system";
        } else {
            modifyUserName = user.getUsername();
        }
        return modifyUserName;
    }
}

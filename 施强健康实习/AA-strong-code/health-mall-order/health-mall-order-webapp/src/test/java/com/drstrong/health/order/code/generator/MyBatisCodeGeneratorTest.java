package com.drstrong.health.order.code.generator;


import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.generator.config.PackageConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


class MyBatisCodeGeneratorTest extends AbstractMyBatisCodeGenerator {

    @BeforeEach
    public void before() {
        super.init();
    }

    protected void initDataSourceConfig() {
        dataSourceConfig.setDbType(DbType.MYSQL);
        dataSourceConfig.setDriverName("com.mysql.cj.jdbc.Driver");
        //TODO 替换为对应的数据库连接地址
        dataSourceConfig.setUrl("jdbc:mysql://192.168.21.215:3306/mall_order?useSSL=false");
        dataSourceConfig.setUsername("strongEhp");
        dataSourceConfig.setPassword("WgqciKVG");
    }

    @Test
    @DisplayName("生成模块1的表代码")
    void generateModule1Tables() {
        //TODO 替换为真实的表名
//        String[] tables = {"oms_order_item","oms_order_operate_history","oms_order_prescription","oms_order_receiver","oms_logistics_company","oms_logistics_order","oms_logistics_order_log","oms_order_chinese_prescription","oms_order_item_virtual"};
        String[] tables = {"oms_logistics_route_info"};
        PackageConfig pc = new PackageConfig();
        pc.setParent("com.drstrong.health.order");

        //TODO 替换 <Module2> 为真实的模块名
        //pc.setController("controller");
        pc.setEntity("dao.entity");
        //pc.setService("<Module1>.service");
        //pc.setServiceImpl("<Module1>.service.impl");
        pc.setMapper("dao.mybatis");
        //TODO 替换为真实的表前缀
        String[] tablePrefix = {"oms_"};

        generate(pc, tablePrefix, tables);
    }

    @Test
    @DisplayName("生成模块1的表代码")
    void generateModule2Tables() {
        //TODO 替换为真实的表名
        String[] tables = {"prefix_table3", "prefix_table4"};
        PackageConfig pc = new PackageConfig();
        pc.setParent("com.drstrong.health.order");

        //TODO 替换 <Module2> 为真实的模块名
        pc.setController("controller");
        pc.setEntity("<Module2>.model");
        pc.setService("<Module2>.service");
        pc.setServiceImpl("<Module2>.service.impl");
        pc.setMapper("<Module2>.dao.mybatis");
        //TODO 替换为真实的表前缀
        String[] tablePrefix = {"prefix_"};

        generate(pc, tablePrefix, tables);
    }


}

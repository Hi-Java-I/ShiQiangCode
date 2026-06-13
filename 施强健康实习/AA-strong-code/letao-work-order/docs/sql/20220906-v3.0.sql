update workorder_info set extra_info='{}' where extra_info='';

alter table letao_work_order.workorder_info
    modify extra_info json not null comment '扩展信息,json格式';
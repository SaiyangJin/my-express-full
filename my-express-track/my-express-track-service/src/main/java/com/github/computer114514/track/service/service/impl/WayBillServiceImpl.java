package com.github.computer114514.track.service.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.track.api.WaybillFeign;
import com.github.computer114514.track.service.entity.WaybillEntity;
import com.github.computer114514.track.service.mapper.WayBillMapper;
import dto.RouteDTO;
import org.springframework.stereotype.Service;

@Service
public class WayBillServiceImpl extends ServiceImpl<WayBillMapper, WaybillEntity> implements WaybillFeign {
    @Override
    public void generateWaybillByRoute(RouteDTO routeDTO) {
        //1,判断起点终点是否一致

        //2,如果一致，就直接给运递员分发任务(rabbit)
        // （任务dto:name,orderId,phone,address,itemInfo,longitude,latitude,taskType）


        //3,如果不一致，那就依照点列表生成一份运单。

        //4,根据运单给司机发送任务(rabbit)
    }
}

package com.github.computer114514.web.driver.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.driver.domain.dto.TransportTaskArriveDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.FreightVO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.web.driver.service.TransportTaskService;
import com.github.computer114514.web.driver.vo.*;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransportTaskWebServiceImpl implements TransportTaskService {
    @Resource
    private DriverFeign driverFeign;
    @Resource
    private OrganFeign organFeign;
    @Resource
    private BaseFeign baseFeign;

    @Resource
    private TransportFeign transportFeign;

    @Resource
    private OrderFeign orderFeign;

    @Override
    public BasePageVO<TransportTaskVO> getPage(Integer pageNum, Integer pageSize, DriverQueryTypeEnum driverQueryTypeEnum) {

        //分页查询数据
        BasePageDTO<TransportTaskDTO> basePageDTO=driverFeign.getPage(pageNum,pageSize,driverQueryTypeEnum);
        //封装vo
        List<TransportTaskVO> list = basePageDTO.getList().stream().map(one -> {
            TransportTaskVO transportTaskVO = BeanUtil.copyProperties(one, TransportTaskVO.class);
            //封裝startOrganVO
            transportTaskVO.setStartOrganVO(BeanUtil.copyProperties(organFeign.getById(one.getStartId()), TransportTaskOrganVO.class));
            //封裝endOrganVO
            transportTaskVO.setEndOrganVO(BeanUtil.copyProperties(organFeign.getById(one.getEndId()), TransportTaskOrganVO.class));
            //返回
            return transportTaskVO;
        }).toList();
        //封装返回值
        BasePageVO<TransportTaskVO> transportTaskDTOBasePageVO = new BasePageVO<>();
        transportTaskDTOBasePageVO.setList(list);
        transportTaskDTOBasePageVO.setCount((long) list.size());
        return transportTaskDTOBasePageVO;
    }

    @Override
    public TransportTaskDetailVO getTransportTaskDetail(Long taskId) {
        //1,查到对应任务
        TransportTaskDTO transportTaskDTO =driverFeign.getTransportTaskDetail(taskId);
        TransportTaskDetailVO transportTaskDetailVO = BeanUtil.copyProperties(transportTaskDTO, TransportTaskDetailVO.class);
        //2,封装对应的起止机构信息
        transportTaskDetailVO.setStartOrganVO(BeanUtil.copyProperties(organFeign.getById(transportTaskDTO.getStartId()), TransportTaskOrganVO.class));
        //封裝endOrganVO
        transportTaskDetailVO.setEndOrganVO(BeanUtil.copyProperties(organFeign.getById(transportTaskDTO.getEndId()), TransportTaskOrganVO.class));
        //3,查到货物信息。封装list
        List<FreightVO> freightVOList = transportFeign.getFreightListByTaskId(taskId).stream().map(one -> {
            //查到对应的任务运单关系表
            WayBillDTO wayBillById = transportFeign.getWayBillById(one.getWaybillId());
            //查到运单
            FreightVO freightVO = new FreightVO();
            //查到订单
            String orderId = wayBillById.getOrderId();
            OrderDTO orderDTO = orderFeign.getByOrderId(orderId);
            freightVO.setItemInfo(orderDTO.getItemInfo());
            freightVO.setWaybillId(wayBillById.getId());
            freightVO.setVolume(orderDTO.getVolume());
            freightVO.setWeight(orderDTO.getWeight());
            return freightVO;
        }).toList();
        //4,卡车信息
        TruckDTO truckDTO = baseFeign.getByTruckId(transportTaskDTO.getTruckId());
        TruckSimpleVO truckSimpleVO = BeanUtil.copyProperties(truckDTO, TruckSimpleVO.class);
        transportTaskDetailVO.setTruckSimpleVO(truckSimpleVO);
        //5，返回信息。
        transportTaskDetailVO.setFreightList(freightVOList);

        return transportTaskDetailVO;

    }

    @Override
    public void startTransport(TransportTaskStartTransportVO transportTaskStartTransportVO) {
        //1,处理参数，交给taskFeign
        TransportTaskStartTransportDTO transportTaskStartTransportDTO = BeanUtil.copyProperties(transportTaskStartTransportVO, TransportTaskStartTransportDTO.class);
        List<String> credList = transportTaskStartTransportVO.getStartCredList();
        transportTaskStartTransportDTO.setStartCredList(JSONUtil.toJsonStr(credList));
        driverFeign.startTransport(transportTaskStartTransportDTO);
    }

    @Override
    public void arrive(TransportTaskArriveVO transportTaskArriveVO) {
        TransportTaskArriveDTO transportTaskArriveDTO = BeanUtil.copyProperties(transportTaskArriveVO, TransportTaskArriveDTO.class);
        driverFeign.arrive(transportTaskArriveDTO);
    }

    @Override
    public void comeBackRegistry(Long taskId) {
        driverFeign.comeBackRegistry(taskId);
    }
}

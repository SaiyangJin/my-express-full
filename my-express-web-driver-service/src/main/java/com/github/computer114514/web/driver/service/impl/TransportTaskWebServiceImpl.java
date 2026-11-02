package com.github.computer114514.web.driver.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.driver.domain.dto.TransportTaskArriveDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.domain.enums.TransportTaskExceptionEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.FreightVO;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.web.driver.service.TransportTaskService;
import com.github.computer114514.web.driver.vo.*;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;

    @Override
    public BasePageVO<TransportTaskVO> getPage(Integer pageNum, Integer pageSize, DriverQueryTypeEnum driverQueryTypeEnum) {

        //分页查询数据
        BasePageDTO<TransportTaskDTO> basePageDTO=driverFeign.getPage(pageNum,pageSize,driverQueryTypeEnum);
        
        //分页运输任务列表
        List<TransportTaskDTO> pageTransportTaskList = basePageDTO.getList();
        //制作出id列表
        List<Long> startOrganIds = pageTransportTaskList.stream().map(TransportTaskDTO::getStartId).toList();
        List<Long> endOrganIds = pageTransportTaskList.stream().map(TransportTaskDTO::getEndId).toList();
        //两个列表去重（hutool有对应的api）

        //批量查出相关机构列表，把调用的复杂度降下来
        List<OrganDTO> organList = organFeign.getListByIds(CollUtil.unionDistinct(startOrganIds, endOrganIds).stream().toList());
        //制作hash表，把id和数据对应，这边直接collect，不用foreach和map处理每一个元素，就是直接收缩成map
        Map<Long, OrganDTO> idOrganDTOMap = organList.stream().collect(Collectors.toMap(OrganDTO::getId, Function.identity()));


        List<TransportTaskVO> list = pageTransportTaskList.stream().map(one -> {
            TransportTaskVO transportTaskVO = BeanUtil.copyProperties(one, TransportTaskVO.class);
            //封裝startOrganVO
            transportTaskVO.setStartOrganVO(BeanUtil.copyProperties(idOrganDTOMap.get(one.getStartId()), TransportTaskOrganVO.class));
            //封裝endOrganVO
            transportTaskVO.setEndOrganVO(BeanUtil.copyProperties(idOrganDTOMap.get(one.getEndId()), TransportTaskOrganVO.class));
            //返回
            return transportTaskVO;
        }).toList();
        //封装返回值
        BasePageVO<TransportTaskVO> transportTaskDTOBasePageVO = new BasePageVO<>();
        transportTaskDTOBasePageVO.setList(list);
        transportTaskDTOBasePageVO.setCount(basePageDTO.getCount());
        return transportTaskDTOBasePageVO;
    }

    @Override
    public TransportTaskDetailVO getTransportTaskDetail(Long taskId) {
        //缓存现在时间,后面每个feign和整个方法的时间我都要日志打出来
        long startTime1 = System.currentTimeMillis();

        //1,查到对应任务
        TransportTaskDTO transportTaskDTO =driverFeign.getTransportTaskDetail(taskId);
        long endTime1 = System.currentTimeMillis();
        System.out.println("[driverFeign]getTransportTaskDetail方法查询任务信息时间：" + (endTime1 - startTime1) + "ms");
        //1.1null防御
        if(ObjectUtil.isEmpty(transportTaskDTO)){
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        //1.2非自己订单防御
        if(!transportTaskDTO.getDriverId().equals(holderUtil.get().getId())){
            throw new MyWebException(TransportTaskExceptionEnum.UNAUTHORIZED);
        }
        TransportTaskDetailVO transportTaskDetailVO = BeanUtil.copyProperties(transportTaskDTO, TransportTaskDetailVO.class);
        //2,封装对应的起止机构信息
        long startTime11 = System.currentTimeMillis();
        OrganDTO startOrgan = organFeign.getById(transportTaskDTO.getStartId());
        //計算耗时
        long endTime11 = System.currentTimeMillis();
        System.out.println("[organFeign]getById方法查询起点机构信息时间：" + (endTime11 - startTime11) + "ms");
        transportTaskDetailVO.setStartOrganVO(BeanUtil.copyProperties(startOrgan, TransportTaskOrganVO.class));
        //封裝endOrganVO

        //计算耗时
        long startTime12 = System.currentTimeMillis();
        OrganDTO endOrgan = organFeign.getById(transportTaskDTO.getEndId());
        //計算耗时
        long endTime12 = System.currentTimeMillis();
        System.out.println("[organFeign]getById方法查询终点机构信息时间：" + (endTime12 - startTime12) + "ms");
        transportTaskDetailVO.setEndOrganVO(BeanUtil.copyProperties(endOrgan, TransportTaskOrganVO.class));
        //3,查到货物信息。封装list

        long startTime2 = System.currentTimeMillis();
        List<TaskWaybillDTO> freightListByTaskId = transportFeign.getFreightListByTaskId(taskId);
        long endTime2 = System.currentTimeMillis();
        System.out.println("[transportFeign]getFreightListByTaskId方法查询货物信息时间：" + (endTime2 - startTime2) + "ms");

        //4,根据货物信息，查出运单

        List<Long> waybillIdList = freightListByTaskId.stream().map(TaskWaybillDTO::getWaybillId).toList();
        long startTime3 = System.currentTimeMillis();

        List<WayBillDTO> freightDTOList = transportFeign.getBatch(waybillIdList);
        long endTime3 = System.currentTimeMillis();
        System.out.println("[transportFeign]transportFeign.getBatch方法查询运单信息时间：" + (endTime3 - startTime3) + "ms");

        //5,根据运单信息查出订单id，并封装freightVO列表(需要运单id，需要建立起连接，所以需要一个orderId-orderDTO，map助阵)

        List<String> orderIdList = freightDTOList.stream().map(WayBillDTO::getOrderId).toList();

        long startTime31 = System.currentTimeMillis();
        List<OrderDTO> batch = orderFeign.getBatch(orderIdList);
        long endTime31 = System.currentTimeMillis();
        System.out.println("[orderFeign]getBatch方法查询订单信息时间：" + (endTime31 - startTime31) + "ms");
        Map<String, OrderDTO> idOrderDTOMap = batch.stream().collect(Collectors.toMap(OrderDTO::getId, Function.identity()));
        //function.identity，输入什么对象，就返回什么对象回去

        List<FreightVO> freightVOS = freightDTOList.stream().map(wayBillDTO -> {
            String orderId = wayBillDTO.getOrderId();
            OrderDTO orderDTO = idOrderDTOMap.get(orderId);
            FreightVO freightVO = new FreightVO();
            freightVO.setItemInfo(orderDTO.getItemInfo());
             freightVO.setWaybillId(wayBillDTO.getId());
            freightVO.setWeight(orderDTO.getWeight());
            return freightVO;
        }).toList();
        //6,卡车信息

        long startTime4 = System.currentTimeMillis();
        TruckDTO truckDTO = baseFeign.getByTruckId(transportTaskDTO.getTruckId());
        long endTime4 = System.currentTimeMillis();
        System.out.println("[baseFeign]getByTruckId方法查询卡车信息时间：" + (endTime4 - startTime4) + "ms");
        TruckSimpleVO truckSimpleVO = BeanUtil.copyProperties(truckDTO, TruckSimpleVO.class);
        transportTaskDetailVO.setTruckSimpleVO(truckSimpleVO);

        //7，返回信息。

        transportTaskDetailVO.setFreightList(freightVOS);

        long endTime = System.currentTimeMillis();
        System.out.println("getTransportTaskDetail方法执行时间：" + (endTime - startTime1) + "ms");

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

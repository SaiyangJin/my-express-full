package com.github.computer114514.organ.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.rabbit.CacheRemoveMsgDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.OrganTypeDTO;
import com.github.computer114514.organ.domain.enums.OrganExceptionEnum;
import com.github.computer114514.organ.domain.enums.OrganTypeEnum;
import com.github.computer114514.organ.service.entity.neo4j.node.AgencyNodeEntity;
import com.github.computer114514.organ.service.entity.neo4j.node.BaseNodeEntity;
import com.github.computer114514.organ.service.entity.neo4j.node.OTCNodeEntity;
import com.github.computer114514.organ.service.entity.neo4j.node.TTCNodeEntity;
import com.github.computer114514.organ.service.repository.OrganRepository;
import com.github.computer114514.organ.service.service.*;
import com.github.computer114514.organ.service.utils.OrganUtil;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.github.computer114514.common.constant.RabbitMqConstant.CACHE_REMOVE_FANOUT;

@Service
public class OrganServiceImpl implements OrganService {
    @Resource
    AgencyService agencyService;
    @Resource
    OTCService otcService;
    @Resource
    TTCService ttcService;
    @Resource
    private OrganRepository organRepository;
    @Resource
    private RabbitTemplate rabbitTemplate;

    @Override
    @Cacheable(cacheNames = "organ_all_organ" ,key = "'all_organ'")
    public List<BaseNodeDTO> getAllOrgan() {
        List<AgencyNodeEntity> agencyNodeEntities = agencyService.findAll();
        List<OTCNodeEntity> otcNodeEntities = otcService.findAll();
        List<TTCNodeEntity> ttcNodeEntities = ttcService.findAll();
        List<BaseNodeEntity> baseNodeEntities = new ArrayList<>();

        //整合为一个新的list
        baseNodeEntities.addAll(agencyNodeEntities);
        baseNodeEntities.addAll(otcNodeEntities);
        baseNodeEntities.addAll(ttcNodeEntities);


        //返回dto
        return baseNodeEntities.stream().map(one ->
                BeanUtil.copyProperties(one, BaseNodeDTO.class)).collect(Collectors.toList());
    }

    @Override
    @Cacheable(cacheNames = "organ_get_organ" ,key = "#id")
    public OrganDTO getById(Long id) {
        return organRepository.getByBid(id);
    }

    @Override
    public List<OrganTypeDTO> getOrganType() {
        OrganTypeEnum[] values = OrganTypeEnum.values();
        ArrayList<OrganTypeDTO> organTypeDTOS = new ArrayList<>();
        for (OrganTypeEnum organTypeEnum : values) {
            OrganTypeDTO organTypeDTO = new OrganTypeDTO();
            organTypeDTO.setCode(organTypeEnum.getCode());
            organTypeDTO.setType(organTypeEnum.getValue());
            organTypeDTOS.add(organTypeDTO);
        }
        return organTypeDTOS;
    }
    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "organ_all_organ" ,key = "'all_organ'")
    })
    public void create(OrganDTO organDTO) throws RuntimeException{
        //根据organDTO找到属于这个的bean来操作。
        Integer code = organDTO.getType();
        IService organServiceBean = OrganUtil.getOrganServiceBean(code);
        if(ObjectUtil.isEmpty(organServiceBean)){
//            return ResponseEntity.error("类型错误");
            throw new MyWebException(OrganExceptionEnum.ORGAN_TYPE_ERROR);
        }
        BaseNodeEntity specificNodeByOrganDTO = OrganUtil.getSpecificNodeByOrganDTO(organDTO);
        if(ObjectUtil.isNull(specificNodeByOrganDTO)){
//            return ResponseEntity.error("机构名称格式错误");
            throw new MyWebException(OrganExceptionEnum.ORGAN_NAME_ERROR);
        }
        //处理bid，因该自己生成哦，而不是前端传过来，只有修改的时候是前端传过来的
        specificNodeByOrganDTO.setBid(IdWorker.getId());
        //直接创建，如果创建失败，怎么办？
        organServiceBean.create(specificNodeByOrganDTO);
        sendCacheRemoveMsg("organ_all_organ", "all_organ");
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "organ_get_organ" ,key = "#organDTO.id"),
            @CacheEvict(cacheNames = "organ_all_organ" ,key = "'all_organ'")

    })
    public void update(OrganDTO organDTO) throws RuntimeException{
        Integer code = organDTO.getType();
        IService organServiceBean = OrganUtil.getOrganServiceBean(code);
        if(ObjectUtil.isEmpty(organServiceBean)){
//            return ResponseEntity.error("类型错误");
            throw new MyWebException(OrganExceptionEnum.ORGAN_TYPE_ERROR);
        }
        BaseNodeEntity specificNodeByOrganDTO = OrganUtil.getSpecificNodeByOrganDTO(organDTO);
        //前端应该传过来一个bid
        if(ObjectUtil.isEmpty(specificNodeByOrganDTO)){
//            return ResponseEntity.error("机构名称格式错误");
            throw new MyWebException(OrganExceptionEnum.ORGAN_NAME_ERROR);
        }
        Long id = organDTO.getId();
        if(ObjectUtil.isEmpty(id)){
            throw new MyWebException(OrganExceptionEnum.OGRAN_ID_EMPTY);
        }
        specificNodeByOrganDTO.setBid(id);
        //直接创建，如果创建失败，怎么办？
        organServiceBean.update(specificNodeByOrganDTO);

        //广播清除其他实例上的 Spring Cache L1（organ_get_organ、organ_all_organ），
        //CacheListener 收到后会调用 MyCache.evict，同时删除本机 Caffeine 和 Redis 缓存
        sendCacheRemoveMsg("organ_get_organ", id.toString());
        sendCacheRemoveMsg("organ_all_organ", "all_organ");
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "organ_get_organ" ,key = "#bid"),
            @CacheEvict(cacheNames = "organ_all_organ" ,key = "'all_organ'")
    })
    public void delete(Long bid) {
        organRepository.delete(bid);

        //广播清除其他实例上的 Spring Cache L1（organ_get_organ、organ_all_organ）
        sendCacheRemoveMsg("organ_get_organ", bid.toString());
        sendCacheRemoveMsg("organ_all_organ", "all_organ");
    }

    /**
     * 向所有实例广播 Spring Cache 失效消息
     */
    private void sendCacheRemoveMsg(String cacheName, String key) {
        CacheRemoveMsgDTO msg = new CacheRemoveMsgDTO(cacheName, key);
        rabbitTemplate.convertAndSend(CACHE_REMOVE_FANOUT, "", msg);
    }

    @Override
    public OrganDTO getByCoordinate(double x, double y) {
        return organRepository.getByCoordinate(x,y);
    }

    @Override
    public List<OrganDTO> getListByIds(List<Long> ids) {
        return organRepository.getByIds(ids);
    }

}

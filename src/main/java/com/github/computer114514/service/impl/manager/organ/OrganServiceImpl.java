package com.github.computer114514.service.impl.manager.organ;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.common.vo.TreeVO;
import com.github.computer114514.domian.entity.neo4j.node.AgencyNodeEntity;
import com.github.computer114514.domian.entity.neo4j.node.BaseNodeEntity;
import com.github.computer114514.domian.entity.neo4j.node.OTCNodeEntity;
import com.github.computer114514.domian.entity.neo4j.node.TTCNodeEntity;
import com.github.computer114514.enums.manager.organ.OrganManagerExceptionEnum;
import com.github.computer114514.exception.MyWebException;
import com.github.computer114514.mapper.neo4jRepository.OrganRepository;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.enums.OrganTypeEnum;
import com.github.computer114514.service.manager.organ.OrganService;
import com.github.computer114514.service.neo4j.AgencyService;
import com.github.computer114514.service.neo4j.IService;
import com.github.computer114514.service.neo4j.OTCService;
import com.github.computer114514.service.neo4j.TTCService;
import com.github.computer114514.utils.OrganUtil;
import com.github.computer114514.vo.manager.organ.NodeTreeVO;
import com.github.computer114514.vo.manager.organ.OrganTypeVO;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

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
    @Override
    public List<TreeVO> getOrganTree() {
        List<AgencyNodeEntity> agencyNodeEntities = agencyService.findAll();
        List<OTCNodeEntity> otcNodeEntities = otcService.findAll();
        List<TTCNodeEntity> ttcNodeEntities = ttcService.findAll();
        List<BaseNodeEntity> baseNodeEntities = new ArrayList<>();

        //整合为一个新的list
        baseNodeEntities.addAll(agencyNodeEntities);
        baseNodeEntities.addAll(otcNodeEntities);
        baseNodeEntities.addAll(ttcNodeEntities);
        //制作treevolist
        List<NodeTreeVO> nodeTreeVOList = baseNodeEntities.stream().map((baseNodeEntity) -> NodeTreeVO.builder().bid(baseNodeEntity.getBid()).label(baseNodeEntity.getName())
                .children(new ArrayList<>()).parentBid(baseNodeEntity.getParentId()).build()).toList();
        //制作map
        Map<Long, NodeTreeVO> nodeTreeVOMap = CollUtil.toMap(nodeTreeVOList, new HashMap<>(), NodeTreeVO::getBid);
        //遍历volist，map认亲
        for (NodeTreeVO nodeTreeVO : nodeTreeVOList) {
            NodeTreeVO parent = nodeTreeVOMap.get(nodeTreeVO.getParentBid());
            if (ObjectUtil.notEqual(parent,null)) {
                parent.getChildren().add(nodeTreeVO);
            }
        }

        //遍历完成，转化为treeVO
        return toTreeVO(nodeTreeVOList.stream().filter(nodeTreeVO -> nodeTreeVO.getParentBid()==null).toList());

    }

    @Override
    public OrganDTO getById(Long id) {
        return organRepository.getByBid(id);
    }

    @Override
    public List<OrganTypeVO> getOrganType() {
        OrganTypeEnum[] values = OrganTypeEnum.values();
        ArrayList<OrganTypeVO> organTypeVOS = new ArrayList<>();
        for (OrganTypeEnum organTypeEnum : values) {
            OrganTypeVO organTypeVO = new OrganTypeVO();
            organTypeVO.setCode(organTypeEnum.getCode());
            organTypeVO.setType(organTypeEnum.getValue());
            organTypeVOS.add(organTypeVO);
        }
        return organTypeVOS;
    }
//    //根据organDTO找到属于这个的bean来操作。
//    Integer code = organDTO.getType();
//    IService organServiceBean = OrganUtil.getOrganServiceBean(code);
//        if(ObjectUtil.isEmpty(organServiceBean)){
//        return ResponseEntity.error("类型错误");
//    }
//    BaseNodeEntity specificNodeByOrganDTO = OrganUtil.getSpecificNodeByOrganDTO(organDTO);
//        if(ObjectUtil.isEmpty(specificNodeByOrganDTO)){
//        return ResponseEntity.error("机构名称格式错误");
//    }
//    //处理bid，因该自己生成哦，而不是前端传过来，只有修改的时候是前端传过来的
//        specificNodeByOrganDTO.setBid(IdWorker.getId());
//    //直接创建，如果创建失败，怎么办？
//        try {
//        organServiceBean.create(specificNodeByOrganDTO);
//    } catch (Exception e) {
//        return ResponseEntity.error(e.getMessage());
//    }
//        return ResponseEntity.success();
    @Override
    public void create(OrganDTO organDTO) throws RuntimeException{
        //根据organDTO找到属于这个的bean来操作。
        Integer code = organDTO.getType();
        IService organServiceBean = OrganUtil.getOrganServiceBean(code);
        if(ObjectUtil.isEmpty(organServiceBean)){
//            return ResponseEntity.error("类型错误");
            throw new MyWebException(OrganManagerExceptionEnum.ORGAN_TYPE_ERROR);
        }
        BaseNodeEntity specificNodeByOrganDTO = OrganUtil.getSpecificNodeByOrganDTO(organDTO);
        if(ObjectUtil.isEmpty(specificNodeByOrganDTO)){
//            return ResponseEntity.error("机构名称格式错误");
            throw new MyWebException(OrganManagerExceptionEnum.ORGAN_NAME_ERROR);
        }
        //处理bid，因该自己生成哦，而不是前端传过来，只有修改的时候是前端传过来的
        specificNodeByOrganDTO.setBid(IdWorker.getId());
        //直接创建，如果创建失败，怎么办？
        organServiceBean.create(specificNodeByOrganDTO);
    }

    @Override
    public void update(OrganDTO organDTO) throws RuntimeException{
        Integer code = organDTO.getType();
        IService organServiceBean = OrganUtil.getOrganServiceBean(code);
        if(ObjectUtil.isEmpty(organServiceBean)){
//            return ResponseEntity.error("类型错误");
            throw new MyWebException(OrganManagerExceptionEnum.ORGAN_TYPE_ERROR);
        }
        BaseNodeEntity specificNodeByOrganDTO = OrganUtil.getSpecificNodeByOrganDTO(organDTO);
        //前端应该传过来一个bid
        if(ObjectUtil.isEmpty(specificNodeByOrganDTO)){
//            return ResponseEntity.error("机构名称格式错误");
            throw new MyWebException(OrganManagerExceptionEnum.ORGAN_NAME_ERROR);
        }
        Long id = organDTO.getId();
        if(ObjectUtil.isEmpty(id)){
            throw new MyWebException(OrganManagerExceptionEnum.OGRAN_ID_EMPTY);
        }
        specificNodeByOrganDTO.setBid(id);
        //直接创建，如果创建失败，怎么办？
        organServiceBean.update(specificNodeByOrganDTO);
    }

    @Override
    public void delete(Long bid) {
        organRepository.delete(bid);
    }

    private List<TreeVO> toTreeVO(@Nonnull List<NodeTreeVO> nodeTreeVOList) {
        //递归，确定递归参数，返回值
        //结束条件
        if(CollUtil.isEmpty(nodeTreeVOList)){
            return null;
        }
        //单层逻辑
        return nodeTreeVOList.stream().map(nodeTreeVO -> {
            //一个新的treeVO对象
            //你new不出来对象，因为没有构造函数！
            //孩子转化掉
            //设置其他参数
            return TreeVO.builder()
                    .children(toTreeVO(nodeTreeVO.getChildren()))
                    .label(nodeTreeVO.getLabel())
                    .id(StrUtil.toString(nodeTreeVO.getBid()))
                    .build();
        }).toList();


//        for (NodeTreeVO nodeTreeVO : nodeTreeVOList) {
//            //先把孩子给转化掉
//            List<TreeVO> childToTreeVOList = toTreeVO(nodeTreeVOList);
//            new
//        }
    }
}

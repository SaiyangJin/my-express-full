package com.github.computer114514.web.manager.service.impl.organ;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.common.vo.TreeVO;

import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.enums.OrganTypeEnum;
import com.github.computer114514.web.manager.service.organ.OrganService;
import com.github.computer114514.web.manager.vo.organ.NodeTreeVO;
import com.github.computer114514.web.manager.vo.organ.OrganTypeVO;
import com.github.computer114514.web.manager.vo.organ.OrganVO;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OrganWebServiceImpl implements OrganService {

    @Resource
    private OrganFeign organFeign;

    @Override
    public List<TreeVO> getOrganTree() {
        //获取到所有的机构对象
        List<BaseNodeDTO> baseNodeDTOList = organFeign.getAllOrgan();
        //制作treevolist
        List<NodeTreeVO> nodeTreeVOList = baseNodeDTOList.stream().map((baseNodeDTO) -> NodeTreeVO.builder().bid(baseNodeDTO.getBid()).label(baseNodeDTO.getName())
                .children(new ArrayList<>()).parentBid(baseNodeDTO.getParentId()).build()).toList();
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
    public OrganVO getById(Long id) {
        OrganDTO organDTO = organFeign.getById(id);
        return BeanUtil.copyProperties(organDTO,OrganVO.class);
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

    @Override
    public void create(OrganVO organVO) throws RuntimeException{
        OrganDTO organDTO = BeanUtil.copyProperties(organVO, OrganDTO.class);
        organFeign.create(organDTO);
    }

    @Override
    public void update(OrganVO organVO) throws RuntimeException{
        OrganDTO organDTO = BeanUtil.copyProperties(organVO, OrganDTO.class);
        organFeign.update(organDTO);
    }

    @Override
    public void delete(Long bid) {
        organFeign.delete(bid);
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
    }
}

package com.github.computer114514.organ.service.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.enums.OrganTypeEnum;
import com.github.computer114514.organ.service.entity.neo4j.node.AgencyNodeEntity;
import com.github.computer114514.organ.service.entity.neo4j.node.BaseNodeEntity;
import com.github.computer114514.organ.service.entity.neo4j.node.OTCNodeEntity;
import com.github.computer114514.organ.service.entity.neo4j.node.TTCNodeEntity;
import com.github.computer114514.organ.service.service.AgencyService;
import com.github.computer114514.organ.service.service.IService;
import com.github.computer114514.organ.service.service.OTCService;
import com.github.computer114514.organ.service.service.TTCService;


public class OrganUtil {
    /**
     * 本工具方法用于通过code找到对应的类，是一个典型的静态工厂方法
     */
    public static IService<? extends BaseNodeEntity> getOrganServiceBean(Integer code){
        OrganTypeEnum byCode = OrganTypeEnum.getByCode(code);
        if(byCode==null){
            return null;
        }
        String value = byCode.getValue();
        //switch 语句，如果jdk小于14就用这个
//        switch (value){
//            case "AGENCY" : return SpringUtil.getBean(AgencyService.class);
//            case "TTC": return SpringUtil.getBean(TTCService.class);
//            case "OTC" : return SpringUtil.getBean(OTCService.class);
//            default: return null;
//        }

        //以下是java14+的switch表达式，与三元表达式类似，表达式都返回一个值
        return switch (value){
            case "AGENCY" -> SpringUtil.getBean(AgencyService.class);
            case "TTC"-> SpringUtil.getBean(TTCService.class);
            case "OTC"->  SpringUtil.getBean(OTCService.class);
            default -> null;
        };

    }

    /**
     * 本工具方法用于通过 organDTO 中的 name 找到对应的节点实体类
     */
    public static BaseNodeEntity getSpecificNodeByOrganDTO(OrganDTO organDTO){
        String name = organDTO.getName();

        if(StrUtil.endWith(name,"转运中心")){
            return BeanUtil.copyProperties(organDTO, OTCNodeEntity.class);
        }else if(StrUtil.endWith(name,"分拣中心")){
            return BeanUtil.copyProperties(organDTO, TTCNodeEntity.class);
        }else if(StrUtil.endWith(name, "营业部")){
            return BeanUtil.copyProperties(organDTO, AgencyNodeEntity.class);
        }else{
            return null;
        }
    }

}

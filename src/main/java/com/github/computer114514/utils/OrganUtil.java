package com.github.computer114514.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.github.computer114514.domian.entity.node.AgencyNodeEntity;
import com.github.computer114514.domian.entity.node.BaseNodeEntity;
import com.github.computer114514.domian.entity.node.OTCNodeEntity;
import com.github.computer114514.domian.entity.node.TTCNodeEntity;
import com.github.computer114514.domian.entity.repository.BaseRepository;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.enums.OrganTypeEnum;
import com.github.computer114514.service.manager.OrganService;
import com.github.computer114514.service.neo4j.AgencyService;
import com.github.computer114514.service.neo4j.IService;
import com.github.computer114514.service.neo4j.OTCService;
import com.github.computer114514.service.neo4j.TTCService;

public class OrganUtil {
    public static IService getOrganServiceBean(Integer code){
        OrganTypeEnum byCode = OrganTypeEnum.getByCode(code);
        if(byCode==null){
            return null;
        }
        String value = byCode.getValue();
        switch (value){
            case "AGENCY" : return SpringUtil.getBean(AgencyService.class);
            case "TTC": return SpringUtil.getBean(TTCService.class);
            case "OTC" : return SpringUtil.getBean(OTCService.class);
            default: return null;
        }
    };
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

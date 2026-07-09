package com.github.computer114514.web.manager.service.impl.organ;
import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.scope.api.feign.OrganScopeFeign;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import com.github.computer114514.web.manager.service.organ.OrganScopeService;
import com.github.computer114514.web.manager.vo.mongo.OrganScopeVO;
import jakarta.annotation.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
@Service
public class OrganScopeWebServiceImpl implements OrganScopeService {
    @Resource
    private OrganScopeFeign organScopeFeign;
    @Override
    public OrganScopeVO getOrganScope(Long id) {
        return BeanUtil.copyProperties(organScopeFeign.getOrganScope(id), OrganScopeVO.class);
    }
    @Override
    public void save( OrganScopeVO organScopeVO) {
        OrganScopeDTO organScopeDTO = BeanUtil.copyProperties(organScopeVO, OrganScopeDTO.class);
        organScopeFeign.save(organScopeDTO);
    }
    @Override
    public void deleteOrganScope(Long id) {
        organScopeFeign.deleteOrganScope(id);
    }
}

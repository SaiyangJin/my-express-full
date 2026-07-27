package com.github.computer114514.web.manager.service.impl.organ;
import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.scope.api.feign.ScopeFeign;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import com.github.computer114514.web.manager.service.organ.OrganScopeService;
import com.github.computer114514.web.manager.vo.mongo.OrganScopeVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
@Service
public class OrganScopeWebServiceImpl implements OrganScopeService {
    @Resource
    private ScopeFeign scopeFeign;
    @Override
    public OrganScopeVO getOrganScope(Long id) {
        return BeanUtil.copyProperties(scopeFeign.getOrganScope(id), OrganScopeVO.class);
    }
    @Override
    public void save( OrganScopeVO organScopeVO) {
        OrganScopeDTO organScopeDTO = BeanUtil.copyProperties(organScopeVO, OrganScopeDTO.class);
        scopeFeign.saveOrgan(organScopeDTO);
    }
    @Override
    public void deleteOrganScope(Long id) {
        scopeFeign.deleteOrganScope(id);
    }
}

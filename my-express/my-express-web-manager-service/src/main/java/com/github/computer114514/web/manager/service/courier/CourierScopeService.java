package com.github.computer114514.web.manager.service.courier;



import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeSaveVO;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeVO;
import jakarta.validation.Valid;

import java.util.List;

public interface CourierScopeService {
    void save(@Valid CourierScopeSaveVO courierScopeSaveVO);

    CourierScopeVO getByCourierId(Long id);

    void deleteByCourierID(Long id);
}

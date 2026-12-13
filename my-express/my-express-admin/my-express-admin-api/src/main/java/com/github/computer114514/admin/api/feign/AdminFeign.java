package com.github.computer114514.admin.api.feign;

import com.github.computer114514.admin.domain.dto.AdminLoginRequestDTO;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.common.vo.BaseLoginVO;
import jakarta.annotation.Resource;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(name = "admin-service")
public interface AdminFeign {
    @PostMapping("/admin/login")
    BaseLoginVO<BaseInfoDTO> login(@RequestBody AdminLoginRequestDTO adminLoginRequestDTO);
}

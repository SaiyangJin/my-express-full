package com.github.computer114514.admin.service.controller;

import com.github.computer114514.admin.domain.dto.AdminLoginRequestDTO;
import com.github.computer114514.admin.service.service.AdminService;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

@RequestMapping("/admin")
public class AdminController {
    @Resource
    private AdminService adminService;
    @PostMapping("/login")
    BaseLoginVO<BaseInfoDTO> login(@RequestBody @Valid AdminLoginRequestDTO adminLoginRequestDTO){
        return adminService.login(adminLoginRequestDTO);
    };
}

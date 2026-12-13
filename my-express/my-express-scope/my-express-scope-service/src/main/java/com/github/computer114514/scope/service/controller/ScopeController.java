package com.github.computer114514.scope.service.controller;

import com.github.computer114514.scope.api.feign.ScopeFeign;
import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeQueryDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import com.github.computer114514.scope.service.service.CourierScopeService;
import com.github.computer114514.scope.service.service.OrganScopeService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/scope")
@RestController
public class ScopeController {
    @Resource
    private CourierScopeService courierScopeService;
    @Resource
    private OrganScopeService organScopeService;
    @PostMapping("/courier/save")
    void saveCourier(@RequestBody CourierScopeSaveDTO courierScopeSaveDTO) {
        courierScopeService.save(courierScopeSaveDTO);
    };
    @GetMapping("/courier/get/{id}")
    CourierScopeQueryDTO getByCourierId(@PathVariable("id") Long id){
       return courierScopeService.getByCourierId(id);
    };
    @PostMapping("/courier/delete/{id}")
    void deleteByCourierID(@PathVariable("id") Long id){
        courierScopeService.deleteByCourierID(id);
    };

    /**
     * 通过point获取到相关区域的快递员
     *
     * @param longitude
     * @param latitude
     * @return
     */
    @GetMapping("/courier/getByPoint")
    List<CourierScopeQueryDTO> findCourierByPoint(Double longitude, Double latitude) {
        return courierScopeService.findCourierByPoint(longitude, latitude);

    }
    @GetMapping("/organ/get/{id}")
    OrganScopeDTO getOrganScope(@PathVariable("id") Long id) {
        return organScopeService.getOrganScope(id);
    }
    @GetMapping("/organ/getByCoordinate")
    OrganScopeDTO getOrganByCoordinate(Double longitude, Double latitude) {
        return organScopeService.getOrganByCoordinate(longitude, latitude);
    }
    @PostMapping("/organ/save")
    void save(@RequestBody OrganScopeDTO organScopeDTO) {
        organScopeService.save(organScopeDTO);
    }
    @PostMapping("/organ/delete/{id}")
    void deleteOrganScope(@NotNull(message = "id不能为空") Long id) {
        organScopeService.deleteOrganScope(id);
    }

}

package com.github.computer114514.scope.api.feign;

import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeQueryDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import jakarta.validation.constraints.NotNull;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@FeignClient(name = "scope-service")
public interface ScopeFeign {
    @PostMapping("/scope/courier/save")
    void saveCourier(@RequestBody CourierScopeSaveDTO courierScopeSaveDTO);

    @GetMapping("/scope/courier/get/{id}")
    CourierScopeQueryDTO getByCourierId(@PathVariable("id") Long id);

    @PostMapping("/scope/courier/delete/{id}")
    void deleteByCourierID(@PathVariable("id") Long id);
    /**
     * 通过point获取到相关区域的快递员
     *
     * @param longitude
     * @param latitude
     * @return
     */
    @GetMapping("/scope/courier/getByPoint")
    List<CourierScopeQueryDTO> findCourierByPoint(@RequestParam Double longitude,@RequestParam Double latitude);

    @GetMapping("/scope/organ/get/{id}")
    OrganScopeDTO getOrganScope(@PathVariable("id") Long id);

    @PostMapping("/scope/organ/delete/{id}")
    void deleteOrganScope(@PathVariable("id") Long id);

    @PostMapping("/scope/organ/save")
    void saveOrgan(@RequestBody OrganScopeDTO organScopeDTO);

    @GetMapping("/scope/organ/getByCoordinate")
    OrganScopeDTO getOrganByCoordinate(@RequestParam Double longitude,@RequestParam  Double latitude);
}

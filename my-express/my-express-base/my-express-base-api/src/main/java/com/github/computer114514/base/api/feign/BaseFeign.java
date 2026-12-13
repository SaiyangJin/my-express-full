package com.github.computer114514.base.api.feign;

import com.github.computer114514.base.domain.dto.AddressBookDTO;
import com.github.computer114514.base.domain.dto.StatsDTO;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name = "base-service")
public interface BaseFeign {
    @PostMapping("/base/addressBook/page")
    BasePageVO<AddressBookDTO> getPage(@RequestBody BasePageRequestDTO basePageRequestDTO);

    @PostMapping("/base/addressBook/create")
    void create(@RequestBody AddressBookDTO addressBookDTO);

    @PostMapping("/base/addressBook/update")
    void update(@RequestBody AddressBookDTO addressBookDTO);

    @DeleteMapping("/base/addressBook/{id}")
    void delete(@PathVariable("id") Long id);


    @PostMapping("/base/truck/create")
    void createTruck(@RequestBody TruckDTO truckDTO);

    @PostMapping("/base/truck/update")
    void updateTruck(@RequestBody TruckDTO truckDTO);

    @PostMapping("/base/truck/page")
    BasePageDTO<TruckDTO> getTruck(@RequestBody BasePageRequestDTO basePageRequestDTO);

    @DeleteMapping("/base/truck/{id}")
    void deleteTruck(@PathVariable("id") Long id);

    @GetMapping("/base/truck/{truckId}")
    TruckDTO getByTruckId(@PathVariable("truckId") Long truckId);

    @GetMapping("/base/truck/undispatched/{organId}")
    TruckDTO getUnDispatchedTruck(@PathVariable("organId") Long organId);

    @PostMapping("/base/truck/{truckId}/bind/{courierId}")
    void bindCourier2Truck(@PathVariable("truckId") Long truckId,
                           @PathVariable("courierId") Long courierId);

    @PostMapping("/base/truck/{truckId}/status")
    void setTruckStatus(@PathVariable("truckId") Long truckId,
                        @RequestParam("status") TruckStatusEnum truckStatusEnum);

    @GetMapping("/base/stats/overview")
    StatsDTO getStats();

    @GetMapping("/base/stats/organ/{organId}")
    StatsDTO getOrganStats(@PathVariable("organId") Long organId);
}

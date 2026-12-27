package com.github.computer114514.base.service.service.impl;

import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.base.domain.enums.TruckExceptionEnum;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import com.github.computer114514.base.service.entity.TruckEntity;
import com.github.computer114514.base.service.mapper.TruckMapper;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.rabbit.CacheRemoveMsgDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static com.github.computer114514.common.constant.RabbitMqConstant.CACHE_REMOVE_FANOUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TruckServiceImpl.createTruck 的纯单元测试：
 * 用 Mockito 模拟 TruckMapper，不启动 Spring、不连接数据库，只验证 Service 的分支逻辑和字段处理。
 */
@ExtendWith(MockitoExtension.class)
//装上Junit扩展，实现Mock功能，无Spring，很快
class TruckServiceImplTest {


    //Mock模拟一个 TruckMapper
    @Mock
    private TruckMapper truckMapper;

    //RabbitTemplate 是具体类，Mockito 在 JDK25 下无法 mock，这里用子类记录发出的消息
    private static class FakeRabbitTemplate extends RabbitTemplate {
        final List<Object[]> messages = new ArrayList<>();

        @Override
        public void convertAndSend(String exchange, String routingKey, Object message) {
            messages.add(new Object[]{exchange, routingKey, message});
        }
    }

    private FakeRabbitTemplate rabbitTemplate;

    private TruckServiceImpl truckService;

    //没有Spring，只能手动赋值对象，这里BeforeEach是每个@Test方法之前都会执行
    @BeforeEach
    void setUp() {
        rabbitTemplate = new FakeRabbitTemplate();
        truckService = new TruckServiceImpl(truckMapper, rabbitTemplate);
        // ServiceImpl.save() 内部用的是父类的 baseMapper 字段，手动注入 mock
        ReflectionTestUtils.setField(truckService, "baseMapper", truckMapper);
    }

    private TruckDTO buildTruckDTO() {
        TruckDTO dto = new TruckDTO();
        dto.setNumber("苏F123456");
        dto.setOrganId(2068882907082412035L);
        dto.setType(TruckTypeEnum.LIGHT);
        dto.setWeight(5000);
        dto.setVolume(20000);
        return dto;
    }

    @Test
    @DisplayName("车牌号已存在：抛 NUMBER_EXIST，不执行插入")
    void createTruck_whenNumberExists_shouldThrowAndNotInsert() {
        when(truckMapper.selectCount(any())).thenReturn(1L);

        MyWebException ex = assertThrows(MyWebException.class,
                () -> truckService.createTruck(buildTruckDTO()));

        assertEquals(TruckExceptionEnum.NUMBER_EXIST.getCode(), ex.getCode());
        assertEquals(TruckExceptionEnum.NUMBER_EXIST.getValue(), ex.getMsg());
        verify(truckMapper, never()).insert(any(TruckEntity.class));
    }

    @Test
    @DisplayName("车牌号不存在：正常保存，状态强制 RELAX、下一站置空，其余字段从 DTO 拷贝")
    void createTruck_whenNumberNotExists_shouldInsertWithDefaultFields() {
        when(truckMapper.selectCount(any())).thenReturn(0L);
        when(truckMapper.insert(any(TruckEntity.class))).thenReturn(1);

        TruckDTO dto = buildTruckDTO();
        // 故意传一些不该保留的值，验证 createTruck 会覆盖/清空
        dto.setId(999L);
        dto.setStatus(TruckStatusEnum.TRANSPORTING);
        dto.setNextOrganId(123L);

        truckService.createTruck(dto);

        ArgumentCaptor<TruckEntity> captor = ArgumentCaptor.forClass(TruckEntity.class);
        verify(truckMapper).insert(captor.capture());
        TruckEntity saved = captor.getValue();

        assertEquals("苏F123456", saved.getNumber());
        assertEquals(2068882907082412035L, saved.getOrganId());
        assertEquals(TruckTypeEnum.LIGHT, saved.getType());
        assertEquals(5000, saved.getWeight());
        assertEquals(20000, saved.getVolume());
        assertSame(TruckStatusEnum.RELAX, saved.getStatus());
        assertNull(saved.getNextOrganId());
    }

    @Test
    @DisplayName("车牌号为空：跳过查重（交给数据库 NOT NULL 约束），仍会尝试插入")
    void createTruck_whenNumberBlank_shouldSkipDuplicateCheck() {
        //规定当 truckMapper.insert(any(TruckEntity.class)) 方法被执行的时候，固定返回1，不要真的去执行插入操作
        when(truckMapper.insert(any(TruckEntity.class))).thenReturn(1);

        TruckDTO dto = buildTruckDTO();
        dto.setNumber("   ");

        truckService.createTruck(dto);

        verify(truckMapper, never()).selectCount(any());
        verify(truckMapper).insert(any(TruckEntity.class));
    }

    // ==================== updateTruck ====================

    @Test
    @DisplayName("更新车辆：车辆不存在 -> 抛 CAR_NOT_FOUND，不更新、不发消息")
    void updateTruck_whenTruckNotFound_shouldThrow() {
        when(truckMapper.selectById(1L)).thenReturn(null);
        TruckDTO dto = buildTruckDTO();
        dto.setId(1L);

        MyWebException ex = assertThrows(MyWebException.class,
                () -> truckService.updateTruck(dto));

        assertEquals(TruckExceptionEnum.CAR_NOT_FOUND.getCode(), ex.getCode());
        verify(truckMapper, never()).updateById(any(TruckEntity.class));
        assertEquals(0, rabbitTemplate.messages.size());
    }

    @Test
    @DisplayName("更新车辆：车牌与其他车辆冲突 -> 抛 NUMBER_EXIST，不更新、不发消息")
    void updateTruck_whenNumberConflicts_shouldThrow() {
        TruckEntity exist = new TruckEntity();
        exist.setId(1L);
        when(truckMapper.selectById(1L)).thenReturn(exist);
        when(truckMapper.selectCount(any())).thenReturn(1L);

        TruckDTO dto = buildTruckDTO();
        dto.setId(1L);

        MyWebException ex = assertThrows(MyWebException.class,
                () -> truckService.updateTruck(dto));

        assertEquals(TruckExceptionEnum.NUMBER_EXIST.getCode(), ex.getCode());
        verify(truckMapper, never()).updateById(any(TruckEntity.class));
        assertEquals(0, rabbitTemplate.messages.size());
    }

    @Test
    @DisplayName("更新车辆：正常更新 -> 更新字段并广播清除 truck 缓存")
    void updateTruck_whenValid_shouldUpdateAndBroadcastCacheRemove() {
        TruckEntity exist = new TruckEntity();
        exist.setId(1L);
        when(truckMapper.selectById(1L)).thenReturn(exist);
        when(truckMapper.selectCount(any())).thenReturn(0L);
        when(truckMapper.updateById(any(TruckEntity.class))).thenReturn(1);

        TruckDTO dto = buildTruckDTO();
        dto.setId(1L);
        dto.setNumber("苏F654321");

        truckService.updateTruck(dto);

        ArgumentCaptor<TruckEntity> entityCaptor = ArgumentCaptor.forClass(TruckEntity.class);
        verify(truckMapper).updateById(entityCaptor.capture());
        assertEquals(1L, entityCaptor.getValue().getId());
        assertEquals("苏F654321", entityCaptor.getValue().getNumber());

        assertEquals(1, rabbitTemplate.messages.size());
        Object[] sent = rabbitTemplate.messages.get(0);
        assertEquals(CACHE_REMOVE_FANOUT, sent[0]);
        assertEquals("", sent[1]);
        CacheRemoveMsgDTO msg = (CacheRemoveMsgDTO) sent[2];
        assertEquals("truck", msg.getCacheNames());
        assertEquals("1", msg.getKey());
    }

    // ==================== deleteTruck ====================

    @Test
    @DisplayName("删除车辆：影响 0 行 -> 抛 CAR_NOT_FOUND，不发消息")
    void deleteTruck_whenNotFound_shouldThrow() {
        when(truckMapper.deleteById(1L)).thenReturn(0);

        MyWebException ex = assertThrows(MyWebException.class,
                () -> truckService.deleteTruck(1L));

        assertEquals(TruckExceptionEnum.CAR_NOT_FOUND.getCode(), ex.getCode());
        assertEquals(0, rabbitTemplate.messages.size());
    }

    @Test
    @DisplayName("删除车辆：正常删除 -> 广播清除 truck 缓存")
    void deleteTruck_whenValid_shouldBroadcastCacheRemove() {
        when(truckMapper.deleteById(1L)).thenReturn(1);

        truckService.deleteTruck(1L);

        assertEquals(1, rabbitTemplate.messages.size());
        Object[] sent = rabbitTemplate.messages.get(0);
        assertEquals(CACHE_REMOVE_FANOUT, sent[0]);
        assertEquals("", sent[1]);
        CacheRemoveMsgDTO msg = (CacheRemoveMsgDTO) sent[2];
        assertEquals("truck", msg.getCacheNames());
        assertEquals("1", msg.getKey());
    }

    // ==================== getTruck（分页） ====================

    @Test
    @DisplayName("分页查询车辆：返回记录正确转换为 DTO，count 为当前页记录数")
    @SuppressWarnings("unchecked")
    void getTruck_shouldConvertPageRecordsToDTOList() {
        TruckEntity e1 = new TruckEntity();
        e1.setId(1L);
        e1.setNumber("苏F111111");
        e1.setStatus(TruckStatusEnum.RELAX);
        TruckEntity e2 = new TruckEntity();
        e2.setId(2L);
        e2.setNumber("苏F222222");
        e2.setStatus(TruckStatusEnum.TRANSPORTING);

        Page<TruckEntity> page = new Page<>(1, 10);
        page.setRecords(List.of(e1, e2));
        when(truckMapper.selectPage(any(Page.class), any())).thenReturn(page);

        BasePageRequestDTO request = new BasePageRequestDTO();
        request.setPageNum(1);
        request.setPageSize(10);

        BasePageDTO<TruckDTO> result = truckService.getTruck(request);

        assertEquals(2L, result.getCount());
        assertEquals(2, result.getList().size());
        assertEquals(1L, result.getList().get(0).getId());
        assertEquals("苏F111111", result.getList().get(0).getNumber());
        assertEquals(TruckStatusEnum.RELAX, result.getList().get(0).getStatus());
        assertEquals(2L, result.getList().get(1).getId());
        assertEquals("苏F222222", result.getList().get(1).getNumber());
    }

    // ==================== getByTruckId ====================

    @Test
    @DisplayName("按 id 查询车辆：存在时返回 DTO，字段拷贝正确")
    void getByTruckId_whenExists_shouldReturnDTO() {
        TruckEntity entity = new TruckEntity();
        entity.setId(10L);
        entity.setNumber("苏F333333");
        entity.setOrganId(2068882907082412035L);
        entity.setType(TruckTypeEnum.HEAVY);
        entity.setWeight(10000);
        entity.setVolume(50000);
        entity.setStatus(TruckStatusEnum.RELAX);
        when(truckMapper.selectById(10L)).thenReturn(entity);

        TruckDTO dto = truckService.getByTruckId(10L);

        assertNotNull(dto);
        assertEquals(10L, dto.getId());
        assertEquals("苏F333333", dto.getNumber());
        assertEquals(2068882907082412035L, dto.getOrganId());
        assertEquals(TruckTypeEnum.HEAVY, dto.getType());
        assertEquals(10000, dto.getWeight());
        assertEquals(50000, dto.getVolume());
        assertEquals(TruckStatusEnum.RELAX, dto.getStatus());
    }

    @Test
    @DisplayName("按 id 查询车辆：不存在时返回 null")
    void getByTruckId_whenNotExists_shouldReturnNull() {
        when(truckMapper.selectById(99L)).thenReturn(null);

        TruckDTO dto = truckService.getByTruckId(99L);

        assertNull(dto);
    }
}

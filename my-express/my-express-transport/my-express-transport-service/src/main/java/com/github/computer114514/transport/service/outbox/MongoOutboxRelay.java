package com.github.computer114514.transport.service.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.computer114514.common.constant.OutboxConstant;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.entity.MongoOutboxEntity;
import com.github.computer114514.transport.service.entity.route.RouteEntity;
import com.github.computer114514.transport.service.mapper.MongoOutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonLineString;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mongo Outbox 中继：扫描 mongo_message_outbox 表，把路线等数据写入 Mongo。
 * 运行在 transport-service（它本身就有 MongoTemplate）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MongoOutboxRelay {

    private final MongoOutboxMapper mongoOutboxMapper;
    private final ObjectMapper objectMapper;
    private final MongoTemplate mongoTemplate;

    @Scheduled(fixedDelay = 10000)
    public void consumeMongoMessageBox() {
        List<MongoOutboxEntity> outboxEntities = mongoOutboxMapper.selectPending(100, LocalDateTime.now());
        for (MongoOutboxEntity outboxEntity : outboxEntities) {
            int i = mongoOutboxMapper.claimMessage(outboxEntity.getId(), LocalDateTime.now().plusMinutes(3));
            if (i == 0) {
                continue;
            }
            try {
                handle(outboxEntity);
                mongoOutboxMapper.markSent(outboxEntity.getId());
            } catch (Exception e) {
                int count = mongoOutboxMapper.markRetry(outboxEntity.getId(), LocalDateTime.now().plusSeconds(10), 3);
                if (count > 0) {
                    log.warn("mongo outbox id为{}的信息执行失败，错误信息为", outboxEntity.getId(), e);
                }
            }
        }
    }

    private void handle(MongoOutboxEntity outboxEntity) throws Exception {
        if (!OutboxConstant.MONGO_ACTION_ROUTE_SAVE.equals(outboxEntity.getAction())) {
            throw new MyException("不支持的Mongo outbox动作: " + outboxEntity.getAction());
        }
        RouteDTO routeDTO = objectMapper.readValue(outboxEntity.getPayload(), RouteDTO.class);
        List<Point> points = routeDTO.getPointList().stream()
                .map(coordinate -> new Point(coordinate.getLongitude(), coordinate.getLatitude()))
                .toList();
        RouteEntity routeEntity = new RouteEntity();
        // _id 用 orderId，重试覆盖同一文档，天然幂等
        routeEntity.setId(routeDTO.getOrderId());
        routeEntity.setOrderId(routeDTO.getOrderId());
        routeEntity.setStartId(routeDTO.getStartId());
        routeEntity.setEndId(routeDTO.getEndId());
        routeEntity.setOrganIdList(routeDTO.getOrganIdList());
        routeEntity.setLine(new GeoJsonLineString(points));
        mongoTemplate.save(routeEntity);
        log.info("订单{}的路线已写入Mongo", routeDTO.getOrderId());
    }

    @Scheduled(fixedDelay = 600000)
    public void clearClaimedMongoMessages() {
        mongoOutboxMapper.clearClaimedMessage(LocalDateTime.now());
    }
}

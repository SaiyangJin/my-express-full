package com.github.computer114514.track.service.service;

import org.springframework.data.repository.query.Param;

public interface TrackService {
    void create(Long startBid,Long endBid);
}

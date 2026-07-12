package com.github.computer114514.web.manager.service.line;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.web.manager.vo.line.TransportLineShowVO;
import com.github.computer114514.web.manager.vo.line.TransportLineVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.RequestParam;

public interface LineService {
    BasePageVO<TransportLineShowVO> getLinePageList(@Valid BasePageRequestDTO basePageRequestDTO);

    void create(@Valid TransportLineVO transportLineVO);

    void updateCourier(@Valid TransportLineVO transportLineVO);

    void delete(@NotNull(message = "机构数据异常") Long firstBid
            ,@NotNull(message = "机构数据异常")  Long secondBid);
}

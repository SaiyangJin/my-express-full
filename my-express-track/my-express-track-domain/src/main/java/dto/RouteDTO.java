package dto;

import com.mongodb.client.model.geojson.Point;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RouteDTO {
    private  Long startBid;
    private String orderId;
    private  Long endBid;
    private List<Point> pointList;
}

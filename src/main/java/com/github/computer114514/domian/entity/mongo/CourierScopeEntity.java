package com.github.computer114514.domian.entity.mongo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.neo4j.core.schema.Id;

@Document(collection = "courier_scope")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierScopeEntity {
    @Id
    private String _id;

    private String name;

    private Long courierId;
}

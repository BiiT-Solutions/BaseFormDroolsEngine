package com.biit.drools.baseform.rest.api;

import com.biit.server.rest.BasicServices;
import com.biit.drools.baseform.core.controllers.MyEntityController;
import com.biit.drools.baseform.core.converters.MyEntityConverter;
import com.biit.drools.baseform.core.converters.models.MyEntityConverterRequest;
import com.biit.drools.baseform.core.providers.MyEntityProvider;
import com.biit.drools.baseform.core.models.MyEntityDTO;
import com.biit.drools.baseform.persistence.entities.MyEntity;
import com.biit.drools.baseform.persistence.repositories.MyEntityRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/entities")
public class MyEntityServices extends BasicServices<MyEntity, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter, MyEntityController> {

    public MyEntityServices(MyEntityController controller) {
        super(controller);
    }
}

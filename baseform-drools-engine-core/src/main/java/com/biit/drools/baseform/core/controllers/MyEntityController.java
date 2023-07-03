package com.biit.drools.baseform.core.controllers;


import com.biit.drools.baseform.core.converters.MyEntityConverter;
import com.biit.drools.baseform.core.converters.models.MyEntityConverterRequest;
import com.biit.drools.baseform.core.exceptions.MyEntityNotFoundException;
import com.biit.drools.baseform.core.models.MyEntityDTO;
import com.biit.drools.baseform.core.providers.MyEntityProvider;
import com.biit.drools.baseform.persistence.entities.MyEntity;
import com.biit.drools.baseform.persistence.repositories.MyEntityRepository;
import com.biit.server.controller.BasicElementController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class MyEntityController extends BasicElementController<MyEntity, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter> {

    @Autowired
    protected MyEntityController(MyEntityProvider provider, MyEntityConverter converter) {
        super(provider, converter);
    }

    @Override
    protected MyEntityConverterRequest createConverterRequest(MyEntity myEntity) {
        return new MyEntityConverterRequest(myEntity);
    }

    public MyEntityDTO getByName(String name) {
        return getConverter().convert(new MyEntityConverterRequest(getProvider().findByName(name).orElseThrow(() ->
                new MyEntityNotFoundException(this.getClass(),
                        "No MyEntity with name '" + name + "' found on the system."))));
    }
}

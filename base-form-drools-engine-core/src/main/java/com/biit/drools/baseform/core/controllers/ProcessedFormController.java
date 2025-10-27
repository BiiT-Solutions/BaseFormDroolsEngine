package com.biit.drools.baseform.core.controllers;

/*-
 * #%L
 * Base Form Drools Engine (Core)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */


import com.biit.drools.baseform.core.converters.ProcessedFormConverter;
import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.exceptions.FormNotFoundException;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.core.providers.ProcessedFormProvider;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.server.controller.ElementController;
import com.biit.server.security.IUserOrganizationProvider;
import com.biit.server.security.model.IUserOrganization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ProcessedFormController extends ElementController<ProcessedForm, Long, ProcessedFormDTO, ProcessedFormRepository,
        ProcessedFormProvider, ProcessedFormConverterRequest, ProcessedFormConverter> {

    @Autowired
    protected ProcessedFormController(ProcessedFormProvider provider, ProcessedFormConverter converter,
                                      List<IUserOrganizationProvider<? extends IUserOrganization>> userOrganizationProvider) {
        super(provider, converter, userOrganizationProvider);
    }

    @Override
    protected ProcessedFormConverterRequest createConverterRequest(ProcessedForm processedForm) {
        return new ProcessedFormConverterRequest(processedForm);
    }

    public ProcessedFormDTO findLatest(String name, Integer version, String organization, String createdBy) {
        return convert(getProvider()
                .findLatest(name, version, createdBy, organization)
                .orElseThrow(() -> new FormNotFoundException(this.getClass(),
                        "No form found with name '" + name + "', version '" + version + "', creator '"
                                + createdBy + "' and organization '" + organization + "'.")));
    }

    public List<ProcessedFormDTO> findBy(String name, Integer version, String organization, String createdBy,
                                         LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        return convertAll(getProvider().findBy(name, version, organization, createdBy, lowerTimeBoundary, upperTimeBoundary));
    }
}

package com.biit.drools.baseform.core.converters;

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

import com.biit.drools.baseform.core.converters.models.ProcessedFormConverterRequest;
import com.biit.drools.baseform.core.models.ProcessedFormDTO;
import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.server.controller.converters.ElementConverter;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class ProcessedFormConverter extends ElementConverter<ProcessedForm, ProcessedFormDTO, ProcessedFormConverterRequest> {


    @Override
    protected ProcessedFormDTO convertElement(ProcessedFormConverterRequest from) {
        final ProcessedFormDTO processedFormDTO = new ProcessedFormDTO();
        BeanUtils.copyProperties(from.getEntity(), processedFormDTO);
        return processedFormDTO;
    }

    @Override
    public ProcessedForm reverse(ProcessedFormDTO to) {
        if (to == null) {
            return null;
        }
        final ProcessedForm processedForm = new ProcessedForm();
        BeanUtils.copyProperties(to, processedForm);
        return processedForm;
    }
}

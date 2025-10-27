package com.biit.drools.baseform.core.controllers.kafka.payloads;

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

import com.biit.kafka.events.EventPayload;

public class DroolsVariablePayload implements EventPayload {

    private String variableName;

    private String variableValue;

    public DroolsVariablePayload() {
        super();
    }

    public DroolsVariablePayload(String variableName, String variableValue) {
        this();
        this.variableName = variableName;
        this.variableValue = variableValue;
    }


    public String getVariableName() {
        return variableName;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    public String getVariableValue() {
        return variableValue != null ? variableValue : "";
    }

    public void setVariableValue(String variableValue) {
        this.variableValue = variableValue;
    }
}

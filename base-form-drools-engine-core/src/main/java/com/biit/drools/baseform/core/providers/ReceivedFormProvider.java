package com.biit.drools.baseform.core.providers;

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

import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.server.providers.ElementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.biit.database.encryption.KeyProperty.getEncryptionKey;

@Service
public class ReceivedFormProvider extends ElementProvider<ReceivedForm, Long, ReceivedFormRepository> {

    @Autowired
    public ReceivedFormProvider(ReceivedFormRepository repository) {
        super(repository);
    }


    public List<ReceivedForm> findBy(String name, Integer version, String organization, String createdBy,
                                     LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        final List<ReceivedForm> results;
        if (getEncryptionKey() != null && !getEncryptionKey().isBlank()) {
            results = getRepository().findByHash(name, version, organization, createdBy, lowerTimeBoundary, upperTimeBoundary);
        } else {
            results = getRepository().findBy(name, version, organization, createdBy, lowerTimeBoundary, upperTimeBoundary);
        }
        return results;
    }

    public Optional<ReceivedForm> findLatest(String name, Integer version, String createdBy, String organization) {
        final List<ReceivedForm> results;
        if (getEncryptionKey() != null && !getEncryptionKey().isBlank()) {
            results = getRepository().findLatestByHash(name, version, createdBy, organization);
        } else {
            results = getRepository().findLatest(name, version, createdBy, organization);
        }
        if (results.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(results.get(0));
    }

}

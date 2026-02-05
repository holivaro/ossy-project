package io.ossy.api.mapper;

import io.ossy.api.dto.CreateRepositoryRequest;
import io.ossy.api.dto.RepositoryDto;
import io.ossy.core.domain.Repository;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RepositoryMapper {
    RepositoryDto toDto(Repository repository);
    Repository toEntity(CreateRepositoryRequest request);
}

package com.example.passagensapi.mappers;

import com.example.passagensapi.dtos.PassagemRequestDTO;
import com.example.passagensapi.dtos.PassagemResponseDTO;
import com.example.passagensapi.models.Passagem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PassagemMapper {

    @Mapping(target = "id", ignore = true)
    Passagem toEntity(PassagemRequestDTO dto);

    PassagemResponseDTO toResponseDTO(Passagem passagem);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDTO(PassagemRequestDTO dto, @MappingTarget Passagem passagem);
}

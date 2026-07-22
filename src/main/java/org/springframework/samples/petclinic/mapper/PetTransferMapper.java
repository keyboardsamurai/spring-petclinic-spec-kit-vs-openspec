package org.springframework.samples.petclinic.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.samples.petclinic.model.PetTransfer;
import org.springframework.samples.petclinic.rest.dto.PetTransferDto;

/**
 * Map PetTransfer & PetTransferDto using mapstruct
 */
@Mapper
public interface PetTransferMapper {

    @Mapping(source = "pet.id", target = "petId")
    @Mapping(source = "previousOwner.id", target = "previousOwnerId")
    @Mapping(source = "newOwner.id", target = "newOwnerId")
    PetTransferDto toPetTransferDto(PetTransfer petTransfer);

    default java.time.OffsetDateTime map(java.time.LocalDateTime value) {
        return value == null ? null : value.atZone(java.time.ZoneId.systemDefault()).toOffsetDateTime();
    }
}

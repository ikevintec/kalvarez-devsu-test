package com.alvarez.kd.devsu.adapter.in.web.dto;

import com.alvarez.kd.devsu.domain.Person;

public class PersonDtoMapper {

    public static Person dtoToDomain(PersonRequest personRequest) {
        return Person.builder()
                .name(personRequest.getName())
                .gender(personRequest.getGender())
                .age(personRequest.getAge())
                .identification(personRequest.getIdentification())
                .address(personRequest.getAddress())
                .phone(personRequest.getPhone())
                .build();
    }

    public static PersonResponse domainToDto(Person person) {
        return PersonResponse.builder()
                .id(person.getId())
                .name(person.getName())
                .gender(person.getGender())
                .age(person.getAge())
                .identification(person.getIdentification())
                .address(person.getAddress())
                .phone(person.getPhone())
                .build();
    }
}

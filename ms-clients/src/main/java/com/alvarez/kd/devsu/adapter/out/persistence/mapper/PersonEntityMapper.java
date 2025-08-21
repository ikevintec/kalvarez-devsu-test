package com.alvarez.kd.devsu.adapter.out.persistence.mapper;

import com.alvarez.kd.devsu.adapter.out.persistence.entity.PersonEntity;
import com.alvarez.kd.devsu.domain.Person;

public class PersonEntityMapper {

    public static Person entityToDomain(PersonEntity personEntity) {
        return Person.builder()
                .id(personEntity.getId())
                .name(personEntity.getName())
                .gender(personEntity.getGender())
                .age(personEntity.getAge())
                .identification(personEntity.getIdentification())
                .address(personEntity.getAddress())
                .phone(personEntity.getPhone())
                .build();
    }

    public static PersonEntity domainToEntity(Person person) {
        return PersonEntity.builder()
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

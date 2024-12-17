package fr.univlyon1.m1if.m1if03.resas_api.dto;

import java.util.List;

public record UserResponseDto(String login, String name, List<LinkDto> ownedReservations, List<LinkDto> registeredReservations) {}

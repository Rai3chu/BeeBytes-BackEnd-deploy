package com.beebytes.BeeBytes.application.dto.request;

/** Corpo do POST /api/tutoriais/{tipo}/concluir. stack = slug (front, back, mobile, gamedev, ia). */
public record ConcluirTutorialDTO(String stack) {}

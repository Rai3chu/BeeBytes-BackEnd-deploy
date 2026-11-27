package com.beebytes.BeeBytes.domain.model.enums;

/** Interpretação do campo "mergeable" devolvido pela API do GitHub. */
public enum EstadoMerge {
    INTEGRAVEL,     // mergeable = true
    CONFLITO,       // mergeable = false
    INDETERMINADO   // mergeable = null (GitHub ainda está calculando)
}

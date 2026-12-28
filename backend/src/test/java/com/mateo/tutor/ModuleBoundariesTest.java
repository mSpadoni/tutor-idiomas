package com.mateo.tutor;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Comprueba los límites entre módulos leyendo las clases, sin encender la app. */
class ModuleBoundariesTest {

    // ApplicationModules: la lista de módulos. Cada carpeta que está junto a TutorApplication es uno.
    private final ApplicationModules modules = ApplicationModules.of(TutorApplication.class);

    /** Falla si un módulo usa una clase interna de otro, o si dos módulos dependen uno del otro en círculo. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void modulesOnlyUseThePublicPartOfOtherModules() {
        modules.verify();
    }

    /**
     * Confirma que Spring Modulith encontró los dos módulos. Si no encontrara ninguno, el test anterior pasaría
     * sin revisar nada.
     */
    @Test
    void cardsAndSharedAreDetectedAsModules() {
        assertThat(modules.getModuleByName("cards")).isPresent();
        assertThat(modules.getModuleByName("shared")).isPresent();
    }
}

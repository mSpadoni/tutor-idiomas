package com.mateo.tutor;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Comprueba las reglas de diseño leyendo las clases ya compiladas, sin encender la app.
 * Los límites entre módulos los revisa {@link ModuleBoundariesTest}. Esto mira cómo está hecho cada módulo por dentro.
 */
// ArchUnit: librería para escribir reglas sobre el código como si fueran tests. Ya viene con Spring Modulith.
class DesignRulesTest {

    // Los nombres de método que dan la fecha o la hora de la computadora.
    private static final Set<String> CLOCK_METHODS = Set.of("now", "currentTimeMillis", "nanoTime");

    // Lee las clases de la app. DoNotIncludeTests deja afuera las de los tests.
    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.mateo.tutor");

    /** Las reglas del negocio no conocen a Spring, a la base ni a las capas de afuera. */
    // Los dos puntos quieren decir "cualquier paquete": ..domain.. es toda carpeta domain, de cualquier módulo.
    @Test
    void domainDependsOnNothingFromOutside() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "jakarta..", "..application..", "..adapter..")
                .because("las reglas se tienen que poder probar sin Spring ni base")
                .check(classes);
    }

    /** Las reglas reciben la fecha como parámetro: si la leyeran, el resultado cambiaría según el día. */
    @Test
    void domainNeverReadsTheClock() {
        noClasses().that().resideInAPackage("..domain..")
                .should().accessTargetWhere(readsTheClock())
                .because("hoy llega como parámetro")
                .check(classes);
    }

    /** Los casos de uso no saben si los llama la web ni qué base hay atrás. */
    @Test
    void useCasesDoNotKnowTheAdapters() {
        noClasses().that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..adapter..", "org.springframework.web..", "jakarta.persistence..")
                .because("la tecnología depende del negocio, y no al revés")
                .check(classes);
    }

    /** Un controller llama a un caso de uso. Nunca va directo a un repositorio ni a la base. */
    @Test
    void controllersDoNotReachTheDatabase() {
        noClasses().that().resideInAPackage("..adapter.in.web..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..application.port..", "..adapter.out..", "jakarta.persistence..")
                .because("el controller solo traduce HTTP")
                .check(classes);
    }

    /** Un puerto dice qué necesita el negocio. Cómo se hace va en el adaptador. */
    @Test
    void portsAreInterfaces() {
        classes().that().resideInAPackage("..application.port..")
                .should().beInterfaces()
                .check(classes);
    }

    /** Las dependencias llegan por el constructor, así se ve qué necesita cada clase y se puede probar sin Spring. */
    @Test
    void dependenciesArriveThroughTheConstructor() {
        noFields().should().beAnnotatedWith("org.springframework.beans.factory.annotation.Autowired")
                .orShould().beAnnotatedWith("jakarta.annotation.Resource")
                .check(classes);
    }

    // DescribedPredicate: una condición con nombre. El nombre aparece en el mensaje si la regla falla.
    private static DescribedPredicate<JavaAccess<?>> readsTheClock() {
        return DescribedPredicate.describe("leen el reloj de la computadora", access ->
                CLOCK_METHODS.contains(access.getName())
                        && (access.getTargetOwner().getPackageName().startsWith("java.time")
                        || access.getTargetOwner().isEquivalentTo(System.class)));
    }
}

/** Lo que usan todos los módulos. Es abierto: no tiene una parte interna que proteger. */
// package-info.java: archivo especial de Java para documentar y anotar un paquete entero.
// @ApplicationModule: le dice a Spring Modulith cómo tratar este módulo. OPEN permite que los demás usen todo.
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.mateo.tutor.shared;

import org.springframework.modulith.ApplicationModule;

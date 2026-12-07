package cl.smartvolt.smartvolt_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica que el contexto de Spring arranca completo (seguridad, JPA, JWT, validadores).
 * "spring.profiles.active=test" va en properties porque application.properties define el
 * perfil por defecto como prod; una propiedad de la prueba tiene mayor prioridad que ese archivo.
 */
@SpringBootTest(properties = "spring.profiles.active=test")
class SmartvoltApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
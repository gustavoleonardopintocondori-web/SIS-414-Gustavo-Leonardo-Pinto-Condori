package bo.edu.vsiaf;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Catálogos auxiliares que completan la navegación de la demostración.
 *
 * IMPORTANTE: estos recursos se almacenan en demo_records (H2 en memoria).
 * No sustituyen las tablas DBF/SQL Server originales. La migración a las
 * tablas institucionales requiere el DDL oficial y sus claves compuestas.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Catálogos complementarios", description = "Recursos auxiliares de la demostración vSIAF")
public class CatalogosController {
    private final Store store;
    public CatalogosController(Store store){this.store=store;}

    @GetMapping("/sistema/contexto")
    @Operation(summary = "Datos de cabecera del sistema")
    public Map<String, Object> contexto() {
        return Map.of(
            "entidad", Map.of("codigo", "DEMO", "nombre", "Entidad de demostración"),
            "unidad", Map.of("codigo", "DEMO", "nombre", "Unidad de demostración"),
            "backups", store.list("respaldos").size()
        );
    }

    @GetMapping("/sistema/acerca")
    @Operation(summary = "Información de la aplicación")
    public Map<String, Object> acerca() {
        return Map.of(
            "nombre", "vSIAF - Sistema de Activos Fijos",
            "version", "Réplica académica de demostración",
            "modo", "DEMO",
            "persistencia", "H2 en memoria"
        );
    }
}

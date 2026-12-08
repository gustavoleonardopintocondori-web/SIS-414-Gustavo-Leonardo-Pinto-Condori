package bo.edu.vsiaf;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Schema;
@RestController
@RequestMapping("/api/grupos-contables")
@Tag(name="Catálogos de demostración")
public class GrupoContableController {
 private static final String R="grupos-contables";
 private final Store store;
 public GrupoContableController(Store store){this.store=store;}
 @Schema(description="Campos provisionales de demostración; no son el esquema DBF oficial")
 public record Datos(@NotBlank String codigo, @NotBlank String descripcion, @PositiveOrZero Integer vidaUtil, String observ, Boolean depreciar, Boolean actualizar){}
 @GetMapping @Operation(summary="GrupoContable - Listar")
 public List<Map<String,Object>> listar(){return store.list(R);}
 @GetMapping("/{id}") @Operation(summary="GrupoContable - Obtener por id")
 public Map<String,Object> obtener(@PathVariable("id") long id){return store.find(R,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="GrupoContable - Nuevo")
 public synchronized Map<String,Object> crear(@Valid @RequestBody Datos data){validate(data,null);return store.create(R,data);}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="GrupoContable - Modificar")
 public synchronized Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){validate(data,id);var old=store.find(R,id);var body=new LinkedHashMap<String,Object>();body.put("codigo",data.codigo());body.put("descripcion",data.descripcion());body.put("vidaUtil",data.vidaUtil());body.put("observ",data.observ());body.put("depreciar",data.depreciar());body.put("actualizar",data.actualizar());if(old.containsKey("codigoReporte"))body.put("codigoReporte",old.get("codigoReporte"));return store.update(R,id,body);}
 private void validate(Datos d,Long id){if(store.list(R).stream().anyMatch(row->!Objects.equals(id,((Number)row.get("id")).longValue())&&d.codigo().trim().equalsIgnoreCase(Objects.toString(row.get("codigo"),"").trim())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un grupo con ese código.");}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="GrupoContable - Eliminar (demo)")
 public void eliminar(@PathVariable("id") long id){store.delete(R,id);}
 
}

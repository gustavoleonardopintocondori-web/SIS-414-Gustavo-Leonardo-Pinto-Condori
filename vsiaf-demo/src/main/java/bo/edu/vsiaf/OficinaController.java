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
@RequestMapping("/api/oficinas")
@Tag(name="Catálogos de demostración")
public class OficinaController {
 private static final String R="oficinas";
 private final Store store;
 public OficinaController(Store store){this.store=store;}
 @Schema(description="Campos provisionales de demostración; no son el esquema DBF oficial")
 public record Datos(@NotBlank String codigo, @NotBlank String nombre, String unidadId, String observacion, String estado){}
 @GetMapping @Operation(summary="Oficina - Listar")
 public List<Map<String,Object>> listar(@RequestParam(name="unidadId",required=false) String parent){return store.list(R).stream().filter(row->parent==null||parent.toString().equals(Objects.toString(row.get("unidadId"),""))).toList();}
 @GetMapping("/{id}") @Operation(summary="Oficina - Obtener por id")
 public Map<String,Object> obtener(@PathVariable("id") long id){return store.find(R,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Oficina - Nuevo")
 public synchronized Map<String,Object> crear(@Valid @RequestBody Datos data){validar(data,null);return store.create(R,data);}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Oficina - Modificar")
 public synchronized Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){validar(data,id);return store.update(R,id,data);}
 private void validar(Datos d,Long id){
  if(d.estado()!=null&&!d.estado().isBlank()&&!Set.of("ACTIVO","INACTIVO").contains(d.estado()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Estado inválido.");
  
  if(store.list(R).stream().anyMatch(row->!Objects.equals(id,((Number)row.get("id")).longValue())&&Objects.toString(d.unidadId(),"").equals(Objects.toString(row.get("unidadId"),""))&&d.codigo().trim().equalsIgnoreCase(Objects.toString(row.get("codigo"),"").trim())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe ese código en el catálogo seleccionado.");
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Oficina - Eliminar (demo)")
 public void eliminar(@PathVariable("id") long id){store.delete(R,id);}
 
}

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
@RequestMapping("/api/responsables")
@Tag(name="Catálogos de demostración")
public class ResponsableController {
 private static final String R="responsables";
 private final Store store;
 public ResponsableController(Store store){this.store=store;}
 @Schema(description="Campos provisionales de demostración; no son el esquema DBF oficial")
 public record Datos(@NotBlank String codigo, @NotBlank String nombre, String cargo, String ci, String expedido, String estado, Long oficinaId){}
 @GetMapping @Operation(summary="Responsable - Listar")
 public List<Map<String,Object>> listar(@RequestParam(name="oficinaId",required=false) Long parent){return store.list(R).stream().filter(row->parent==null||parent.toString().equals(Objects.toString(row.get("oficinaId"),""))).toList();}
 @GetMapping("/{id}") @Operation(summary="Responsable - Obtener por id")
 public Map<String,Object> obtener(@PathVariable("id") long id){return store.find(R,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Responsable - Nuevo")
 public synchronized Map<String,Object> crear(@Valid @RequestBody Datos data){validar(data,null);return store.create(R,data);}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Responsable - Modificar")
 public synchronized Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){validar(data,id);return store.update(R,id,data);}
 private void validar(Datos d,Long id){
  if(d.estado()!=null&&!d.estado().isBlank()&&!Set.of("ACTIVO","INACTIVO").contains(d.estado()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Estado inválido.");
  if(d.oficinaId()!=null)store.find("oficinas",d.oficinaId());
  if(store.list(R).stream().anyMatch(row->!Objects.equals(id,((Number)row.get("id")).longValue())&&Objects.toString(d.oficinaId(),"").equals(Objects.toString(row.get("oficinaId"),""))&&d.codigo().trim().equalsIgnoreCase(Objects.toString(row.get("codigo"),"").trim())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe ese código en el catálogo seleccionado.");
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Responsable - Eliminar (demo)")
 public void eliminar(@PathVariable("id") long id){store.delete(R,id);}
 
}
